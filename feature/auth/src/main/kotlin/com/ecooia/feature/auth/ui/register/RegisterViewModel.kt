package com.ecooia.feature.auth.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.RegisterParams
import com.ecooia.feature.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val orgName: String = "", val fullName: String = "", val email: String = "", val password: String = "",
    val isLoading: Boolean = false, val error: String? = null, val isSuccess: Boolean = false, val verificationEmail: String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(private val registerUseCase: RegisterUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onOrgNameChange(value: String) { _uiState.update { it.copy(orgName = value, error = null) } }
    fun onFullNameChange(value: String) { _uiState.update { it.copy(fullName = value, error = null) } }
    fun onEmailChange(value: String) { _uiState.update { it.copy(email = value, error = null) } }
    fun onPasswordChange(value: String) { _uiState.update { it.copy(password = value, error = null) } }

    fun onRegisterClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val params = RegisterParams(_uiState.value.orgName, _uiState.value.email, _uiState.value.password, _uiState.value.fullName)
            when (val result = registerUseCase(params)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, isSuccess = true, verificationEmail = it.email) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
