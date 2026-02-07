package com.sachin.permissionlens.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.sachin.permissionlens.data.AppDetails
import com.sachin.permissionlens.data.AppRepository
import com.sachin.permissionlens.data.PermissionCategory
import com.sachin.permissionlens.data.PermissionInfo
import com.sachin.permissionlens.data.RiskLevel
import com.sachin.permissionlens.ui.theme.DangerRed
import com.sachin.permissionlens.ui.theme.RoyalBlue
import com.sachin.permissionlens.ui.theme.SafeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
    packageName: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var appDetails by remember { mutableStateOf<AppDetails?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(packageName) {
        val repository = AppRepository(context)
        appDetails = repository.getAppDetails(packageName)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                appDetails?.let { details ->
                    AppDetailContent(details = details)
                } ?: run {
                    Text(
                        text = "App not found",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun AppDetailContent(details: AppDetails) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TOP SECTION: Icon, Name, Risk Ring
        Box(contentAlignment = Alignment.Center) {
            // Risk Ring
            val riskColor = details.basicInfo.riskLevel.color
            Canvas(modifier = Modifier.size(120.dp)) {
                drawCircle(
                    color = riskColor.copy(alpha = 0.2f),
                    style = Stroke(width = 8.dp.toPx())
                )
                drawArc(
                    color = riskColor,
                    startAngle = -90f,
                    sweepAngle = 3.6f * details.basicInfo.riskScore,
                    useCenter = false,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            
            // App Icon
            if (details.basicInfo.icon != null) {
                Image(
                    painter = rememberAsyncImagePainter(model = details.basicInfo.icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = details.basicInfo.appName,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "Privacy Score: ${details.basicInfo.riskScore}",
            style = MaterialTheme.typography.titleMedium.copy(
                color = details.basicInfo.riskLevel.color,
                fontWeight = FontWeight.SemiBold
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // SECTION 1: "Why this may be risky"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(details.basicInfo.riskLevel.color.copy(alpha = 0.1f))
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = details.basicInfo.riskLevel.color,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Why this may be risky",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = details.basicInfo.riskLevel.color
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = details.riskDescription,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // SECTION 2: Permission List
        Text(
            text = "Permissions",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        val groupedPermissions = details.permissions.groupBy { it.category }
        
        // Order categories logic (Custom or iterate enums)
        PermissionCategory.values().forEach { category ->
            val perms = groupedPermissions[category]
            if (!perms.isNullOrEmpty()) {
                PermissionCategorySection(category = category, permissions = perms)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 3: Suggested Action
        Text(
            text = "Suggested Action",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { /* Open settings intent - TODO */ },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            Text("Review permissions in system settings")
        }
        
        Spacer(modifier = Modifier.height(120.dp)) // Padding for Bottom Bar
    }
}

@Composable
fun PermissionCategorySection(
    category: PermissionCategory,
    permissions: List<PermissionInfo>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        permissions.forEach { perm ->
            PermissionItem(permission = perm)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun PermissionItem(permission: PermissionInfo) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dot indicator
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(permission.riskLevel.color)
        )
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(
                text = permission.friendlyName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (permission.riskLevel == RiskLevel.HIGH) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = permission.description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
