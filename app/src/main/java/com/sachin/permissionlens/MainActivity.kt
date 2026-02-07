package com.sachin.permissionlens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.sachin.permissionlens.ui.components.FloatingBottomBar
import com.sachin.permissionlens.ui.navigation.PermissionLensNavHost
import com.sachin.permissionlens.ui.theme.PermissionLensTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PermissionLensTheme {
                val navController = rememberNavController()
                
                Box(modifier = Modifier.fillMaxSize()) {
                    PermissionLensNavHost(navController = navController)
                    
                    FloatingBottomBar(
                        navController = navController,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding() // avoid overlapping system gesture bar
                    )
                }
            }
        }
    }
}