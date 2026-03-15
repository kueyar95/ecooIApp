package com.ecooia.core.common.model

data class Organization(
    val id: String,
    val name: String,
    val plan: OrgPlan = OrgPlan.Free
)

enum class OrgPlan {
    Free, Core, Connect, Evolution
}
