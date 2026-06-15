package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.PlusOne
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyProgress
import com.example.data.WorkoutSession
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CalorieRed
import com.example.ui.theme.NeonGymGreen
import com.example.ui.theme.WaterBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.todayProgress.collectAsState()
    val workouts by viewModel.allWorkouts.collectAsState()
    val recentProgressList by viewModel.recentProgress.collectAsState()
    val pedometerStatus by viewModel.pedometerStatus.collectAsState()
    val pedometerSessionSteps by viewModel.pedometerSessionSteps.collectAsState()

    // Fallback safe models
    val safeProgress = progress ?: DailyProgress(
        date = viewModel.todayDate,
        steps = 0,
        calories = 0,
        activeMinutes = 0,
        waterIntakeMl = 0
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            HeaderSection()
        }

        // Physical real-time step counter status card
        item {
            PedometerStatusCard(
                status = pedometerStatus,
                sessionSteps = pedometerSessionSteps,
                totalSteps = safeProgress.steps
            )
        }

        // Circular Ring Dashboard stats
        item {
            RingsOverviewSection(safeProgress)
        }

        // Interactive Increment controls + Water logging
        item {
            QuickLogSection(
                onAddSteps = { viewModel.addManualSteps(1000) },
                onAddWater = { viewModel.addHydration(250) }
            )
        }

        // Custom Analytics Weekly Chart
        item {
            WeeklyProgressChartCard(recentProgressList)
        }

        // Recent workout activities
        item {
            Text(
                text = "Recent Sessions (${workouts.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (workouts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsRun,
                            contentDescription = "Empty Workouts",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No completed sessions saved yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Head to the Live Tracker to start your first session!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(workouts, key = { it.id }) { workout ->
                WorkoutItemCard(
                    workout = workout,
                    onDelete = { viewModel.deleteWorkout(workout.id) }
                )
            }
        }

        // Bottom space so navigation doesn't truncate lists
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun HeaderSection() {
    val dateString = remember {
        SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault()).format(Date())
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "FITPULSE",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = NeonGymGreen
                )
            )
            Text(
                text = dateString,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            )
        }
        
        // Premium user avatar simulation
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(NeonGymGreen, CyberCyan)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "FP",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            )
        }
    }
}

@Composable
fun RingsOverviewSection(progress: DailyProgress) {
    val stepPercentage = (progress.steps.toFloat() / 10000f).coerceIn(0f, 1f)
    val calPercentage = (progress.calories.toFloat() / 600f).coerceIn(0f, 1f)
    val activePercentage = (progress.activeMinutes.toFloat() / 45f).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Nested Dynamic Ring Graphic
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .weight(1.2f),
                contentAlignment = Alignment.Center
            ) {
                // outer ring: steps (Neon Green)
                CircularProgressIndicator(
                    progress = { stepPercentage },
                    modifier = Modifier.fillMaxSize(),
                    color = NeonGymGreen,
                    strokeWidth = 10.dp,
                    trackColor = NeonGymGreen.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round,
                )
                // middle ring: calories (Calorie Red)
                CircularProgressIndicator(
                    progress = { calPercentage },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    color = CalorieRed,
                    strokeWidth = 10.dp,
                    trackColor = CalorieRed.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round,
                )
                // inner ring: active minutes (Cyber Cyan)
                CircularProgressIndicator(
                    progress = { activePercentage },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(36.dp),
                    color = CyberCyan,
                    strokeWidth = 10.dp,
                    trackColor = CyberCyan.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round,
                )
                
                // Centered Heartbeat core icon
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Rings",
                    tint = CalorieRed,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Metrics Legend Lists
            Column(
                modifier = Modifier.weight(1.5f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Steps metric
                MetricRow(
                    title = "Steps Taken",
                    value = String.format("%,d", progress.steps),
                    target = "10,000",
                    color = NeonGymGreen,
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk
                )
                // Calories metric
                MetricRow(
                    title = "Work Calories",
                    value = "${progress.calories} kcal",
                    target = "600",
                    color = CalorieRed,
                    icon = Icons.Default.LocalFireDepartment
                )
                // Active minutes metric
                MetricRow(
                    title = "Active Dev",
                    value = "${progress.activeMinutes} min",
                    target = "45",
                    color = CyberCyan,
                    icon = Icons.Default.Timer
                )
            }
        }
    }
}

@Composable
fun MetricRow(
    title: String,
    value: String,
    target: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.15f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = color
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "/ $target",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                )
            }
        }
    }
}

@Composable
fun QuickLogSection(
    onAddSteps: () -> Unit,
    onAddWater: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Steps logging card
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onAddSteps() }
                .testTag("log_steps_button"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = NeonGymGreen.copy(alpha = 0.1f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlusOne,
                            contentDescription = "Add Steps",
                            tint = NeonGymGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "+1k Steps",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Quick steps log",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    )
                }
            }
        }

        // Quick Water Hydration logging card
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onAddWater() }
                .testTag("log_water_button"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = WaterBlue.copy(alpha = 0.1f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = "Log Water",
                            tint = WaterBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "+250ml Water",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = WaterBlue)
                    )
                    Text(
                        text = "Track hydration",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyProgressChartCard(progressList: List<DailyProgress>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Weekly Step Trends",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (progressList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Insufficient history data to chart.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Draw custom reactive Canvas bar graph!
                val reversedList = remember(progressList) { progressList.sortedBy { it.date } }
                val maxSteps = remember(reversedList) {
                    reversedList.maxOfOrNull { it.steps }?.toFloat()?.coerceAtLeast(100f) ?: 10000f
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .padding(vertical = 8.dp)
                ) {
                    val barCount = reversedList.size
                    val spacing = 32.dp.toPx()
                    val totalSpacingWidth = spacing * (barCount - 1)
                    val barWidth = ((size.width - totalSpacingWidth) / barCount).coerceAtLeast(8.dp.toPx())

                    reversedList.forEachIndexed { idx, day ->
                        val ratio = day.steps.toFloat() / maxSteps
                        val barHeight = size.height * ratio * 0.85f // 85% height boundary
                        
                        val x = idx * (barWidth + spacing)
                        val y = size.height - barHeight

                        // draw steps bar with rich brush gradients
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(NeonGymGreen, CyberCyan)
                            ),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(10f, 10f)
                        )

                        // Draw simple day indicator string below
                        // Draw vertical grids or lines
                    }
                }
                
                // Days names labels row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    reversedList.forEach { day ->
                        val label = remember(day) {
                            try {
                                val dateObj = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(day.date)
                                if (dateObj != null) {
                                    SimpleDateFormat("E", Locale.getDefault()).format(dateObj)
                                } else ""
                            } catch (e: Exception) {
                                ""
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutItemCard(
    workout: WorkoutSession,
    onDelete: () -> Unit
) {
    val durationText = remember(workout.duration) {
        val minutes = workout.duration / 60
        val remainingSeconds = workout.duration % 60
        if (minutes > 0) "${minutes}m ${remainingSeconds}s" else "${remainingSeconds}s"
    }

    val icon = when (workout.type) {
        "Run" -> Icons.Default.DirectionsRun
        "Cycle" -> Icons.Default.DirectionsBike
        "Walk" -> Icons.AutoMirrored.Filled.DirectionsWalk
        "Gym", "Strength" -> Icons.Default.FitnessCenter
        "Yoga", "Spa" -> Icons.Default.Spa
        else -> Icons.Default.DirectionsRun
    }
    
    val colorAccent = when (workout.type) {
        "Run" -> NeonGymGreen
        "Cycle" -> CyberCyan
        "Walk" -> WaterBlue
        else -> CalorieRed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorAccent.copy(alpha = 0.15f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = workout.type,
                            tint = colorAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Column {
                    Text(
                        text = "${workout.type} Workout",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = durationText,
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        if (workout.distance > 0) {
                            Text(
                                text = "•  ${String.format("%.2f", workout.distance)} km",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "•  ${workout.calories} kcal",
                            style = MaterialTheme.typography.bodySmall.copy(color = CalorieRed, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Session"
                )
            }
        }
    }
}

@Composable
fun PedometerStatusCard(
    status: String,
    sessionSteps: Int,
    totalSteps: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pedometer_status_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (status.contains("Active")) NeonGymGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pulsating status dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (status.contains("Active")) NeonGymGreen else Color.Gray)
                )

                Column {
                    Text(
                        text = "Hardware Pedometer",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (status.contains("Active")) NeonGymGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format("%,d", totalSteps),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = NeonGymGreen
                    )
                )
                Text(
                    text = "Daily Total",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
