package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CalorieRed
import com.example.ui.theme.NeonGymGreen
import com.example.ui.theme.WaterBlue

@Composable
fun TrackerScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val isTracking by viewModel.isTrackingActive.collectAsState()
    val activeType by viewModel.activeWorkoutType.collectAsState()
    val durationSec by viewModel.activeDurationSec.collectAsState()
    val steps by viewModel.activeSteps.collectAsState()
    val distance by viewModel.activeDistanceKm.collectAsState()
    val calories by viewModel.activeCalories.collectAsState()

    var selectedTypeBySetup by remember { mutableStateOf("Run") }

    val exercisesList = listOf(
        WorkoutTypeItem("Run", "Running", Icons.Default.DirectionsRun, NeonGymGreen),
        WorkoutTypeItem("Cycle", "Cycling", Icons.Default.DirectionsBike, CyberCyan),
        WorkoutTypeItem("Walk", "Walking", Icons.AutoMirrored.Filled.DirectionsWalk, WaterBlue),
        WorkoutTypeItem("Gym", "Gym Activity", Icons.Default.FitnessCenter, CalorieRed),
        WorkoutTypeItem("Yoga", "Yoga/Stretch", Icons.Default.Spa, NeonGymGreen)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        
        if (!isTracking) {
            // SETUP SESSION HUD
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Launch Live Track",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = "Select your current sport discipline to begin tracking real-time statistics.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // Sports Horizontal Selection Card Lazy Row
                Text(
                    text = "DISCIPLINE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(exercisesList) { exercise ->
                        val isSelected = selectedTypeBySetup == exercise.id
                        val borderCardColor by animateColorAsState(
                            targetValue = if (isSelected) exercise.accentColor else Color.Transparent,
                            label = "border"
                        )
                        Card(
                            modifier = Modifier
                                .width(120.dp)
                                .height(130.dp)
                                .clickable { selectedTypeBySetup = exercise.id }
                                .testTag("select_${exercise.id.lowercase()}"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = CircleShape,
                                    color = if (isSelected) exercise.accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.background
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = exercise.icon,
                                            contentDescription = exercise.label,
                                            tint = if (isSelected) exercise.accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = exercise.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) exercise.accentColor else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Big Start Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = { viewModel.startTracking(selectedTypeBySetup) },
                    modifier = Modifier
                        .size(150.dp)
                        .testTag("start_workout_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGymGreen
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start Track",
                            tint = Color.Black,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "START",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "GPS & Step Accelerometer ready",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = NeonGymGreen,
                    modifier = Modifier.alpha(0.80f)
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

        } else {
            // LIVE REAL TIME HUD DISPLAY ACTIVE
            val activeColor = exercisesList.find { it.id == activeType }?.accentColor ?: NeonGymGreen
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live Status Sensor Pulsar
                val pulseAlpha by rememberInfiniteTransition(label = "pulse").animateFloat(
                    initialValue = 0.4f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800),
                        repeatMode = RepeatMode.Reverse
                    ), label = "pulse"
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Red.copy(alpha = 0.15f))
                        .padding(vertical = 6.dp, horizontal = 12.dp)
                        .alpha(pulseAlpha)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sensors,
                        contentDescription = "Recording",
                        tint = Color.Red,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "LIVE RECORDING: ${activeType.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.Red
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Timer HUD Output
                Text(
                    text = formatDuration(durationSec),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 62.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    ),
                    color = activeColor
                )
                Text(
                    text = "ELAPSED DURATION",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            // Real Time Stats Matrix Board
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Stat 1: Distance
                    LivestateCard(
                        value = String.format("%.2f", distance),
                        label = "Distance (KM)",
                        color = CyberCyan,
                        icon = Icons.Default.DirectionsRun,
                        modifier = Modifier.weight(1f)
                    )

                    // Stat 2: Calories
                    LivestateCard(
                        value = "$calories",
                        label = "Energy (KCAL)",
                        color = CalorieRed,
                        icon = Icons.Default.LocalFireDepartment,
                        modifier = Modifier.weight(1f)
                    )
                }

                AnimatedVisibility(visible = activeType == "Run" || activeType == "Walk") {
                    // Stat 3: Steps
                    LivestateCard(
                        value = String.format("%,d", steps),
                        label = "Recorded Steps",
                        color = NeonGymGreen,
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Controls pad
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 60.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Discard Button
                Button(
                    onClick = { viewModel.discardActiveWorkout() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .width(130.dp)
                        .testTag("discard_workout_button")
                ) {
                    Text(text = "Discard", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                // Stop & Save Button
                Button(
                    onClick = { viewModel.stopAndSaveActiveWorkout() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGymGreen
                    ),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .width(160.dp)
                        .testTag("stop_workout_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Save",
                            tint = Color.Black
                        )
                        Text(text = "Save Record", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun LivestateCard(
    value: String,
    label: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.12f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                ),
                color = color
            )
        }
    }
}

// Format duration helper
fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}

data class WorkoutTypeItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accentColor: Color
)
