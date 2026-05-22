package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.client.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.database.ProfileEntity
import com.example.data.model.GameInfo
import com.example.data.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AimViewModel(
    application: Application,
    private val repository: ProfileRepository
) : AndroidViewModel(application) {

    // --- CONVERTER & DPI STATE ---
    var inputGame = MutableStateFlow(GameInfo.ALL_GAMES[0])
    var inputSens = MutableStateFlow(1.5)
    var inputDpi = MutableStateFlow(800)
    var targetGame = MutableStateFlow(GameInfo.ALL_GAMES[1]) // Valorant by default
    var targetDpi = MutableStateFlow(800)

    // --- ACCELERATION & AXIS TOGGLES ---
    val mouseAccelerationEnabled = MutableStateFlow(false)
    val accelerationCurve = MutableStateFlow("Linear") // Linear or Sigmoidal
    val rawYAxisScale = MutableStateFlow(1.0) // Y Scale relative to X Axis (e.g., 1.0 for unified, 1.2 for vertical priority)

    // --- TOUCH CALIBRATION STATE ---
    val calibActive = MutableStateFlow(false)
    val calibMaxPressure = MutableStateFlow(0.0f)
    val calibAvgDelay = MutableStateFlow(0.0f)
    val calibClickCount = MutableStateFlow(0)
    val recommendedTouchSens = MutableStateFlow(1.0f)
    val touchSensitivityCalibrated = MutableStateFlow(false)

    // --- CROSSHAIR SPECIFICATIONS ---
    val crosshairType = MutableStateFlow("Classic Static")
    val crosshairSize = MutableStateFlow(10f)
    val crosshairThickness = MutableStateFlow(3f)
    val crosshairGap = MutableStateFlow(2f)
    val crosshairOutline = MutableStateFlow(true)
    val crosshairOutlineThickness = MutableStateFlow(1f)
    val crosshairDot = MutableStateFlow(false)
    val crosshairColorHex = MutableStateFlow("#00FF66")
    val crosshairOpacity = MutableStateFlow(1.0f)

    // --- CLOUD SYNC STATE ---
    private val _cloudSyncState = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Idle)
    val cloudSyncState: StateFlow<CloudSyncStatus> = _cloudSyncState.asStateFlow()

    enum class CloudSyncStatus {
        Idle, Syncing, Success, Error
    }

    val syncLogs = MutableStateFlow<List<String>>(emptyList())

    // --- AI COACH COACHING ---
    private val _coachResponse = MutableStateFlow<String?>(null)
    val coachResponse: StateFlow<String?> = _coachResponse.asStateFlow()

    private val _isCoachLoading = MutableStateFlow(false)
    val isCoachLoading: StateFlow<Boolean> = _isCoachLoading.asStateFlow()

    val coachError = MutableStateFlow<String?>(null)

    // --- ROOM SAVED PROFILES ---
    val savedProfiles: StateFlow<List<ProfileEntity>> = repository.allProfiles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- CALCULATIONS ---
    fun get360DistanceCm(sens: Double, dpi: Int, yaw: Double): Double {
        if (sens <= 0.0 || dpi <= 0) return 0.0
        // Counts per 360 degrees = 360 / (sens * yaw)
        // Distance in inches = counts / dpi
        // Distance in cm = inches * 2.54
        val counts = 360.0 / (sens * yaw)
        return (counts / dpi) * 2.54
    }

    fun getConvertedSensitivity(): Double {
        val iGame = inputGame.value
        val tGame = targetGame.value
        val iSens = inputSens.value
        val iDpi = inputDpi.value
        val tDpi = targetDpi.value

        if (iSens <= 0.0 || iDpi <= 0 || tDpi <= 0) return 0.0

        // Convert to CS2 (Source Engine) equivalent sens:
        // SourceSens = InputSens / scaleToSource
        val sourceEqSens = iSens / iGame.scaleToSource

        // Convert Source equivalence sens to target:
        // TargetSens = SourceSens * scaleToSource
        val baseConverted = sourceEqSens * tGame.scaleToSource

        // Adjust for DPI differences:
        // Sens_new = Sens_old * (DPI_old / DPI_new)
        return baseConverted * (iDpi.toDouble() / tDpi.toDouble())
    }

    // --- ACTIONS ---
    fun applyPreset(entity: ProfileEntity) {
        viewModelScope.launch {
            inputGame.value = GameInfo.findByIdentifier(entity.gameName)
            inputSens.value = entity.sensitivity
            inputDpi.value = entity.dpi
            mouseAccelerationEnabled.value = entity.mouseAccelerationEnabled
            accelerationCurve.value = entity.accelerationCurve
            rawYAxisScale.value = entity.rawYAxisScale
            
            touchSensitivityCalibrated.value = entity.touchSensitivityCalibrated
            calibMaxPressure.value = entity.pressureThreshold
            recommendedTouchSens.value = entity.touchSensitivityValue

            crosshairType.value = entity.crosshairType
            crosshairSize.value = entity.crosshairSize
            crosshairThickness.value = entity.crosshairThickness
            crosshairGap.value = entity.crosshairGap
            crosshairOutline.value = entity.crosshairOutline
            crosshairOutlineThickness.value = entity.crosshairOutlineThickness
            crosshairDot.value = entity.crosshairDot
            crosshairColorHex.value = entity.crosshairColorHex
            crosshairOpacity.value = entity.crosshairOpacity
        }
    }

    fun saveProfile(profileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val entity = ProfileEntity(
                profileName = profileName,
                gameName = inputGame.value.identifier,
                sensitivity = inputSens.value,
                dpi = inputDpi.value,
                mouseAccelerationEnabled = mouseAccelerationEnabled.value,
                accelerationCurve = accelerationCurve.value,
                rawYAxisScale = rawYAxisScale.value,
                touchSensitivityCalibrated = touchSensitivityCalibrated.value,
                touchSensitivityValue = recommendedTouchSens.value,
                pressureThreshold = calibMaxPressure.value,
                crosshairType = crosshairType.value,
                crosshairSize = crosshairSize.value,
                crosshairThickness = crosshairThickness.value,
                crosshairGap = crosshairGap.value,
                crosshairOutline = crosshairOutline.value,
                crosshairOutlineThickness = crosshairOutlineThickness.value,
                crosshairDot = crosshairDot.value,
                crosshairColorHex = crosshairColorHex.value,
                crosshairOpacity = crosshairOpacity.value
            )
            repository.insertProfile(entity)
        }
    }

    fun deleteProfile(entity: ProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProfile(entity)
        }
    }

    // --- ACCELERATION GRAPH VALUES ---
    fun getAccelerationPoints(): List<Pair<Float, Float>> {
        val points = mutableListOf<Pair<Float, Float>>()
        val numPoints = 15
        val baseSens = inputSens.value.toFloat()
        val isAccel = mouseAccelerationEnabled.value
        
        for (i in 0..numPoints) {
            val inputSpeed = (i.toFloat() / numPoints) * 5.0f // up to cursor speed factor 5.0
            val multiplier = if (isAccel) {
                if (accelerationCurve.value == "Linear") {
                    1.0f + (inputSpeed * 0.35f)
                } else {
                    // Sigmoidal (S-shape curve)
                    1.0f + (1.0f / (1.0f + Math.exp(-3.0 * (inputSpeed - 2.5))).toFloat()) * 1.5f
                }
            } else {
                1.0f
            }
            val outputSens = baseSens * multiplier
            points.add(Pair(inputSpeed, outputSens))
        }
        return points
    }

    // --- PRESS CALIBRATION ADAPTERS ---
    fun registerClickPressure(pressureValue: Float, touchDownMs: Long, touchUpMs: Long) {
        if (!calibActive.value) return
        val latency = if (touchUpMs > touchDownMs) (touchUpMs - touchDownMs).toFloat() else 45.0f
        
        val maxP = maxOf(calibMaxPressure.value, pressureValue)
        val cnt = calibClickCount.value + 1
        val newAvgDelay = ((calibAvgDelay.value * calibClickCount.value) + latency) / cnt

        calibMaxPressure.value = maxP
        calibClickCount.value = cnt
        calibAvgDelay.value = newAvgDelay

        // Gaming formula to calculate recommended multiplier:
        // Users releasing fast are high frequency: need high precision
        // Users with high press pressure need high tactile threshold
        val sensRec = maxOf(0.5f, minOf(2.5f, 1.0f + (newAvgDelay - 80.0f) / 150.0f))
        recommendedTouchSens.value = sensRec
    }

    fun stopCalibration() {
        calibActive.value = false
        touchSensitivityCalibrated.value = true
    }

    fun startCalibration() {
        calibActive.value = true
        calibMaxPressure.value = 0.05f
        calibAvgDelay.value = 0f
        calibClickCount.value = 0
        touchSensitivityCalibrated.value = false
    }

    // --- COACH ADVOCACY ---
    fun triggerCoachQuery(customQuestion: String = "What is my ideal sensitivity ratio layout?") {
        viewModelScope.launch {
            _isCoachLoading.value = true
            coachError.value = null
            _coachResponse.value = null
            
            val touchCalibLog = if (touchSensitivityCalibrated.value) {
                "3DTouch Calibrated. Max force pressure: ${"%.2f".format(calibMaxPressure.value)}, average input finger speed latency: ${"%.1f".format(calibAvgDelay.value)}ms, recommended scaling index is ${"%.2f".format(recommendedTouchSens.value)}."
            } else {
                "3DTouch calibration is uncompleted. Standard response bounds apply."
            }

            val result = GeminiClient.askCoach(
                calibrationLogText = touchCalibLog,
                currentGame = inputGame.value.name,
                currentSens = inputSens.value,
                currentDpi = inputDpi.value,
                userQuery = customQuestion
            )

            result.onSuccess { text ->
                _coachResponse.value = text
                _isCoachLoading.value = false
            }.onFailure { err ->
                coachError.value = err.message ?: "Failed loading AI recommendations. Confirm your Gemini API Key in AI Studio."
                _isCoachLoading.value = false
            }
        }
    }

    // --- REALISTIC CLOUD SYNC SIMULATION ---
    fun triggerCloudSync() {
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncStatus.Syncing
            syncLogs.value = emptyList()
            
            val steps = listOf(
                "Establishing backup connection securely with ApexAim Cloud Server...",
                "Authenticating ddinenasre0@gmail.com...",
                "Packing locally persisted gameplay calibration, mouse acceleration constants, and custom crosshair geometries...",
                "Comparing local timestamps against remote data cloud records...",
                "Pushing profile '${inputGame.value.name} Preset' securely to server state index...",
                "Cloud sync completed successfully! Backups are updated as of today."
            )

            for (step in steps) {
                delay(800)
                syncLogs.value = syncLogs.value + step
            }
            _cloudSyncState.value = CloudSyncStatus.Success
        }
    }

    fun dismissCloudSync() {
        _cloudSyncState.value = CloudSyncStatus.Idle
        syncLogs.value = emptyList()
    }
}

class AimViewModelFactory(
    private val application: Application,
    private val repository: ProfileRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AimViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AimViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
