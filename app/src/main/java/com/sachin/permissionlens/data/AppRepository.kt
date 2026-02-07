package com.sachin.permissionlens.data

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import com.sachin.permissionlens.ui.theme.DangerRed
import com.sachin.permissionlens.ui.theme.SafeGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    // Dangerous permissions to look for
    private val dangerousPermissions = listOf(
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.READ_CALL_LOG",
        "android.permission.READ_SMS",
        "android.permission.SEND_SMS",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE"
    )

    suspend fun getInstalledApps(): List<AppRiskInfo> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        // Query all packages, including permissions
        val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)

        packages.mapNotNull { packageInfo ->
            // Filter out system apps? (Optional: keeping some for now but filtering base system apps often helps noise)
            // For now, let's include non-system apps or apps that have been updated
            /*
            if ((packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
            ) {
                return@mapNotNull null
            }
             */

            val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val icon = packageManager.getApplicationIcon(appInfo)

            val requestedPermissions = packageInfo.requestedPermissions
            var dangerousCount = 0

            requestedPermissions?.forEach { permission ->
                if (dangerousPermissions.contains(permission)) {
                    dangerousCount++
                }
            }

            // Simple risk logic
            val riskScore = calculateRiskScore(dangerousCount)
            val riskLevel = getRiskLevel(riskScore)

            AppRiskInfo(
                packageName = packageInfo.packageName,
                appName = appName,
                icon = icon,
                riskScore = riskScore,
                riskLevel = riskLevel,
                dangerousPermissionsCount = dangerousCount
            )
        }.sortedByDescending { it.riskScore }
    }

    suspend fun getAppDetails(packageName: String): AppDetails? = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        try {
            val packageInfo =
                packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            val appInfo = packageInfo.applicationInfo ?: return@withContext null
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val icon = packageManager.getApplicationIcon(appInfo)

            val requestedPermissions = packageInfo.requestedPermissions ?: emptyArray()
            val permissionInfos = requestedPermissions.map { permission ->
                mapPermissionToInfo(permission)
            }
                .sortedBy { it.riskLevel.ordinal } // High risk (ordinal 0) first if enum is HIGH, MEDIUM, LOW

            val dangerousCount = permissionInfos.count { it.riskLevel == RiskLevel.HIGH }
            val riskScore = calculateRiskScore(dangerousCount)
            val riskLevel = getRiskLevel(riskScore)

            val basicInfo = AppRiskInfo(
                packageName = packageName,
                appName = appName,
                icon = icon,
                riskScore = riskScore,
                riskLevel = riskLevel,
                dangerousPermissionsCount = dangerousCount
            )

            val riskDescription = generateRiskDescription(permissionInfos)

            AppDetails(
                basicInfo = basicInfo,
                riskDescription = riskDescription,
                permissions = permissionInfos
            )

        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    private fun generateRiskDescription(permissions: List<PermissionInfo>): String {
        val hasCamera = permissions.any { it.permissionName == "android.permission.CAMERA" }
        val hasMic = permissions.any { it.permissionName == "android.permission.RECORD_AUDIO" }
        val hasLocation = permissions.any { it.permissionName.contains("LOCATION") }
        val hasContacts =
            permissions.any { it.permissionName == "android.permission.READ_CONTACTS" }
        val hasStorage = permissions.any { it.permissionName.contains("STORAGE") }

        return buildString {
            append("This app can ")
            val parts = mutableListOf<String>()
            if (hasLocation) parts.add("track your physical location")
            if (hasCamera || hasMic) parts.add("access your camera or microphone")
            if (hasContacts) parts.add("read your contact list")
            if (hasStorage) parts.add("access shared files")

            if (parts.isEmpty()) {
                append("access basic device features.")
            } else {
                append(parts.joinToString(", "))
                append(". If this is not essential for its core function, it may be a privacy risk.")
            }
        }
    }

    private fun mapPermissionToInfo(permission: String): PermissionInfo {
        return when (permission) {
            "android.permission.CAMERA" -> PermissionInfo(
                permission,
                "Camera",
                "Take photos and record video",
                RiskLevel.HIGH,
                PermissionCategory.CAMERA_MIC
            )

            "android.permission.RECORD_AUDIO" -> PermissionInfo(
                permission,
                "Microphone",
                "Record audio",
                RiskLevel.HIGH,
                PermissionCategory.CAMERA_MIC
            )

            "android.permission.ACCESS_FINE_LOCATION" -> PermissionInfo(
                permission,
                "Precise Location",
                "Access exact location using GPS",
                RiskLevel.HIGH,
                PermissionCategory.LOCATION
            )

            "android.permission.ACCESS_COARSE_LOCATION" -> PermissionInfo(
                permission,
                "Approximate Location",
                "Access location based on network",
                RiskLevel.MEDIUM,
                PermissionCategory.LOCATION
            )

            "android.permission.READ_CONTACTS" -> PermissionInfo(
                permission,
                "Read Contacts",
                "Access your address book",
                RiskLevel.HIGH,
                PermissionCategory.CONTACTS_SMS
            )

            "android.permission.WRITE_CONTACTS" -> PermissionInfo(
                permission,
                "Modify Contacts",
                "Add or change contacts",
                RiskLevel.MEDIUM,
                PermissionCategory.CONTACTS_SMS
            )

            "android.permission.READ_SMS" -> PermissionInfo(
                permission,
                "Read SMS",
                "Read text messages",
                RiskLevel.HIGH,
                PermissionCategory.CONTACTS_SMS
            )

            "android.permission.SEND_SMS" -> PermissionInfo(
                permission,
                "Send SMS",
                "Send text messages (may cost money)",
                RiskLevel.HIGH,
                PermissionCategory.CONTACTS_SMS
            )

            "android.permission.READ_EXTERNAL_STORAGE" -> PermissionInfo(
                permission,
                "Read Storage",
                "Access photos and media",
                RiskLevel.MEDIUM,
                PermissionCategory.STORAGE
            )

            "android.permission.WRITE_EXTERNAL_STORAGE" -> PermissionInfo(
                permission,
                "Write Storage",
                "Save files to device",
                RiskLevel.MEDIUM,
                PermissionCategory.STORAGE
            )

            "android.permission.INTERNET" -> PermissionInfo(
                permission,
                "Internet",
                "Full network access",
                RiskLevel.LOW,
                PermissionCategory.NETWORK
            )

            else -> PermissionInfo(
                permission,
                permission.substringAfterLast("."),
                "Standard app permission",
                RiskLevel.LOW,
                PermissionCategory.OTHER
            )
        }
    }

    private fun calculateRiskScore(dangerousCount: Int): Int {
        // Base arbitrary logic: each dangerous permission adds 15 points, max 100
        val score = dangerousCount * 15
        return score.coerceAtMost(100)
    }

    private fun getRiskLevel(score: Int): RiskLevel {
        return when {
            score >= 70 -> RiskLevel.HIGH
            score >= 30 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
    }

    suspend fun getPrivacySummary(): PrivacySummary = withContext(Dispatchers.IO) {
        val allApps = getInstalledApps() // Reuse existing fetch logic

        val totalApps = allApps.size
        val highRisk = allApps.count { it.riskLevel == RiskLevel.HIGH }
        val mediumRisk = allApps.count { it.riskLevel == RiskLevel.MEDIUM }
        val lowRisk = allApps.count { it.riskLevel == RiskLevel.LOW }

        // Calculate average score for the device (inverse of risk, so higher is better? Or stick to "Risk Score"?)
        // User asked for "Device Privacy Score" - typically High Score = Good Privacy.
        // But our apps have "High Risk Score" (100 = bad).
        // Let's invert it: Device Score = 100 - Average Risk Score.

        val avgRiskScore =
            if (totalApps > 0) allApps.map { it.riskScore }.average().toInt() else 0
        val devicePrivacyScore = (100 - avgRiskScore).coerceIn(0, 100)

        // Count apps with sensitive permissions for insights
        // We need to peek into details or assume based on risk.
        // Since getInstalledApps already counts dangerous permissions, we can sum that up roughly.
        val sensitiveCount = allApps.sumOf { it.dangerousPermissionsCount }

        PrivacySummary(
            overallScore = devicePrivacyScore,
            totalApps = totalApps,
            highRiskApps = highRisk,
            mediumRiskApps = mediumRisk,
            lowRiskApps = lowRisk,
            sensitivePermissionCount = sensitiveCount
        )
    }
    }
