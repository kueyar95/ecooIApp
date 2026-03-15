package com.ecooia.core.ui.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class EcooiaButtonStyle { Primary, Secondary, Danger, Text }

@Composable
fun EcooiaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: EcooiaButtonStyle = EcooiaButtonStyle.Primary,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    val isEnabled = enabled && !isLoading

    when (style) {
        EcooiaButtonStyle.Primary -> Button(
            onClick = onClick, enabled = isEnabled,
            modifier = modifier.fillMaxWidth().height(48.dp)
        ) { ButtonContent(text, isLoading) }

        EcooiaButtonStyle.Secondary -> OutlinedButton(
            onClick = onClick, enabled = isEnabled,
            modifier = modifier.fillMaxWidth().height(48.dp)
        ) { ButtonContent(text, isLoading) }

        EcooiaButtonStyle.Danger -> Button(
            onClick = onClick, enabled = isEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = modifier.fillMaxWidth().height(48.dp)
        ) { ButtonContent(text, isLoading) }

        EcooiaButtonStyle.Text -> TextButton(
            onClick = onClick, enabled = isEnabled, modifier = modifier
        ) { ButtonContent(text, isLoading) }
    }
}

@Composable
private fun ButtonContent(text: String, isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
        Spacer(Modifier.width(8.dp))
    }
    Text(text)
}
