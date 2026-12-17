package com.example.backend.service

import com.example.backend.api.BackendNetworkClient
import com.example.backend.api.MembershipCheckRequest
import com.example.backend.api.VerificationApiService
import com.example.data.model.VerificationStatus
import com.example.data.repository.AccountRepository
import com.example.data.util.EmailValidationResult
import com.example.data.util.EmailValidator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import java.net.SocketTimeoutException

data class VerificationProgressUpdate(
    val status: VerificationStatus,
    val membershipStatus: String,
    val authStatus: String,
    val message: String,
    val isEmailMismatch: Boolean = false
)

/**
 * Separated backend orchestration layer responsible for:
 * - Validating email & session integrity
 * - Throttling rapid verification requests against abuse
 * - Querying official membership API over HTTPS (honestly reporting unavailable when not provided)
 * - Recording verified account & history state in Firestore
 */
class VerificationBackendService(
    private val accountRepository: AccountRepository,
    private val apiService: VerificationApiService = BackendNetworkClient.apiService,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private var lastRequestEpochMs: Long = 0L

    fun verifyAccountAndMembership(rawEmail: String): Flow<VerificationProgressUpdate> = flow {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            emit(
                VerificationProgressUpdate(
                    status = VerificationStatus.GAGAL_VERIFIKASI,
                    membershipStatus = "Belum dapat diverifikasi",
                    authStatus = "Belum Terautentikasi",
                    message = "Sesi autentikasi tidak ditemukan. Silakan masuk dengan akun Google Anda."
                )
            )
            return@flow
        }

        val now = System.currentTimeMillis()
        if (now - lastRequestEpochMs < REQUEST_COOLDOWN_MS) {
            emit(
                VerificationProgressUpdate(
                    status = VerificationStatus.GAGAL_VERIFIKASI,
                    membershipStatus = "Belum dapat diverifikasi",
                    authStatus = "Terautentikasi (Google OAuth)",
                    message = "Permintaan terlalu cepat. Tunggu beberapa detik sebelum mencoba lagi."
                )
            )
            return@flow
        }
        lastRequestEpochMs = now

        val validation = EmailValidator.validateGmail(rawEmail)
        if (validation is EmailValidationResult.Invalid) {
            emit(
                VerificationProgressUpdate(
                    status = VerificationStatus.GAGAL_VERIFIKASI,
                    membershipStatus = "Belum dapat diverifikasi",
                    authStatus = "Terautentikasi (Google OAuth)",
                    message = validation.message
                )
            )
            return@flow
        }

        val normalizedInputEmail = (validation as EmailValidationResult.Valid).normalizedEmail
        val maskedEmail = EmailValidator.maskEmail(normalizedInputEmail)
        val sessionEmail = currentUser.email?.trim()?.lowercase().orEmpty()

        emit(
            VerificationProgressUpdate(
                status = VerificationStatus.MENUNGGU_VERIFIKASI,
                membershipStatus = "Belum dapat diverifikasi",
                authStatus = "Memvalidasi Sesi",
                message = "Memvalidasi format Gmail dan sesi OAuth Google resmi..."
            )
        )
        delay(350L)

        emit(
            VerificationProgressUpdate(
                status = VerificationStatus.MEMVERIFIKASI_AKUN,
                membershipStatus = "Belum dapat diverifikasi",
                authStatus = "Memeriksa Akun",
                message = "Memeriksa kepemilikan akun & modul keanggotaan Alight Motion via server..."
            )
        )
        delay(450L)

        // Verify ownership against authenticated Google OAuth session
        val emailMatchesAuthenticatedUser =
            sessionEmail.isNotEmpty() && sessionEmail == normalizedInputEmail && currentUser.isEmailVerified

        if (!emailMatchesAuthenticatedUser) {
            val mismatchMessage = if (sessionEmail.isNotEmpty()) {
                "Gmail tidak cocok dengan sesi Google aktif (${EmailValidator.maskEmail(sessionEmail)}). Gunakan akun Google yang sesuai."
            } else {
                "Email akun Google belum terverifikasi secara resmi."
            }

            accountRepository.saveVerificationOutcome(
                verifiedEmail = sessionEmail.ifEmpty { normalizedInputEmail },
                maskedEmail = maskedEmail,
                verificationStatus = VerificationStatus.GAGAL_VERIFIKASI,
                authStatus = "Email Tidak Cocok",
                membershipStatus = "Belum dapat diverifikasi",
                statusMessage = mismatchMessage
            )

            emit(
                VerificationProgressUpdate(
                    status = VerificationStatus.GAGAL_VERIFIKASI,
                    membershipStatus = "Belum dapat diverifikasi",
                    authStatus = "Email Tidak Cocok",
                    message = mismatchMessage,
                    isEmailMismatch = true
                )
            )
            return@flow
        }

        // Query official membership verification module via Retrofit HTTPS
        val membershipResult = queryOfficialMembershipApi(
            normalizedEmail = normalizedInputEmail,
            userId = currentUser.uid
        )

        val finalAuthStatus = "Terverifikasi (Google OAuth)"
        val finalStatus = VerificationStatus.BERHASIL_DIVERIFIKASI
        val finalMessage = "Akun Google terverifikasi secara resmi. Status keanggotaan: ${membershipResult.membershipStatus} (${membershipResult.detail})."

        val persistResult = accountRepository.saveVerificationOutcome(
            verifiedEmail = normalizedInputEmail,
            maskedEmail = maskedEmail,
            verificationStatus = finalStatus,
            authStatus = finalAuthStatus,
            membershipStatus = membershipResult.membershipStatus,
            statusMessage = finalMessage
        )

        if (persistResult.isFailure) {
            emit(
                VerificationProgressUpdate(
                    status = VerificationStatus.GAGAL_VERIFIKASI,
                    membershipStatus = membershipResult.membershipStatus,
                    authStatus = finalAuthStatus,
                    message = "Gagal menyimpan hasil verifikasi ke database: ${persistResult.exceptionOrNull()?.localizedMessage ?: "Kesalahan jaringan"}"
                )
            )
            return@flow
        }

        emit(
            VerificationProgressUpdate(
                status = finalStatus,
                membershipStatus = membershipResult.membershipStatus,
                authStatus = finalAuthStatus,
                message = finalMessage
            )
        )
    }

    private suspend fun queryOfficialMembershipApi(
        normalizedEmail: String,
        userId: String
    ): MembershipLookupResult {
        if (!BackendNetworkClient.OFFICIAL_MEMBERSHIP_API_CONFIGURED) {
            return MembershipLookupResult(
                membershipStatus = "Belum dapat diverifikasi",
                detail = "API resmi Alight Motion belum tersedia untuk verifikasi eksternal"
            )
        }

        return try {
            val request = MembershipCheckRequest(
                emailHash = EmailValidator.sha256Hex(normalizedEmail),
                accountUid = userId,
                authProvider = "google.com"
            )
            val response = apiService.checkMembership(request)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.verified) {
                    MembershipLookupResult(
                        membershipStatus = body.membershipStatus,
                        detail = body.message
                    )
                } else {
                    MembershipLookupResult(
                        membershipStatus = "Belum dapat diverifikasi",
                        detail = body?.message ?: "Server tidak mengembalikan status keanggotaan aktif"
                    )
                }
            } else {
                MembershipLookupResult(
                    membershipStatus = "Belum dapat diverifikasi",
                    detail = "Server API mengembalikan kode ${response.code()}"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            MembershipLookupResult(
                membershipStatus = "Belum dapat diverifikasi",
                detail = "Koneksi ke server verifikasi timeout"
            )
        } catch (_: IOException) {
            MembershipLookupResult(
                membershipStatus = "Belum dapat diverifikasi",
                detail = "Layanan API eksternal tidak dapat dijangkau"
            )
        }
    }

    private data class MembershipLookupResult(
        val membershipStatus: String,
        val detail: String
    )

    private companion object {
        const val REQUEST_COOLDOWN_MS = 1500L
    }
}
