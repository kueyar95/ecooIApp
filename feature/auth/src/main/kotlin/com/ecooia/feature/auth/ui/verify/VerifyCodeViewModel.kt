package com.ecooia.feature.auth.ui.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.VerifyCodeParams
import com.ecooia.feature.auth.domain.repository.AuthRepository
import com.ecooia.feature.auth.domain.usecase.VerifyCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VerifyCodeUiState(
    val email: String = "", val code: String = "", val isLoading: Boolean = false,
    val isResending: Boolean = false, val error: String? = null, val isSuccess: Boolean = false, val resendMessage: String? = null
)

@HiltViewModel
class VerifyCodeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyCodeUseCase: VerifyCodeUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(VerifyCodeUiState(email = savedStateHandle.get<String>("email") ?: ""))
    val uiState: StateFlow<VerifyCodeUiState> = _uiState.asStateFlow()

    fun onCodeChange(code: String) {
        if (code.length <= 6 && code.all { it.isDigit() }) _uiState.update { it.copy(code = code, error = null) }
    }

    fun onVerifyClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = verifyCodeUseCase(VerifyCodeParams(_uiState.value.email, _uiState.value.code))) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun onResendClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true) }
            when (authRepository.resendVerification(_uiState.value.email)) {
                is Result.Success -> _uiState.update { it.copy(isResending = false, resendMessage = "Código reenviado") }
                is Result.Error -> _uiState.update { it.copy(isResending = false, error = "No se pudo reenviar el código") }
            }
        }
    }
}
