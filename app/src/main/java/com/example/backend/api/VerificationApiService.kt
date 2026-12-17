package com.example.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface VerificationApiService {
    @POST("v1/membership/verify")
    suspend fun checkMembership(
        @Body request: MembershipCheckRequest
    ): Response<MembershipCheckResponse>
}
