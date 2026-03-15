package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.AuthResult
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(params: RegisterParams): Result<AuthResult> {
        if (params.email.isBlank()) return Result.Error("El email es requerido")
        if (params.fullName.isBlank()) return Result.Error("El nombre es requerido")
        if (params.orgName.isBlank()) return Result.Error("El nombre de la organización es requerido")
        if (params.password.length < 8) return Result.Error("La contraseña debe tener al menos 8 caracteres")

        val passwordRegex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$")
        if (!passwordRegex.matches(params.password)) {
            return Result.Error("La contraseña debe incluir mayúscula, minúscula, número y carácter especial")
        }

        return repository.register(params)
    }
}
