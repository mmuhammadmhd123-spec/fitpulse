package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DashboardScreen
import com.example.ui.FitnessViewModel
import com.example.ui.SocialScreen
import com.example.ui.TrackerScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonGymGreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FitPulseAppShell()
            }
        }
    }
}

@Composable
fun FitPulseAppShell(
    viewModel: FitnessViewModel = viewModel()
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(FitPulseTab.DASHBOARD) }

    // Dynamic Activity Recognition permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.checkAndRegisterSensor()
        } else {
            Toast.makeText(context, "Pedometer is restricted without activity recognition permission.", Toast.LENGTH_LONG).show()
        }
    }

    // Automatically check and request activity permissions on screen display
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            } else {
                viewModel.checkAndRegisterSensor()
            }
        } else {
            viewModel.checkAndRegisterSensor()
        }
    }

    // Direct event notification handler (saves, hydration, steps and cheers)
    LaunchedEffect(key1 = viewModel.eventFlow) {
        viewModel.eventFlow.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .height(84.dp)
                    .testTag("fitpulse_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Dashboard Tab
                NavigationBarItem(
                    selected = currentTab == FitPulseTab.DASHBOARD,
                    onClick = { currentTab = FitPulseTab.DASHBOARD },
                    label = { 
                        Text(
                            text = "Dashboard", 
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            fontSize = 11.sp
                        ) 
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    modifier = Modifier.testTag("tab_dashboard"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonGymGreen,
                        indicatorColor = NeonGymGreen,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )

                // Live Tracker Tab
                NavigationBarItem(
                    selected = currentTab == FitPulseTab.TRACKER,
                    onClick = { currentTab = FitPulseTab.TRACKER },
                    label = { 
                        Text(
                            text = "Live Track", 
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            fontSize = 11.sp
                        ) 
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Tracker"
                        )
                    },
                    modifier = Modifier.testTag("tab_tracker"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonGymGreen,
                        indicatorColor = NeonGymGreen,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )

                // Social Arena Tab
                NavigationBarItem(
                    selected = currentTab == FitPulseTab.SOCIAL,
                    onClick = { currentTab = FitPulseTab.SOCIAL },
                    label = { 
                        Text(
                            text = "Arena", 
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            fontSize = 11.sp
                        ) 
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Arena"
                        )
                    },
                    modifier = Modifier.testTag("tab_social"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonGymGreen,
                        indicatorColor = NeonGymGreen,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (currentTab) {
                FitPulseTab.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                FitPulseTab.TRACKER -> TrackerScreen(viewModel = viewModel)
                FitPulseTab.SOCIAL -> SocialScreen(viewModel = viewModel)
            }
        }
    }
}

enum class FitPulseTab {
    DASHBOARD,
    TRACKER,
    SOCIAL
}
