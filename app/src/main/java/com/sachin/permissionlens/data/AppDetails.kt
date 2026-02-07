package com.sachin.permissionlens.data

import android.graphics.drawable.Drawable

data class AppDetails(
    val basicInfo: AppRiskInfo,
    val riskDescription: String, // "Why this may be risky"
    val permissions: List<PermissionInfo>
)
