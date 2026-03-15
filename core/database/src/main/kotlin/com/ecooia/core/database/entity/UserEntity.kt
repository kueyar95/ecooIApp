package com.ecooia.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    @ColumnInfo(name = "full_name") val fullName: String,
    @ColumnInfo(name = "org_id") val orgId: String,
    val role: String,
    @ColumnInfo(name = "avatar_url") val avatarUrl: String? = null,
    val position: String? = null,
    val department: String? = null,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "email_verified") val emailVerified: Boolean = false,
    @ColumnInfo(name = "assigned_modules") val assignedModules: String = "[]",
    @ColumnInfo(name = "cached_at") val cachedAt: Long = System.currentTimeMillis()
)
