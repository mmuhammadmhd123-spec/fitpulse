package com.example.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChallengeLeaderboardEntry
import com.example.data.SocialChallenge
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CalorieRed
import com.example.ui.theme.NeonGymGreen
import com.example.ui.theme.WaterBlue

@Composable
fun SocialScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val challenges by viewModel.challengesList.collectAsState()
    val selectedId by viewModel.selectedChallengeId.collectAsState()
    val leaderboard by viewModel.leaderboardFlow.collectAsState()

    val currentSelectedChallenge = remember(challenges, selectedId) {
        challenges.find { it.id == selectedId }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Arena Welcome
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "Social Arena",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                )
                Text(
                    text = "Join global challenges and push limits side-by-side with your friends.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
            }
        }

        // Available Group Challenges Section Header
        item {
            Text(
                text = "COMMUNITY CHALLENGES (${challenges.size})",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp),
                color = NeonGymGreen,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(challenges, key = { it.id }) { challenge ->
            val isSelected = challenge.id == selectedId
            ChallengeCardItem(
                challenge = challenge,
                isSelected = isSelected,
                onClick = { viewModel.selectChallenge(challenge.id) },
                onJoinToggle = { viewModel.toggleChallengeEnrollment(challenge) }
            )
        }

        // Leaderboard Matrix Board section
        if (currentSelectedChallenge != null) {
            item {
                Text(
                    text = "LEADERBOARD: ${currentSelectedChallenge.title.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp),
                    color = CyberCyan,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            if (currentSelectedChallenge.enrolled) {
                if (leaderboard.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No participants listed for this challenge yet.")
                            }
                        }
                    }
                } else {
                    items(leaderboard, key = { it.id }) { entry ->
                        LeaderboardRowItem(
                            entry = entry,
                            challengeCategory = currentSelectedChallenge.category,
                            onCheer = { viewModel.saluteLeaderboardCompetitor(entry.userName) }
                        )
                    }
                }
            } else {
                item {
                    ChallengeLockedState(
                        title = currentSelectedChallenge.title,
                        onJoin = { viewModel.toggleChallengeEnrollment(currentSelectedChallenge) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun ChallengeCardItem(
    challenge: SocialChallenge,
    isSelected: Boolean,
    onClick: () -> Unit,
    onJoinToggle: () -> Unit
) {
    val highlightColor = when (challenge.category) {
        "STEPS" -> NeonGymGreen
        "DISTANCE" -> CyberCyan
        "CALORIES" -> CalorieRed
        else -> WaterBlue
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("challenge_card_${challenge.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Badge prize tag
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = highlightColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = challenge.prizeBadge,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = highlightColor),
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 10.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Days Remaining",
                        tint = CalorieRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${challenge.daysRemaining} days left",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = CalorieRed)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = challenge.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 6.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val targetText = when (challenge.category) {
                    "STEPS" -> "${String.format("%,d", challenge.target.toInt())} steps"
                    "DISTANCE" -> "${challenge.target} km"
                    "CALORIES" -> "${challenge.target.toInt()} kcal"
                    else -> "${challenge.target}"
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = "Participants",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Goal: $targetText",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Enroll toggle
                if (challenge.enrolled) {
                    Button(
                        onClick = onJoinToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("leave_challenge_${challenge.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Registered",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Leave", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onJoinToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = highlightColor,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("join_challenge_${challenge.id}")
                    ) {
                        Text("Join Race", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardRowItem(
    entry: ChallengeLeaderboardEntry,
    challengeCategory: String,
    onCheer: () -> Unit
) {
    val isCurrentUser = entry.isCurrentUser
    val highlightBorder = if (isCurrentUser) NeonGymGreen else Color.Transparent
    
    val scoreSuffix = when (challengeCategory) {
        "STEPS" -> "steps"
        "DISTANCE" -> "km"
        "CALORIES" -> "kcal"
        else -> ""
    }

    val scoreFormatted = when (challengeCategory) {
        "STEPS" -> String.format("%,d", entry.score.toInt())
        "DISTANCE" -> String.format("%.1f", entry.score)
        "CALORIES" -> String.format("%.0f", entry.score)
        else -> "${entry.score}"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_user_${entry.userName.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) NeonGymGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = if (isCurrentUser) androidx.compose.foundation.BorderStroke(1.5.dp, NeonGymGreen.copy(alpha = 0.4f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Rank Number Pill
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when (entry.rank) {
                                1 -> Color(0xFFFFD700) // Golden
                                2 -> Color(0xFFC0C0C0) // Silver
                                3 -> Color(0xFFCD7F32) // Bronze
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${entry.rank}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = if (entry.rank in 1..3) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                // Avatar and Name
                Column {
                    Text(
                        text = if (isCurrentUser) "Yourself (You)" else entry.userName,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (isCurrentUser) FontWeight.ExtraBold else FontWeight.Bold
                        ),
                        color = if (isCurrentUser) NeonGymGreen else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$scoreFormatted $scoreSuffix",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // Interactive "Cheer" Button
            if (!isCurrentUser) {
                Button(
                    onClick = onCheer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan.copy(alpha = 0.12f),
                        contentColor = CyberCyan
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Cheer",
                            modifier = Modifier.size(12.dp)
                        )
                        Text("Cheer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Leaderboard Core User",
                    tint = NeonGymGreen,
                    modifier = Modifier
                        .size(28.dp)
                        .padding(end = 6.dp)
                )
            }
        }
    }
}

@Composable
fun ChallengeLockedState(
    title: String,
    onJoin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.GroupAdd,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Leaderboard Locked",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Text(
                text = "To compete, compare status, and view peer ranks for \"$title\", you must first enroll in this challenge.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onJoin,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Join and Unlock", fontWeight = FontWeight.Bold)
            }
        }
    }
}
