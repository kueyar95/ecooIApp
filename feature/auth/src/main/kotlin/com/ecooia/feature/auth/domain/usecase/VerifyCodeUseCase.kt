package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.VerifyCodeParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyCodeUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(params: VerifyCodeParams): Result<AuthResult> {
        if (params.email.isBlank()) return Result.Error("El email es requerido")
        if (params.code.length != 6 || !params.code.all { it.isDigit() }) {
            return Result.Error("El código debe ser de 6 dígitos")
        }
        return repository.verifyCode(params)
    }
}
