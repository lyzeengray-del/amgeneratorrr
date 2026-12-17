package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.UserAccountRecord
import com.example.data.model.VerificationHistoryEntry
import com.example.data.model.VerificationStatus
import com.example.data.util.OperationType
import com.example.data.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AccountRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses database.")
    }

    fun observeAccount(userId: String): Flow<UserAccountRecord?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna tidak cocok." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserAccountRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeHistory(userId: String): Flow<List<VerificationHistoryEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna tidak cocok." }
        val path = "users/$uid/verification_history"
        emitAll(
            db.collection("users").document(uid)
                .collection("verification_history")
                .orderBy("checkedAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VerificationHistoryEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserRegistered(email: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeEmail = email.trim().take(254).ifEmpty { "unknown@gmail.com" }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "verifiedEmail" to safeEmail,
                    "authStatus" to "Terautentikasi (Google OAuth)",
                    "membershipStatus" to "Belum dapat diverifikasi",
                    "registeredAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else if (existing.getString("verifiedEmail") != safeEmail) {
                docRef.update(
                    mapOf(
                        "verifiedEmail" to safeEmail,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveVerificationOutcome(
        verifiedEmail: String,
        maskedEmail: String,
        verificationStatus: VerificationStatus,
        authStatus: String,
        membershipStatus: String,
        statusMessage: String
    ): Result<Unit> {
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            currentPath = userDocRef.path

            val safeEmail = verifiedEmail.trim().take(254)
            val safeMasked = maskedEmail.trim().take(254)
            val safeAuthStatus = authStatus.trim().take(64).ifEmpty { "Terautentikasi" }
            val safeMembershipStatus = membershipStatus.trim().take(64).ifEmpty { "Belum dapat diverifikasi" }
            val safeMessage = statusMessage.trim().take(300).ifEmpty { verificationStatus.defaultMessage }

            val existingUser = userDocRef.get().await()
            if (!existingUser.exists()) {
                userDocRef.set(
                    mapOf(
                        "userId" to uid,
                        "verifiedEmail" to safeEmail,
                        "authStatus" to safeAuthStatus,
                        "membershipStatus" to safeMembershipStatus,
                        "registeredAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userDocRef.update(
                    mapOf(
                        "verifiedEmail" to safeEmail,
                        "authStatus" to safeAuthStatus,
                        "membershipStatus" to safeMembershipStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val historyDocRef = userDocRef.collection("verification_history").document()
            currentPath = historyDocRef.path
            historyDocRef.set(
                mapOf(
                    "userId" to uid,
                    "maskedEmail" to safeMasked,
                    "verificationStatus" to verificationStatus.name,
                    "membershipStatus" to safeMembershipStatus,
                    "statusMessage" to safeMessage,
                    "checkedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryEntry(entryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/verification_history/$entryId"
        return try {
            val uid = requireUserId()
            require(entryId.isNotBlank()) { "ID riwayat tidak valid." }
            val docRef = db.collection("users").document(uid)
                .collection("verification_history").document(entryId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
