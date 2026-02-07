package com.sachin.permissionlens.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.sachin.permissionlens.ui.navigation.AppList
import com.sachin.permissionlens.ui.navigation.Home
import com.sachin.permissionlens.ui.navigation.PrivacySummary
import com.sachin.permissionlens.ui.navigation.Scanning
import com.sachin.permissionlens.ui.theme.RoyalBlue

sealed class BottomNavItem(
    val route: Any,
    val icon: ImageVector,
    val label: String
) {
    object HomeItem : BottomNavItem(Home, Icons.Default.Home, "Home")
    object AppsItem : BottomNavItem(AppList, Icons.Default.List, "Apps")
    object SummaryItem : BottomNavItem(PrivacySummary, Icons.Default.Lock, "Privacy")
}

@Composable
fun FloatingBottomBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        BottomNavItem.HomeItem,
        BottomNavItem.AppsItem,
        BottomNavItem.SummaryItem
    )

    // Only show bottom bar on non-scanning screens
    val isVisible = currentDestination?.hasRoute(Scanning::class) == false

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
            shape = CircleShape,
            shadowElevation = 8.dp,
            modifier = Modifier
                .padding(horizontal = 48.dp, vertical = 24.dp)
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    // Check logic handles hierarchy if needed, currently flat
                    val isSelected = currentDestination?.hasRoute(item.route::class) == true
                    
                    BottomBarItem(
                        item = item,
                        isSelected = isSelected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomBarItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Standard Material indication (Ripple)
    val interactionSource = remember { MutableInteractionSource() }
    
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current) { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
            
            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = RoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
