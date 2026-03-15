package com.ecooia.feature.auth.ui.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecooia.core.ui.component.EcooiaButton
import com.ecooia.core.ui.component.EcooiaButtonStyle
import com.ecooia.core.ui.component.EcooiaTextField
import com.ecooia.core.ui.component.EcooiaTopBar

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToVerify: (email: String) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSuccess) { if (uiState.isSuccess) uiState.verificationEmail?.let { onNavigateToVerify(it) } }
    LaunchedEffect(uiState.error) { uiState.error?.let { snackbarHostState.showSnackbar(it) } }

    Scaffold(
        topBar = { EcooiaTopBar(title = "Crear cuenta", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Top
        ) {
            Spacer(Modifier.height(24.dp))
            Text("Registrá tu organización", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(24.dp))

            EcooiaTextField(value = uiState.orgName, onValueChange = viewModel::onOrgNameChange, label = "Nombre de la organización", keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
            Spacer(Modifier.height(12.dp))
            EcooiaTextField(value = uiState.fullName, onValueChange = viewModel::onFullNameChange, label = "Tu nombre completo", keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
            Spacer(Modifier.height(12.dp))
            EcooiaTextField(value = uiState.email, onValueChange = viewModel::onEmailChange, label = "Email", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next))
            Spacer(Modifier.height(12.dp))
            EcooiaTextField(value = uiState.password, onValueChange = viewModel::onPasswordChange, label = "Contraseña", visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done))
            Spacer(Modifier.height(8.dp))
            Text("Mínimo 8 caracteres: mayúscula, minúscula, número y carácter especial", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            EcooiaButton(text = "Crear cuenta", onClick = viewModel::onRegisterClick, isLoading = uiState.isLoading)
            Spacer(Modifier.height(16.dp))
            EcooiaButton(text = "Ya tengo cuenta", onClick = onNavigateBack, style = EcooiaButtonStyle.Text)
        }
    }
}
