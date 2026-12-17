package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccountRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verifiedEmail: String = "",
    val authStatus: String = "Terautentikasi",
    val membershipStatus: String = "Belum dapat diverifikasi",
    @ServerTimestamp val registeredAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VerificationHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val maskedEmail: String = "",
    val verificationStatus: String = VerificationStatus.BELUM_DIPROSES.name,
    val membershipStatus: String = "Belum dapat diverifikasi",
    val statusMessage: String = "",
    @ServerTimestamp val checkedAt: Timestamp? = null
) {
    fun resolvedStatus(): VerificationStatus = VerificationStatus.fromRaw(verificationStatus)
}
