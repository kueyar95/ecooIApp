package com.ecooia.core.common.model

enum class SystemRole {
    SuperAdmin,
    Admin,
    Editor,
    Viewer,
    ExternalConsultant;

    val canManageOrg: Boolean
        get() = this == SuperAdmin || this == Admin

    val canEdit: Boolean
        get() = this != Viewer

    val canSwitchOrg: Boolean
        get() = this == SuperAdmin || this == ExternalConsultant
}
