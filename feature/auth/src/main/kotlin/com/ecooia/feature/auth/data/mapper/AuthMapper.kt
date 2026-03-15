package com.ecooia.feature.auth.data.mapper

import com.ecooia.core.common.model.SystemRole
import com.ecooia.core.common.model.User
import com.ecooia.core.database.entity.UserEntity
import com.ecooia.core.network.api.ProfileResponse
import com.ecooia.core.network.api.UserDto

fun UserDto.toDomain(): User = User(
    id = id, email = email, fullName = fullName, orgId = orgId, role = parseRole(role)
)

fun ProfileResponse.toDomain(): User = User(
    id = id, email = email, fullName = fullName, orgId = orgId, role = parseRole(role),
    avatarUrl = avatarUrl, position = position, department = department,
    isActive = isActive, emailVerified = emailVerified, assignedModules = assignedModules
)

fun User.toEntity(): UserEntity = UserEntity(
    id = id, email = email, fullName = fullName, orgId = orgId, role = role.name,
    avatarUrl = avatarUrl, position = position, department = department,
    isActive = isActive, emailVerified = emailVerified,
    assignedModules = assignedModules.joinToString(","), cachedAt = System.currentTimeMillis()
)

fun UserEntity.toDomain(): User = User(
    id = id, email = email, fullName = fullName, orgId = orgId,
    role = try { SystemRole.valueOf(role) } catch (_: Exception) { SystemRole.Viewer },
    avatarUrl = avatarUrl, position = position, department = department,
    isActive = isActive, emailVerified = emailVerified,
    assignedModules = assignedModules.split(",").filter { it.isNotBlank() }
)

private fun parseRole(role: String): SystemRole = when (role) {
    "super_admin" -> SystemRole.SuperAdmin
    "admin" -> SystemRole.Admin
    "editor" -> SystemRole.Editor
    "viewer" -> SystemRole.Viewer
    "external_consultant" -> SystemRole.ExternalConsultant
    else -> SystemRole.Viewer
}
