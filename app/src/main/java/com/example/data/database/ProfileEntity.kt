package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "aim_profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileName: String,
    val gameName: String, // e.g., "CS2", "Valorant", "Apex Legends"
    val sensitivity: Double,
    val dpi: Int,
    val mouseAccelerationEnabled: Boolean = false,
    val accelerationCurve: String = "Linear", // Linear, Sigmoidal, Custom
    val rawYAxisScale: Double = 1.0, // Mouse Y-Axis multiplier
    
    // 3D Touch / Touch sensitivity calibration parameters
    val touchSensitivityCalibrated: Boolean = false,
    val touchSensitivityValue: Float = 1.0f,
    val pressureThreshold: Float = 0.5f,
    
    // Interactive Crosshair Customizer parameters
    val crosshairType: String = "Classic Static", // Classic Static, Dot, Circle, T-Style
    val crosshairSize: Float = 8.0f,
    val crosshairThickness: Float = 2.0f,
    val crosshairGap: Float = 3.0f,
    val crosshairOutline: Boolean = true,
    val crosshairOutlineThickness: Float = 1.0f,
    val crosshairDot: Boolean = false,
    val crosshairColorHex: String = "#00FF66", // Gamer Cyberpunk Green default
    val crosshairOpacity: Float = 1.0f,
    
    val timestamp: Long = System.currentTimeMillis()
)
