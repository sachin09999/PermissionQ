package com.sachin.permissionlens.data

import com.sachin.permissionlens.ui.theme.DangerRed
import com.sachin.permissionlens.ui.theme.RoyalBlue
import com.sachin.permissionlens.ui.theme.SafeGreen
import androidx.compose.ui.graphics.Color

data class PermissionInfo(
    val permissionName: String, // e.g., "android.permission.CAMERA"
    val friendlyName: String,   // e.g., "Camera"
    val description: String,    // e.g., "Take photos and videos"
    val riskLevel: RiskLevel,
    val category: PermissionCategory
)

enum class PermissionCategory(val label: String) {
    LOCATION("Location"),
    CAMERA_MIC("Camera & Microphone"),
    CONTACTS_SMS("Contacts & Messages"),
    STORAGE("Storage"),
    NETWORK("Network"),
    OTHER("Other")
}
