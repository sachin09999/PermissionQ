package com.sachin.permissionlens.data

data class PrivacySummary(
    val overallScore: Int, // 0-100
    val totalApps: Int,
    val highRiskApps: Int,
    val mediumRiskApps: Int,
    val lowRiskApps: Int,
    val sensitivePermissionCount: Int // For insight text (e.g., apps with Camera/Location)
)
