package com.ecooia.core.network.interceptor

import com.ecooia.core.network.token.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (request.header("No-Auth") != null) {
            return chain.proceed(
                request.newBuilder().removeHeader("No-Auth").build()
            )
        }

        val token = runBlocking { tokenManager.getAccessToken() }
        val authenticatedRequest = request.newBuilder()
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
