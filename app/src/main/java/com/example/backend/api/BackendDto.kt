package com.example.backend.api

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MembershipCheckRequest(
    val emailHash: String,
    val accountUid: String,
    val authProvider: String
)

@JsonClass(generateAdapter = true)
data class MembershipCheckResponse(
    val verified: Boolean,
    val membershipStatus: String,
    val statusCode: String,
    val message: String
)
