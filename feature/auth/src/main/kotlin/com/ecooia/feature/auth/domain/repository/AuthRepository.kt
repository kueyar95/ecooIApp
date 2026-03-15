package com.ecooia.feature.auth.domain.repository

import com.ecooia.core.common.model.Result
import com.ecooia.core.common.model.User
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.model.VerifyCodeParams

interface AuthRepository {
    suspend fun login(params: LoginParams): Result<AuthResult>
    suspend fun register(params: RegisterParams): Result<AuthResult>
    suspend fun verifyCode(params: VerifyCodeParams): Result<AuthResult>
    suspend fun resendVerification(email: String): Result<Unit>
    suspend fun validateSession(): Result<SessionStatus>
    suspend fun getProfile(): Result<User>
    suspend fun logout(): Result<Unit>
}
