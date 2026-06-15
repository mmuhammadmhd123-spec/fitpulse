package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "Run", "Walk", "Cycle", "Strength", "Yoga"
    val startTime: Long, // timestamp
    val duration: Long, // in seconds
    val distance: Double, // in km
    val calories: Int, // kcal burned
    val steps: Int, // steps taken during workout
    val avgHeartRate: Int = 120
)

@Entity(tableName = "daily_progress")
data class DailyProgress(
    @PrimaryKey val date: String, // format "YYYY-MM-DD"
    val steps: Int,
    val calories: Int, // kcal burned
    val activeMinutes: Int,
    val waterIntakeMl: Int = 0,
    val sleepMinutes: Int = 0
)

@Entity(tableName = "social_challenges")
data class SocialChallenge(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String, // "STEPS", "DISTANCE", "CALORIES", "WORKOUTS"
    val target: Float,
    val enrolled: Boolean = false,
    val daysRemaining: Int = 7,
    val prizeBadge: String
)

@Entity(tableName = "challenge_leaderboard")
data class ChallengeLeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val challengeId: String,
    val userName: String,
    val score: Float,
    val rank: Int,
    val isCurrentUser: Boolean = false,
    val avatarUrl: String = "" // for simple SVG seed
)
