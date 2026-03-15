package com.ecooia.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooia.core.common.model.Result
import com.ecooia.feature.auth.domain.model.SessionStatus
import com.ecooia.feature.auth.domain.usecase.ValidateSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AppState {
    data object Loading : AppState
    data object Authenticated : AppState
    data object NotAuthenticated : AppState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val validateSessionUseCase: ValidateSessionUseCase
) : ViewModel() {

    private val _appState = MutableStateFlow<AppState>(AppState.Loading)
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    init { checkSession() }

    private fun checkSession() {
        viewModelScope.launch {
            _appState.value = AppState.Loading
            when (val result = validateSessionUseCase()) {
                is Result.Success -> _appState.value = when (result.data) {
                    SessionStatus.Authenticated -> AppState.Authenticated
                    else -> AppState.NotAuthenticated
                }
                is Result.Error -> _appState.value = AppState.NotAuthenticated
            }
        }
    }

    fun onLoginSuccess() { _appState.value = AppState.Authenticated }
    fun onLogout() { _appState.value = AppState.NotAuthenticated }
}
