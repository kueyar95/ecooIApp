package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.LoginParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(params: LoginParams): Result<AuthResult> {
        if (params.email.isBlank()) return Result.Error("El email es requerido")
        if (params.password.isBlank()) return Result.Error("La contraseña es requerida")
        return repository.login(params)
    }
}
