package com.ecooia.core.common.model

data class User(
    val id: String,
    val email: String,
    val fullName: String,
    val orgId: String,
    val role: SystemRole,
    val avatarUrl: String? = null,
    val position: String? = null,
    val department: String? = null,
    val isActive: Boolean = true,
    val emailVerified: Boolean = false,
    val assignedModules: List<String> = emptyList()
)
