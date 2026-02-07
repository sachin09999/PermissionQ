package com.sachin.permissionlens.data

import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.Color
import com.sachin.permissionlens.ui.theme.DangerRed
import com.sachin.permissionlens.ui.theme.RoyalBlue
import com.sachin.permissionlens.ui.theme.SafeGreen

data class AppRiskInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val riskScore: Int, // 0 to 100
    val riskLevel: RiskLevel,
    val dangerousPermissionsCount: Int
)

enum class RiskLevel(val label: String, val color: Color) {
    HIGH("High Risk", DangerRed),
    MEDIUM("Medium Risk", Color(0xFFFFC107)), // Amber/Yellow
    LOW("Low Risk", SafeGreen)
}
