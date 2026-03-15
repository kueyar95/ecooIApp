package com.ecooia.feature.auth.domain.model

import com.ecooia.core.common.model.User

data class AuthResult(
    val user: User,
    val requiresVerification: Boolean = false
)

data class LoginParams(val email: String, val password: String)

data class RegisterParams(
    val orgName: String,
    val email: String,
    val password: String,
    val fullName: String
)

data class VerifyCodeParams(val email: String, val code: String)

enum class SessionStatus {
    Authenticated, RequiresVerification, Expired, NotAuthenticated
}
