package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {

    // --- WORKOUT SESSIONS ---
    @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
    fun getAllWorkouts(): Flow<List<WorkoutSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(session: WorkoutSession): Long

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteWorkout(id: Int)

    // --- DAILY PROGRESS ---
    @Query("SELECT * FROM daily_progress WHERE date = :date")
    fun getDailyProgress(date: String): Flow<DailyProgress?>

    @Query("SELECT * FROM daily_progress WHERE date = :date")
    suspend fun getDailyProgressSnapshot(date: String): DailyProgress?

    @Query("SELECT * FROM daily_progress ORDER BY date DESC LIMIT 7")
    fun getRecentProgress(): Flow<List<DailyProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyProgress(progress: DailyProgress)

    // --- SOCIAL CHALLENGES ---
    @Query("SELECT * FROM social_challenges")
    fun getAllChallenges(): Flow<List<SocialChallenge>>

    @Query("SELECT * FROM social_challenges WHERE id = :id")
    suspend fun getChallengeById(id: String): SocialChallenge?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<SocialChallenge>)

    @Query("UPDATE social_challenges SET enrolled = :enrolled WHERE id = :challengeId")
    suspend fun updateChallengeEnrollment(challengeId: String, enrolled: Boolean)

    // --- LEADERBOARD ENTRIES ---
    @Query("SELECT * FROM challenge_leaderboard WHERE challengeId = :challengeId ORDER BY score DESC")
    fun getLeaderboard(challengeId: String): Flow<List<ChallengeLeaderboardEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardEntries(entries: List<ChallengeLeaderboardEntry>)

    @Query("UPDATE challenge_leaderboard SET score = :score WHERE challengeId = :challengeId AND isCurrentUser = 1")
    suspend fun updateCurrentUserLeaderboardScore(challengeId: String, score: Float)

    @Query("DELETE FROM challenge_leaderboard WHERE challengeId = :challengeId")
    suspend fun deleteLeaderboardForChallenge(challengeId: String)
}
