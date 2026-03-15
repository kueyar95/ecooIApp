package com.ecooia.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    Home(route = "home", icon = Icons.Default.Home, label = "Inicio"),
    Core(route = "core", icon = Icons.Default.MenuBook, label = "CORE"),
    Chat(route = "chat", icon = Icons.Default.Chat, label = "Chat"),
    Agents(route = "agents", icon = Icons.Default.SmartToy, label = "Agentes"),
    More(route = "more", icon = Icons.Default.MoreHoriz, label = "Más");
}
