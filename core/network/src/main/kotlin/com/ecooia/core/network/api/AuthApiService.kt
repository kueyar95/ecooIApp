package com.ecooia.core.network.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    @Headers("No-Auth: true")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    @Headers("No-Auth: true")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/refresh")
    @Headers("No-Auth: true")
    suspend fun refresh(@Body request: RefreshRequest): RefreshResponse

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest)

    @GET("auth/me")
    suspend fun getProfile(): ProfileResponse

    @POST("auth/verify-code")
    @Headers("No-Auth: true")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): LoginResponse

    @POST("auth/resend-verification")
    @Headers("No-Auth: true")
    suspend fun resendVerification(@Body request: ResendVerificationRequest): MessageResponse

    @POST("auth/forgot-password")
    @Headers("No-Auth: true")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): MessageResponse
}

// --- Request DTOs ---

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(
    @SerialName("org_name") val orgName: String,
    val email: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
    val plan: String = "free"
)

@Serializable
data class RefreshRequest(@SerialName("refresh_token") val refreshToken: String)

@Serializable
data class LogoutRequest(@SerialName("refresh_token") val refreshToken: String)

@Serializable
data class VerifyCodeRequest(val email: String, val code: String)

@Serializable
data class ResendVerificationRequest(val email: String)

@Serializable
data class ForgotPasswordRequest(val email: String)

// --- Response DTOs ---

@Serializable
data class LoginResponse(val user: UserDto, val tokens: TokensDto)

@Serializable
data class RegisterResponse(val user: RegisterUserDto, val message: String? = null)

@Serializable
data class RefreshResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Int,
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class MessageResponse(val message: String)

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("org_id") val orgId: String,
    val role: String
)

@Serializable
data class RegisterUserDto(
    val email: String,
    @SerialName("full_name") val fullName: String
)

@Serializable
data class TokensDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Int,
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class ProfileResponse(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("org_id") val orgId: String,
    val role: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val position: String? = null,
    val department: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("email_verified") val emailVerified: Boolean = false,
    @SerialName("assigned_modules") val assignedModules: List<String> = emptyList(),
    val organization: OrganizationDto? = null
)

@Serializable
data class OrganizationDto(
    val id: String,
    val name: String,
    val plan: String = "free"
)
