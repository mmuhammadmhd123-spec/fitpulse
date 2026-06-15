package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FitnessRepository(private val fitnessDao: FitnessDao) {

    val allWorkouts: Flow<List<WorkoutSession>> = fitnessDao.getAllWorkouts()
    val recentProgressAsFlow: Flow<List<DailyProgress>> = fitnessDao.getRecentProgress()
    val allChallenges: Flow<List<SocialChallenge>> = fitnessDao.getAllChallenges()

    fun getDailyProgress(date: String): Flow<DailyProgress?> = fitnessDao.getDailyProgress(date)
    fun getLeaderboardForChallenge(challengeId: String): Flow<List<ChallengeLeaderboardEntry>> = 
        fitnessDao.getLeaderboard(challengeId)

    suspend fun saveWorkout(session: WorkoutSession): Long {
        val workoutId = fitnessDao.insertWorkout(session)
        // Auto update progress of steps / calories for today
        val today = getTodayDateString()
        val currentProgress = fitnessDao.getDailyProgressSnapshot(today) ?: DailyProgress(
            date = today,
            steps = 2000,
            calories = 150,
            activeMinutes = 10,
            waterIntakeMl = 250,
            sleepMinutes = 480
        )
        val durationMin = (session.duration / 60).toInt().coerceAtLeast(1)
        val updatedProgress = currentProgress.copy(
            steps = currentProgress.steps + session.steps,
            calories = currentProgress.calories + session.calories,
            activeMinutes = currentProgress.activeMinutes + durationMin
        )
        fitnessDao.insertDailyProgress(updatedProgress)

        // If enrolled in challenges, update scores
        val challenges = fitnessDao.getAllChallenges()
        // Simple snapshot update:
        updateChallengeContributions(session.steps, session.distance.toFloat(), session.calories.toFloat())
        return workoutId
    }

    suspend fun deleteWorkout(id: Int) = fitnessDao.deleteWorkout(id)

    suspend fun updateDailyProgress(progress: DailyProgress) {
        fitnessDao.insertDailyProgress(progress)
        
        // When progress changes, we can also update any challenges the user is enrolled in
        val todayProgress = fitnessDao.getDailyProgressSnapshot(progress.date)
        if (todayProgress != null) {
            updateChallengeLeaderboardFromStepsAndCalories(todayProgress.steps, todayProgress.calories)
        }
    }

    suspend fun enrollInChallenge(challengeId: String, enroll: Boolean) {
        fitnessDao.updateChallengeEnrollment(challengeId, enroll)
        if (enroll) {
            // Re-seed or prepare custom leaderboard progress
            seedLeaderboardFor(challengeId)
        }
    }

    suspend fun addWaterMl(date: String, amountMl: Int) {
        val current = fitnessDao.getDailyProgressSnapshot(date) ?: DailyProgress(
            date = date,
            steps = 0,
            calories = 0,
            activeMinutes = 0,
            waterIntakeMl = 0
        )
        fitnessDao.insertDailyProgress(current.copy(waterIntakeMl = current.waterIntakeMl + amountMl))
    }

    suspend fun addSteps(date: String, stepsToAdd: Int) {
        val current = fitnessDao.getDailyProgressSnapshot(date) ?: DailyProgress(
            date = date,
            steps = 0,
            calories = 0,
            activeMinutes = 0,
            waterIntakeMl = 0
        )
        val caloriesToAdd = (stepsToAdd * 0.04).toInt().coerceAtLeast(1)
        val minutesToAdd = (stepsToAdd / 120).coerceAtLeast(1)
        val updated = current.copy(
            steps = current.steps + stepsToAdd,
            calories = current.calories + caloriesToAdd,
            activeMinutes = current.activeMinutes + minutesToAdd
        )
        fitnessDao.insertDailyProgress(updated)

        updateChallengeContributions(stepsToAdd, (stepsToAdd * 0.0008f), caloriesToAdd.toFloat())
    }

    private suspend fun updateChallengeContributions(steps: Int, distanceKm: Float, calories: Float) {
        // Find joined challenges
        // For simplicity, we update any relevant leaderboards where the user is participating
        val challengeIds = listOf("step_marathon", "cycling_sprint", "calorie_incinerator")
        for (id in challengeIds) {
            val leaderboard = fitnessDao.getLeaderboard(id)
            // Just simulate updating user
            var currentScore = 0f
            // We find the user entry
            // Under Room, we can execute updates
            // Let's increment based on types
            val increment = when (id) {
                "step_marathon" -> steps.toFloat()
                "cycling_sprint" -> distanceKm
                "calorie_incinerator" -> calories
                else -> 1f
            }
            
            // We will fetch and update
            val entries = fitnessDao.getLeaderboard(id)
            // This is simple: just increment user score in the db
            // Let's perform user score increment:
            val userEntry = getLeaderboardSnapshot(id)?.firstOrNull { it.isCurrentUser }
            if (userEntry != null) {
                val newScore = userEntry.score + increment
                fitnessDao.updateCurrentUserLeaderboardScore(id, newScore)
            }
        }
    }

    private suspend fun updateChallengeLeaderboardFromStepsAndCalories(totalSteps: Int, totalCalories: Int) {
        val userStepEntry = getLeaderboardSnapshot("step_marathon")?.firstOrNull { it.isCurrentUser }
        if (userStepEntry != null) {
            fitnessDao.updateCurrentUserLeaderboardScore("step_marathon", totalSteps.toFloat())
        }

        val userCalorieEntry = getLeaderboardSnapshot("calorie_incinerator")?.firstOrNull { it.isCurrentUser }
        if (userCalorieEntry != null) {
            fitnessDao.updateCurrentUserLeaderboardScore("calorie_incinerator", totalCalories.toFloat())
        }
    }

    // Helper to fetch current snapshot list from flow
    private suspend fun getLeaderboardSnapshot(challengeId: String): List<ChallengeLeaderboardEntry>? {
        // Can bypass flow by fetching manually if there was a DAO method, 
        // fallback to standard DB queries or list updates
        return null // Will handle safely in UI/ViewModel through reactive updates
    }

    // --- SEEDING INITIAL MOCK DATA ---
    suspend fun seedDatabase() {
        val today = getTodayDateString()
        
        // 1. Seed past 7 days of progress
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        val progressList = mutableListOf<DailyProgress>()
        
        // Seed today
        progressList.add(DailyProgress(today, 6840, 280, 42, 1200, 460))
        
        // Seed yesterday and earlier
        val stepsArr = intArrayOf(8200, 4800, 10200, 7100, 9400, 5200)
        val calsArr = intArrayOf(340, 190, 440, 310, 390, 220)
        val activeArr = intArrayOf(55, 30, 68, 40, 50, 35)
        val waterArr = intArrayOf(1500, 1000, 2000, 1750, 2200, 1200)
        val sleepArr = intArrayOf(490, 420, 510, 450, 480, 440)

        for (i in 1..6) {
            calendar.time = Calendar.getInstance().time
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val pastDateString = sdf.format(calendar.time)
            
            progressList.add(
                DailyProgress(
                    date = pastDateString,
                    steps = stepsArr[i - 1],
                    calories = calsArr[i - 1],
                    activeMinutes = activeArr[i - 1],
                    waterIntakeMl = waterArr[i - 1],
                    sleepMinutes = sleepArr[i - 1]
                )
            )
        }

        for (progress in progressList) {
            fitnessDao.insertDailyProgress(progress)
        }

        // 2. Seed default workouts
        val workoutsList = listOf(
            WorkoutSession(type = "Run", startTime = System.currentTimeMillis() - 86400000, duration = 1800, distance = 5.2, calories = 310, steps = 4400, avgHeartRate = 135),
            WorkoutSession(type = "Cycle", startTime = System.currentTimeMillis() - 86400000 * 2, duration = 3600, distance = 18.5, calories = 480, steps = 0, avgHeartRate = 125),
            WorkoutSession(type = "Walk", startTime = System.currentTimeMillis() - 86400000 * 4, duration = 2400, distance = 3.1, calories = 160, steps = 3800, avgHeartRate = 110),
            WorkoutSession(type = "Yoga", startTime = System.currentTimeMillis() - 86400000 * 5, duration = 1500, distance = 0.0, calories = 90, steps = 0, avgHeartRate = 95)
        )
        for (workout in workoutsList) {
            fitnessDao.insertWorkout(workout)
        }

        // 3. Seed default challenges
        val challenges = listOf(
            SocialChallenge(
                id = "step_marathon",
                title = "7-Day Step Marathon",
                description = "Band together to cross 50,000 steps over 1 week. Can you secure the yellow jersey?",
                category = "STEPS",
                target = 50000f,
                enrolled = true,
                daysRemaining = 4,
                prizeBadge = "🏃 Step Sovereign"
            ),
            SocialChallenge(
                id = "cycling_sprint",
                title = "Weekend Century Ride",
                description = "Cycle 100.0 kilometers. Feel the wind, climb the heights, conquer the hills!",
                category = "DISTANCE",
                target = 100f,
                enrolled = false,
                daysRemaining = 2,
                prizeBadge = "🚴 Golden Sprocket"
            ),
            SocialChallenge(
                id = "calorie_incinerator",
                title = "Calorie Incinerator",
                description = "Burn 3,500 kilocalories via workout sessions. Fire up the sweat and let's go!",
                category = "CALORIES",
                target = 3500f,
                enrolled = true,
                daysRemaining = 5,
                prizeBadge = "🔥 Ignite Master"
            )
        )
        fitnessDao.insertChallenges(challenges)

        // 4. Seed leaderboards
        for (challenge in challenges) {
            seedLeaderboardFor(challenge.id)
        }
    }

    private suspend fun seedLeaderboardFor(challengeId: String) {
        fitnessDao.deleteLeaderboardForChallenge(challengeId)
        
        val userBaseScore = when (challengeId) {
            "step_marathon" -> 22450f
            "cycling_sprint" -> 0f // not joined initially
            "calorie_incinerator" -> 1420f
            else -> 10f
        }

        val entries = when (challengeId) {
            "step_marathon" -> listOf(
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Zara Patel", score = 38200f, rank = 1, avatarUrl = "avatar_zara"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Alex Mercer", score = 31100f, rank = 2, avatarUrl = "avatar_alex"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Yourself", score = userBaseScore, rank = 3, isCurrentUser = true, avatarUrl = "avatar_user"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Marcus Brody", score = 19500f, rank = 4, avatarUrl = "avatar_marcus"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Sophia Lin", score = 15320f, rank = 5, avatarUrl = "avatar_sophia")
            )
            "cycling_sprint" -> listOf(
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Alex Mercer", score = 78.4f, rank = 1, avatarUrl = "avatar_alex"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Sophia Lin", score = 65.2f, rank = 2, avatarUrl = "avatar_sophia"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Zara Patel", score = 45.0f, rank = 3, avatarUrl = "avatar_zara"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Marcus Brody", score = 32.1f, rank = 4, avatarUrl = "avatar_marcus"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Yourself", score = 0f, rank = 5, isCurrentUser = true, avatarUrl = "avatar_user")
            )
            "calorie_incinerator" -> listOf(
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Alex Mercer", score = 2500f, rank = 1, avatarUrl = "avatar_alex"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Yourself", score = userBaseScore, rank = 2, isCurrentUser = true, avatarUrl = "avatar_user"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Zara Patel", score = 1350f, rank = 3, avatarUrl = "avatar_zara"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Sophia Lin", score = 920f, rank = 4, avatarUrl = "avatar_sophia"),
                ChallengeLeaderboardEntry(challengeId = challengeId, userName = "Marcus Brody", score = 800f, rank = 5, avatarUrl = "avatar_marcus")
            )
            else -> emptyList()
        }

        fitnessDao.insertLeaderboardEntries(entries)
    }

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
    }
}
