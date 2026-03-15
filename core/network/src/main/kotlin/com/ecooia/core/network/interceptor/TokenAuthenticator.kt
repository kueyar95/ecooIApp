package com.ecooia.core.network.interceptor

import com.ecooia.core.network.api.AuthApiService
import com.ecooia.core.network.api.RefreshRequest
import com.ecooia.core.network.token.TokenManager
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApiServiceProvider: dagger.Lazy<AuthApiService>
) : Authenticator {

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        return runBlocking {
            mutex.withLock {
                val currentToken = tokenManager.getAccessToken()
                val requestToken = response.request.header("Authorization")
                    ?.removePrefix("Bearer ")

                if (currentToken != null && currentToken != requestToken) {
                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                val refreshToken = tokenManager.getRefreshToken()
                    ?: run {
                        tokenManager.clearTokens()
                        return@runBlocking null
                    }

                try {
                    val refreshResponse = authApiServiceProvider.get()
                        .refresh(RefreshRequest(refreshToken))

                    tokenManager.saveTokens(
                        accessToken = refreshResponse.accessToken,
                        refreshToken = refreshResponse.refreshToken,
                        expiresIn = refreshResponse.expiresIn
                    )

                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${refreshResponse.accessToken}")
                        .build()
                } catch (_: Exception) {
                    tokenManager.clearTokens()
                    null
                }
            }
        }
    }
}
