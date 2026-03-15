package com.ecooia.feature.auth.ui.verify

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecooia.core.ui.component.EcooiaButton
import com.ecooia.core.ui.component.EcooiaButtonStyle
import com.ecooia.core.ui.component.EcooiaTextField
import com.ecooia.core.ui.component.EcooiaTopBar

@Composable
fun VerifyCodeScreen(
    onVerifySuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: VerifyCodeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSuccess) { if (uiState.isSuccess) onVerifySuccess() }
    LaunchedEffect(uiState.error) { uiState.error?.let { snackbarHostState.showSnackbar(it) } }
    LaunchedEffect(uiState.resendMessage) { uiState.resendMessage?.let { snackbarHostState.showSnackbar(it) } }

    Scaffold(
        topBar = { EcooiaTopBar(title = "Verificar email", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
        ) {
            Text("Ingresá el código de 6 dígitos que enviamos a", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            Text(uiState.email, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            EcooiaTextField(value = uiState.code, onValueChange = viewModel::onCodeChange, label = "Código de verificación", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(Modifier.height(24.dp))
            EcooiaButton(text = "Verificar", onClick = viewModel::onVerifyClick, isLoading = uiState.isLoading, enabled = uiState.code.length == 6)
            Spacer(Modifier.height(16.dp))
            EcooiaButton(text = if (uiState.isResending) "Reenviando..." else "Reenviar código", onClick = viewModel::onResendClick, style = EcooiaButtonStyle.Text, enabled = !uiState.isResending)
        }
    }
}
