package com.example.ui

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChallengeLeaderboardEntry
import com.example.data.DailyProgress
import com.example.data.FitnessRepository
import com.example.data.SocialChallenge
import com.example.data.WorkoutSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Random

class FitnessViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val repository: FitnessRepository
    val todayDate: String

    // Database Flows
    val allWorkouts: StateFlow<List<WorkoutSession>>
    val recentProgress: StateFlow<List<DailyProgress>>
    val challengesList: StateFlow<List<SocialChallenge>>

    private val _selectedChallengeId = MutableStateFlow<String?>("step_marathon")
    val selectedChallengeId = _selectedChallengeId.asStateFlow()

    val leaderboardFlow: StateFlow<List<ChallengeLeaderboardEntry>>

    // Real-Time Active Workout Tracker States
    private val _isTrackingActive = MutableStateFlow(false)
    val isTrackingActive = _isTrackingActive.asStateFlow()

    private val _activeWorkoutType = MutableStateFlow("Run")
    val activeWorkoutType = _activeWorkoutType.asStateFlow()

    private val _activeDurationSec = MutableStateFlow(0)
    val activeDurationSec = _activeDurationSec.asStateFlow()

    private val _activeSteps = MutableStateFlow(0)
    val activeSteps = _activeSteps.asStateFlow()

    private val _activeDistanceKm = MutableStateFlow(0.0)
    val activeDistanceKm = _activeDistanceKm.asStateFlow()

    private val _activeCalories = MutableStateFlow(0)
    val activeCalories = _activeCalories.asStateFlow()

    // Screen/Toast communications
    private val _eventFlow = MutableSharedFlow<String>()
    val eventFlow: SharedFlow<String> = _eventFlow.asSharedFlow()

    private var trackingJob: Job? = null
    private val random = Random()

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.fitnessDao()
        repository = FitnessRepository(dao)
        todayDate = repository.getTodayDateString()

        // Sync local caches
        viewModelScope.launch {
            // Seed database with mock entries if there is no challenge
            val existing = dao.getAllChallenges().first()
            if (existing.isEmpty()) {
                repository.seedDatabase()
            }
        }

        allWorkouts = repository.allWorkouts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        recentProgress = repository.recentProgressAsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        challengesList = repository.allChallenges.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        leaderboardFlow = _selectedChallengeId.flatMapLatest { id ->
            if (id == null) {
                flowOf(emptyList())
            } else {
                repository.getLeaderboardForChallenge(id)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Expose Live Flow for today's dynamic progress
    val todayProgress: StateFlow<DailyProgress?> = repository.getDailyProgress(todayDate).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Pedometer Real-Time Sensor state
    private val _pedometerStatus = MutableStateFlow<String>("Pedometer disconnected")
    val pedometerStatus: StateFlow<String> = _pedometerStatus.asStateFlow()

    private val _pedometerSessionSteps = MutableStateFlow<Int>(0)
    val pedometerSessionSteps: StateFlow<Int> = _pedometerSessionSteps.asStateFlow()

    private var initialStepCount = -1f
    private var isSensorRegistered = false

    fun checkAndRegisterSensor() {
        val context = getApplication<Application>()
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            _pedometerStatus.value = "Needs permission"
            Log.d("FitnessViewModel", "Missing ACTIVITY_RECOGNITION permission.")
            return
        }

        if (isSensorRegistered) {
            Log.d("FitnessViewModel", "Sensor already registered.")
            return
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sensorManager == null) {
            _pedometerStatus.value = "Sensor service unavailable"
            return
        }

        // Try registering TYPE_STEP_DETECTOR first for instant real-time updates
        val stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        if (stepDetector != null) {
            val registered = sensorManager.registerListener(
                this,
                stepDetector,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            if (registered) {
                isSensorRegistered = true
                _pedometerStatus.value = "Active (Real-time tracking)"
                Log.d("FitnessViewModel", "Registered Step Detector Sensor.")
                return
            }
        }

        // Fallback to TYPE_STEP_COUNTER
        val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (stepCounter != null) {
            val registered = sensorManager.registerListener(
                this,
                stepCounter,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            if (registered) {
                isSensorRegistered = true
                _pedometerStatus.value = "Active (Sync tracking)"
                Log.d("FitnessViewModel", "Registered Step Counter Sensor.")
                return
            }
        }

        _pedometerStatus.value = "No hardware sensor"
        Log.d("FitnessViewModel", "No compatible physical step sensors found on device.")
    }

    fun unregisterSensor() {
        if (isSensorRegistered) {
            val sensorManager = getApplication<Application>().getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            sensorManager?.unregisterListener(this)
            isSensorRegistered = false
            _pedometerStatus.value = "Pedometer disconnected"
            Log.d("FitnessViewModel", "Unregistered pedometer sensor listener.")
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> {
                _pedometerSessionSteps.value += 1
                viewModelScope.launch {
                    repository.addSteps(todayDate, 1)
                    _eventFlow.emit("👟 Step detected in real-time!")
                }
            }
            Sensor.TYPE_STEP_COUNTER -> {
                val cumulativeSteps = event.values[0]
                if (initialStepCount < 0) {
                    initialStepCount = cumulativeSteps
                }
                
                val newDiff = (cumulativeSteps - initialStepCount).toInt()
                if (newDiff > _pedometerSessionSteps.value) {
                    val delta = newDiff - _pedometerSessionSteps.value
                    _pedometerSessionSteps.value = newDiff
                    viewModelScope.launch {
                        repository.addSteps(todayDate, delta)
                        _eventFlow.emit("👟 Real-time steps synced: +$delta!")
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }

    override fun onCleared() {
        super.onCleared()
        unregisterSensor()
    }

    fun selectChallenge(id: String) {
        _selectedChallengeId.value = id
    }

    // --- REAL TIME TIMER CORE ---
    fun startTracking(workoutType: String) {
        _activeWorkoutType.value = workoutType
        _activeDurationSec.value = 0
        _activeSteps.value = 0
        _activeDistanceKm.value = 0.0
        _activeCalories.value = 0
        _isTrackingActive.value = true

        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _activeDurationSec.value += 1
                
                // Simulate metric growth based on workout types
                when (workoutType) {
                    "Run" -> {
                        // Pace around ~100-140 steps per minute, ~2 steps/sec
                        if (random.nextFloat() > 0.15) {
                            _activeSteps.value += random.nextInt(3) + 1
                        }
                        // Speed ~8-12 km/h -> ~2.5 meters/sec -> 0.0025 km/sec
                        _activeDistanceKm.value += 0.0024 + random.nextDouble() * 0.0006
                        // Calories ~10-14 kcal/min -> ~0.18 kcal/sec
                        if (_activeDurationSec.value % 5 == 0) {
                            _activeCalories.value += 1
                        }
                    }
                    "Walk" -> {
                        // Steps ~1.5 steps/sec
                        if (random.nextFloat() > 0.3) {
                            _activeSteps.value += 1
                        }
                        // Distance ~4.5 km/h -> 1.25 meters/sec -> 0.0012 km/sec
                        _activeDistanceKm.value += 0.0012 + random.nextDouble() * 0.0003
                        // Calories ~5 kcal/min
                        if (_activeDurationSec.value % 12 == 0) {
                            _activeCalories.value += 1
                        }
                    }
                    "Cycle" -> {
                        // No steps
                        _activeSteps.value = 0
                        // Distance ~20-25 km/h -> 6.2 meters/sec -> 0.0062 km/sec
                        _activeDistanceKm.value += 0.0055 + random.nextDouble() * 0.0015
                        // Calories ~10 kcal/min
                        if (_activeDurationSec.value % 6 == 0) {
                            _activeCalories.value += 1
                        }
                    }
                    else -> { // Gym / Yoga / Strength
                        _activeSteps.value = 0
                        _activeDistanceKm.value = 0.0
                        // Calories ~6 kcal/min
                        if (_activeDurationSec.value % 10 == 0) {
                            _activeCalories.value += 1
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            _eventFlow.emit("Started live $workoutType tracking!")
        }
    }

    fun stopAndSaveActiveWorkout() {
        trackingJob?.cancel()
        _isTrackingActive.value = false

        val duration = _activeDurationSec.value.toLong()
        val steps = _activeSteps.value
        val distance = _activeDistanceKm.value
        val cals = _activeCalories.value
        val type = _activeWorkoutType.value

        if (duration < 5) {
            viewModelScope.launch {
                _eventFlow.emit("Workout too short to save!")
            }
            return
        }

        viewModelScope.launch {
            val session = WorkoutSession(
                type = type,
                startTime = System.currentTimeMillis(),
                duration = duration,
                distance = distance,
                calories = cals,
                steps = steps
            )
            repository.saveWorkout(session)
            _eventFlow.emit("Workout saved! Today's metrics successfully updated.")
        }
    }

    fun discardActiveWorkout() {
        trackingJob?.cancel()
        _isTrackingActive.value = false
        _activeDurationSec.value = 0
        _activeSteps.value = 0
        _activeDistanceKm.value = 0.0
        _activeCalories.value = 0
        viewModelScope.launch {
            _eventFlow.emit("Workout discarded.")
        }
    }

    // --- ACCESSORY INTERACTIVE LOGS ---
    fun addHydration(ml: Int) {
        viewModelScope.launch {
            repository.addWaterMl(todayDate, ml)
            _eventFlow.emit("Water logged: +${ml}ml")
        }
    }

    fun addManualSteps(steps: Int) {
        viewModelScope.launch {
            repository.addSteps(todayDate, steps)
            _eventFlow.emit("Logged +$steps steps!")
        }
    }

    fun deleteWorkout(id: Int) {
        viewModelScope.launch {
            repository.deleteWorkout(id)
            _eventFlow.emit("Workout record deleted.")
        }
    }

    // --- SOCIAL ACTIONS ---
    fun toggleChallengeEnrollment(challenge: SocialChallenge) {
        viewModelScope.launch {
            val nextEnrolled = !challenge.enrolled
            repository.enrollInChallenge(challenge.id, nextEnrolled)
            if (nextEnrolled) {
                _eventFlow.emit("Joined \"${challenge.title}\"! Leaderboard active.")
            } else {
                _eventFlow.emit("Left \"${challenge.title}\".")
            }
        }
    }

    fun saluteLeaderboardCompetitor(competitorName: String) {
        viewModelScope.launch {
            val cheers = listOf(
                "You sent a 👋 high-five to $competitorName!",
                "You cheered on ⚡ $competitorName!",
                "You gave a 👍 thumbs-up to $competitorName!",
                "You pushed $competitorName with details of fire 🔥!"
            )
            val randomCheer = cheers[random.nextInt(cheers.size)]
            _eventFlow.emit(randomCheer)
        }
    }
}
