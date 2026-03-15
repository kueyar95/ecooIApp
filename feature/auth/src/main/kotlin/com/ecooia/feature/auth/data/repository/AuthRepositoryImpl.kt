package com.ecooia.feature.auth.data.repository

import com.ecooia.core.common.model.Result
import com.ecooia.core.common.model.SystemRole
import com.ecooia.core.common.model.User
import com.ecooia.core.database.dao.UserDao
import com.ecooia.core.network.api.AuthApiService
import com.ecooia.core.network.api.LoginRequest
import com.ecooia.core.network.api.LogoutRequest
import com.ecooia.core.network.api.RegisterRequest
import com.ecooia.core.network.api.ResendVerificationRequest
import com.ecooia.core.network.api.VerifyCodeRequest
import com.ecooia.core.network.token.TokenManager
import com.ecooia.feature.auth.data.mapper.toDomain
import com.ecooia.feature.auth.data.mapper.toEntity
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.model.VerifyCodeParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApiService,
    private val tokenManager: TokenManager,
    private val userDao: UserDao
) : AuthRepository {

    override suspend fun login(params: LoginParams): Result<AuthResult> = apiCall {
        val response = authApi.login(LoginRequest(email = params.email, password = params.password))
        tokenManager.saveTokens(response.tokens.accessToken, response.tokens.refreshToken, response.tokens.expiresIn)
        val user = response.user.toDomain()
        userDao.upsertUser(user.toEntity())
        AuthResult(user = user)
    }

    override suspend fun register(params: RegisterParams): Result<AuthResult> = apiCall {
        val response = authApi.register(
            RegisterRequest(orgName = params.orgName, email = params.email, password = params.password, fullName = params.fullName)
        )
        val user = User(id = "", email = response.user.email, fullName = response.user.fullName, orgId = "", role = SystemRole.Admin)
        AuthResult(user = user, requiresVerification = true)
    }

    override suspend fun verifyCode(params: VerifyCodeParams): Result<AuthResult> = apiCall {
        val response = authApi.verifyCode(VerifyCodeRequest(email = params.email, code = params.code))
        tokenManager.saveTokens(response.tokens.accessToken, response.tokens.refreshToken, response.tokens.expiresIn)
        val user = response.user.toDomain()
        userDao.upsertUser(user.toEntity())
        AuthResult(user = user)
    }

    override suspend fun resendVerification(email: String): Result<Unit> = apiCall {
        authApi.resendVerification(ResendVerificationRequest(email))
    }

    override suspend fun validateSession(): Result<SessionStatus> {
        val accessToken = tokenManager.getAccessToken()
            ?: return Result.Success(SessionStatus.NotAuthenticated)
        return try {
            val profile = authApi.getProfile()
            val user = profile.toDomain()
            userDao.upsertUser(user.toEntity())
            if (!profile.emailVerified) Result.Success(SessionStatus.RequiresVerification)
            else Result.Success(SessionStatus.Authenticated)
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 401) { tokenManager.clearTokens(); Result.Success(SessionStatus.Expired) }
            else Result.Error(e.message ?: "Error validando sesión", e.code())
        } catch (_: Exception) {
            if (accessToken.isNotBlank()) Result.Success(SessionStatus.Authenticated)
            else Result.Success(SessionStatus.NotAuthenticated)
        }
    }

    override suspend fun getProfile(): Result<User> = apiCall {
        val profile = authApi.getProfile()
        val user = profile.toDomain()
        userDao.upsertUser(user.toEntity())
        user
    }

    override suspend fun logout(): Result<Unit> = try {
        val refreshToken = tokenManager.getRefreshToken()
        refreshToken?.let { try { authApi.logout(LogoutRequest(it)) } catch (_: Exception) { } }
        tokenManager.clearTokens()
        userDao.deleteAll()
        Result.Success(Unit)
    } catch (_: Exception) {
        tokenManager.clearTokens()
        userDao.deleteAll()
        Result.Success(Unit)
    }

    private inline fun <T> apiCall(block: () -> T): Result<T> = try {
        Result.Success(block())
    } catch (e: retrofit2.HttpException) {
        Result.Error(message = parseHttpError(e), code = e.code())
    } catch (_: java.io.IOException) {
        Result.Error("Sin conexión a internet")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error desconocido")
    }

    private fun parseHttpError(e: retrofit2.HttpException): String = when (e.code()) {
        401 -> "Credenciales inválidas"
        403 -> "No tenés permisos para esta acción"
        404 -> "Recurso no encontrado"
        422 -> "Datos inválidos"
        429 -> "Demasiados intentos. Esperá un momento."
        else -> "Error del servidor (${e.code()})"
    }
}
