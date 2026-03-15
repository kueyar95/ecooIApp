package com.ecooia.feature.auth.domain.usecase

import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class ValidateSessionUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Result<SessionStatus> = repository.validateSession()
}
