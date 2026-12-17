package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.backend.service.VerificationBackendService
import com.example.data.model.UserAccountRecord
import com.example.data.model.VerificationHistoryEntry
import com.example.data.model.VerificationStatus
import com.example.data.repository.AccountRepository
import com.example.data.util.EmailValidationResult
import com.example.data.util.EmailValidator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class HomeUiState(
    val emailInput: String = "",
    val emailError: String? = null,
    val verificationStatus: VerificationStatus = VerificationStatus.BELUM_DIPROSES,
    val statusMessage: String = VerificationStatus.BELUM_DIPROSES.defaultMessage,
    val membershipStatus: String = "Belum dapat diverifikasi",
    val isProcessing: Boolean = false,
    val isEmailMismatch: Boolean = false
)

class MainViewModel(
    private val accountRepository: AccountRepository,
    private val backendService: VerificationBackendService,
    private val currentUserId: String,
    initialUserEmail: String
) : ViewModel() {

    private val _homeState = MutableStateFlow(
        HomeUiState(emailInput = initialUserEmail)
    )
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    val accountState: StateFlow<UiState<UserAccountRecord?>> =
        accountRepository.observeAccount(currentUserId)
            .map<UserAccountRecord?, UiState<UserAccountRecord?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing account", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat data akun."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val historyState: StateFlow<UiState<List<VerificationHistoryEntry>>> =
        accountRepository.observeHistory(currentUserId)
            .map<List<VerificationHistoryEntry>, UiState<List<VerificationHistoryEntry>>> {
                UiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing verification history", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat riwayat pemeriksaan."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private var verificationJob: Job? = null

    init {
        viewModelScope.launch {
            if (initialUserEmail.isNotBlank()) {
                accountRepository.ensureUserRegistered(initialUserEmail)
            }
        }
    }

    fun onEmailChanged(newValue: String) {
        _homeState.update { state ->
            state.copy(
                emailInput = newValue,
                emailError = null,
                isEmailMismatch = false
            )
        }
    }

    fun onContinueClicked() {
        if (_homeState.value.isProcessing) return

        val rawEmail = _homeState.value.emailInput
        when (val validation = EmailValidator.validateGmail(rawEmail)) {
            is EmailValidationResult.Invalid -> {
                _homeState.update {
                    it.copy(
                        emailError = validation.message,
                        verificationStatus = VerificationStatus.BELUM_DIPROSES,
                        statusMessage = VerificationStatus.BELUM_DIPROSES.defaultMessage,
                        isEmailMismatch = false
                    )
                }
                return
            }

            is EmailValidationResult.Valid -> {
                verificationJob?.cancel()
                verificationJob = viewModelScope.launch {
                    _homeState.update {
                        it.copy(
                            emailInput = validation.normalizedEmail,
                            emailError = null,
                            isProcessing = true,
                            isEmailMismatch = false
                        )
                    }
                    try {
                        backendService.verifyAccountAndMembership(validation.normalizedEmail)
                            .collect { progress ->
                                val terminal =
                                    progress.status == VerificationStatus.BERHASIL_DIVERIFIKASI ||
                                        progress.status == VerificationStatus.GAGAL_VERIFIKASI
                                _homeState.update {
                                    it.copy(
                                        verificationStatus = progress.status,
                                        statusMessage = progress.message,
                                        membershipStatus = progress.membershipStatus,
                                        isProcessing = !terminal,
                                        isEmailMismatch = progress.isEmailMismatch
                                    )
                                }
                            }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _homeState.update {
                            it.copy(
                                verificationStatus = VerificationStatus.GAGAL_VERIFIKASI,
                                statusMessage = e.localizedMessage ?: "Terjadi kesalahan saat verifikasi.",
                                isProcessing = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun deleteHistoryEntry(entryId: String) {
        viewModelScope.launch {
            accountRepository.deleteHistoryEntry(entryId)
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
