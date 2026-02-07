package com.sachin.permissionlens.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
object Scanning

@Serializable
object AppList

@Serializable
object PrivacySummary

@Serializable
data class AppDetail(val packageName: String)
