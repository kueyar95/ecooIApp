package com.ecooia.core.network.token

import kotlinx.coroutines.flow.Flow

interface TokenManager {
    suspend fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Int)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun clearTokens()
    fun isLoggedIn(): Flow<Boolean>
}
