package com.example.ui.screens

import android.os.Build
import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ProfileEntity
import com.example.data.model.GameInfo
import com.example.ui.theme.*
import com.example.ui.viewmodel.AimViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    viewModel: AimViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // Observe local states
    val inputGame by viewModel.inputGame.collectAsState()
    val inputSens by viewModel.inputSens.collectAsState()
    val inputDpi by viewModel.inputDpi.collectAsState()
    val targetGame by viewModel.targetGame.collectAsState()
    val targetDpi by viewModel.targetDpi.collectAsState()

    val accelEnabled by viewModel.mouseAccelerationEnabled.collectAsState()
    val accelCurve by viewModel.accelerationCurve.collectAsState()
    val axisScale by viewModel.rawYAxisScale.collectAsState()

    val calibActive by viewModel.calibActive.collectAsState()
    val calibMaxP by viewModel.calibMaxPressure.collectAsState()
    val calibAvgS by viewModel.calibAvgDelay.collectAsState()
    val calibClickCount by viewModel.calibClickCount.collectAsState()
    val recommendedTouchS by viewModel.recommendedTouchSens.collectAsState()
    val touchCalibrated by viewModel.touchSensitivityCalibrated.collectAsState()

    val crosshairT by viewModel.crosshairType.collectAsState()
    val crosshairS by viewModel.crosshairSize.collectAsState()
    val crosshairThick by viewModel.crosshairThickness.collectAsState()
    val crosshairG by viewModel.crosshairGap.collectAsState()
    val crosshairOut by viewModel.crosshairOutline.collectAsState()
    val crosshairOutThick by viewModel.crosshairOutlineThickness.collectAsState()
    val crosshairDotState by viewModel.crosshairDot.collectAsState()
    val crosshairColHex by viewModel.crosshairColorHex.collectAsState()
    val crosshairOpac by viewModel.crosshairOpacity.collectAsState()

    val cloudState by viewModel.cloudSyncState.collectAsState()
    val syncTextLogs by viewModel.syncLogs.collectAsState()

    val aiCoachResp by viewModel.coachResponse.collectAsState()
    val isCoachLoading by viewModel.isCoachLoading.collectAsState()
    val coachErr by viewModel.coachError.collectAsState()

    val savedProfilesList by viewModel.savedProfiles.collectAsState()

    // Screen State tab tracker
    var activeTab by rememberSaveable { mutableStateOf("SENSITIVITY") }

    // Dropdowns controller
    var showInGameDropdown by remember { mutableStateOf(false) }
    var showTargetGameDropdown by remember { mutableStateOf(false) }

    // Dialog state
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveProfileNameInput by remember { mutableStateOf("") }

    // Background type for target preview
    var activeBgStyle by remember { mutableStateOf("GRID") } // GRID, TARGET, DESERT, WHITE

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MidnightSlate,
        bottomBar = {
            // M3 Navigation Bar with tactile styling and clean safe areas
            NavigationBar(
                containerColor = CarbonGrey,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .border(1.dp, SteelGlass, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .testTag("nav_bar")
            ) {
                listOf(
                    Triple("SENSITIVITY", "Sens Science", Icons.Default.Speed),
                    Triple("CALIBRATION", "Calibration", Icons.Default.Fingerprint),
                    Triple("CROSSHAIR", "Crosshair", Icons.Default.CenterFocusStrong),
                    Triple("PROFILES", "Profiles", Icons.Default.Bookmarks),
                    Triple("AI_COACH", "AI Advisor", Icons.Default.Face)
                ).forEach { (id, label, icon) ->
                    val isSelected = activeTab == id
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { activeTab = id },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) CyberGreen else DimText,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) ArcticWhite else DimText
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberGreen,
                            unselectedIconColor = DimText,
                            indicatorColor = SteelGlass
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MidnightSlate, CarbonGrey)
                    )
                )
        ) {
            // HIGH TECH TOP HEADER WITH GAMER BANNER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarbonGrey)
                    .border(width = 1.dp, color = SteelGlass)
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "APEX AIM",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = CyberGreen,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "COMPETITIVE PHYSICS COMPANION",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MutedSlate,
                            letterSpacing = 1.sp
                        )
                    }

                    // Simulated Cloud Connection status indicators
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = SteelGlass
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .testTag("cloud_indicator")
                            .clickable {
                                viewModel.triggerCloudSync()
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(CyberGreen, RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CLOUD READY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                // User Info Banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pilot: ddinenasre0@gmail.com",
                        fontSize = 11.sp,
                        color = DimText,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "UTC: 2026-05-22 18:49",
                        fontSize = 11.sp,
                        color = DimText,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // BODY ROOT
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (activeTab) {
                    "SENSITIVITY" -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // HEADING
                            item {
                                Column {
                                    Text(
                                        text = "Aim Science Laboratory",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ArcticWhite
                                    )
                                    Text(
                                        text = "Calibrate dpi, input rates, yaw, and calculate precise sensitivity conversions across all major FPS engines.",
                                        fontSize = 12.sp,
                                        color = DimText
                                    )
                                }
                            }

                            // CORE SENS TRANSLATION CONTROL BOARD
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    border = BorderStroke(1.dp, SteelGlass),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "INTELLIGENT FPS TRANSLATOR",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberGreen,
                                            letterSpacing = 1.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // FROM GAME DROPDOWN selector
                                        Text("Source Competitive Title", fontSize = 11.sp, color = DimText)
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .border(1.dp, SteelGlass, RoundedCornerShape(8.dp))
                                                    .background(MidnightSlate)
                                                    .clickable { showInGameDropdown = true }
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(inputGame.name, color = ArcticWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Icon(Icons.Default.KeyboardArrowDown, "Expand", tint = CyberGreen)
                                            }
                                            DropdownMenu(
                                                expanded = showInGameDropdown,
                                                onDismissRequest = { showInGameDropdown = false },
                                                modifier = Modifier.background(SteelGlass)
                                            ) {
                                                GameInfo.ALL_GAMES.forEach { game ->
                                                    DropdownMenuItem(
                                                        text = { Text(game.name, color = ArcticWhite) },
                                                        onClick = {
                                                            viewModel.inputGame.value = game
                                                            showInGameDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // SENSITIVITY INPUT
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Sensitivity Slider", fontSize = 11.sp, color = DimText)
                                            Text(
                                                text = "%.3f".format(inputSens),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberGreen,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Slider(
                                            value = inputSens.toFloat(),
                                            onValueChange = { viewModel.inputSens.value = it.toDouble() },
                                            valueRange = 0.1f..15.0f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CyberGreen,
                                                activeTrackColor = CyberGreen,
                                                inactiveTrackColor = SteelGlass
                                            ),
                                            modifier = Modifier.testTag("sens_slider")
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // DPI SELECTOR
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Source Hardware DPI", fontSize = 11.sp, color = DimText)
                                            Text(
                                                text = "${inputDpi} DPI",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberCyan,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Slider(
                                            value = inputDpi.toFloat(),
                                            onValueChange = { viewModel.inputDpi.value = it.toInt() },
                                            valueRange = 400f..3200f,
                                            steps = 6, // 400, 800, 1200, 1600, 2000, 2400, 2800, 3200
                                            colors = SliderDefaults.colors(
                                                thumbColor = CyberCyan,
                                                activeTrackColor = CyberCyan,
                                                inactiveTrackColor = SteelGlass
                                            ),
                                            modifier = Modifier.testTag("dpi_slider")
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = SteelGlass, thickness = 1.dp)
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // TARGET GAME SELECTOR
                                        Text("Convert Sensitivity To", fontSize = 11.sp, color = DimText)
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .border(1.dp, SteelGlass, RoundedCornerShape(8.dp))
                                                    .background(MidnightSlate)
                                                    .clickable { showTargetGameDropdown = true }
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(targetGame.name, color = ArcticWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Icon(Icons.Default.KeyboardArrowDown, "Expand", tint = CyberCyan)
                                            }
                                            DropdownMenu(
                                                expanded = showTargetGameDropdown,
                                                onDismissRequest = { showTargetGameDropdown = false },
                                                modifier = Modifier.background(SteelGlass)
                                            ) {
                                                GameInfo.ALL_GAMES.forEach { game ->
                                                    DropdownMenuItem(
                                                        text = { Text(game.name, color = ArcticWhite) },
                                                        onClick = {
                                                            viewModel.targetGame.value = game
                                                            showTargetGameDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // TARGET DPI
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Target Hardware DPI", fontSize = 11.sp, color = DimText)
                                            Text(
                                                text = "${targetDpi} DPI",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberCyan,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Slider(
                                            value = targetDpi.toFloat(),
                                            onValueChange = { viewModel.targetDpi.value = it.toInt() },
                                            valueRange = 400f..3200f,
                                            steps = 6,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CyberCyan,
                                                activeTrackColor = CyberCyan,
                                                inactiveTrackColor = SteelGlass
                                            )
                                        )
                                    }
                                }
                            }

                            // TRANSLATION OUTPUT RESULT BLOCK
                            item {
                                val translatedSens = viewModel.getConvertedSensitivity()
                                val source360 = viewModel.get360DistanceCm(inputSens, inputDpi, inputGame.yawRate)
                                val target360 = viewModel.get360DistanceCm(translatedSens, targetDpi, targetGame.yawRate)

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "TRANSLATED MATH TARGET",
                                            fontSize = 11.sp,
                                            color = DimText,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "%.4f".format(translatedSens),
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Black,
                                                color = CyberGreen,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(
                                                text = "Sens in ${targetGame.name}",
                                                fontSize = 12.sp,
                                                color = ArcticWhite,
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Divider(color = SteelGlass)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Rotation info cm per 360
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("Source 360° rotation", fontSize = 10.sp, color = DimText)
                                                Text(
                                                    text = "${"%.2f".format(source360)} cm (${"%.2f".format(source360 / 2.54)} in)",
                                                    fontSize = 12.sp,
                                                    color = ArcticWhite,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Converted 360° rotation", fontSize = 10.sp, color = DimText)
                                                Text(
                                                    text = "${"%.2f".format(target360)} cm (${"%.2f".format(target360 / 2.54)} in)",
                                                    fontSize = 12.sp,
                                                    color = CyberCyan,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        val sensType = when {
                                            target360 < 15.0 -> " Wrist Flicker (High Speed)"
                                            target360 < 25.0 -> " Fast Wrist (Medium-High)"
                                            target360 < 38.0 -> " Hybrid Swiper (Optimized Precision)"
                                            else -> " Full Arm Shooter (Ultra-Accuracy)"
                                        }
                                        Text(
                                            text = "Biomechanics Categorization: $sensType",
                                            fontSize = 11.sp,
                                            color = CyberAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                saveProfileNameInput = "Config - ${inputGame.name}"
                                                showSaveDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Check, "Save Profile", tint = MidnightSlate, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Save Target Config Loadout", color = MidnightSlate, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            // MOUSE ACCELERATION & TOGGLES AND AXES
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    border = BorderStroke(1.dp, SteelGlass),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "AXIS ACCELERATION LOGIC",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CyberGreen,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                                Text(
                                                    text = "Simulates mouse driver software curve",
                                                    fontSize = 10.sp,
                                                    color = DimText
                                                )
                                            }
                                            Switch(
                                                checked = accelEnabled,
                                                onCheckedChange = { viewModel.mouseAccelerationEnabled.value = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = CyberGreen,
                                                    checkedTrackColor = CyberGreen.copy(alpha = 0.5f),
                                                    uncheckedThumbColor = SteelGlass,
                                                    uncheckedTrackColor = MidnightSlate
                                                ),
                                                modifier = Modifier.testTag("accel_switch")
                                            )
                                        }

                                        AnimatedVisibility(visible = accelEnabled) {
                                            Column {
                                                Spacer(modifier = Modifier.height(12.dp))
                                                
                                                // Toggle Acceleration Curve Style
                                                Text("Acceleration Mathematical Curve", fontSize = 11.sp, color = DimText)
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    listOf("Linear", "Sigmoidal").forEach { curve ->
                                                        val isSelected = accelCurve == curve
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(36.dp)
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = if (isSelected) CyberGreen else SteelGlass,
                                                                    shape = RoundedCornerShape(6.dp)
                                                                )
                                                                .background(if (isSelected) SteelGlass else MidnightSlate)
                                                                .clickable { viewModel.accelerationCurve.value = curve }
                                                                .wrapContentSize(Alignment.Center)
                                                        ) {
                                                            Text(
                                                                curve,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isSelected) CyberGreen else ArcticWhite
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                // Vertical Multiplier (Y Scale relative to X Scale)
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Vertical Y-Axis Ratio", fontSize = 11.sp, color = DimText)
                                                    Text(
                                                        "%.2f".format(axisScale),
                                                        fontSize = 12.sp,
                                                        color = CyberCyan,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                }
                                                Slider(
                                                    value = axisScale.toFloat(),
                                                    onValueChange = { viewModel.rawYAxisScale.value = it.toDouble() },
                                                    valueRange = 0.5f..2.5f,
                                                    colors = SliderDefaults.colors(
                                                        thumbColor = CyberCyan,
                                                        activeTrackColor = CyberCyan
                                                    )
                                                )

                                                Spacer(modifier = Modifier.height(16.dp))
                                                // REAL-TIME GRAPHING PREVIEW DRAWN ON CANVAS
                                                Text("Sensitivity Curve Visualizer (Speed vs. Multiplier)", fontSize = 11.sp, color = DimText)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                
                                                Canvas(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp)
                                                        .border(1.dp, SteelGlass, RoundedCornerShape(4.dp))
                                                        .background(MidnightSlate)
                                                ) {
                                                    val path = Path()
                                                    val accPoints = viewModel.getAccelerationPoints()
                                                    
                                                    // Gridlines
                                                    for (xGrid in 1..4) {
                                                        val px = (size.width / 5) * xGrid
                                                        drawLine(
                                                            color = SteelGlass.copy(alpha = 0.4f),
                                                            start = Offset(px, 0f),
                                                            end = Offset(px, size.height),
                                                            strokeWidth = 1f
                                                        )
                                                    }
                                                    for (yGrid in 1..3) {
                                                        val py = (size.height / 4) * yGrid
                                                        drawLine(
                                                            color = SteelGlass.copy(alpha = 0.4f),
                                                            start = Offset(0f, py),
                                                            end = Offset(size.width, py),
                                                            strokeWidth = 1f
                                                        )
                                                    }

                                                    // Draw curve
                                                    if (accPoints.isNotEmpty()) {
                                                        val maxVal = accPoints.maxOf { it.second }
                                                        val minVal = accPoints.minOf { it.second }
                                                        val range = maxVal - minVal + 0.1f

                                                        accPoints.forEachIndexed { idx, pair ->
                                                            val xPos = (size.width / (accPoints.size - 1)) * idx
                                                            val normY = (pair.second - minVal) / range
                                                            // Invert coordinates for Canvas drawing
                                                            val yPos = size.height - (normY * (size.height - 20f) + 10f)

                                                            if (idx == 0) {
                                                                path.moveTo(xPos, yPos)
                                                            } else {
                                                                path.lineTo(xPos, yPos)
                                                            }
                                                        }

                                                        drawPath(
                                                            path = path,
                                                            color = CyberGreen,
                                                            style = Stroke(width = 4f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "CALIBRATION" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "3D Touch & Pressure Calibration",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcticWhite
                            )
                            Text(
                                text = "Calibrate screen touch pressure, gesture frame rate, and micro-twitch accuracy statistics to calculate customized touch multipliers.",
                                fontSize = 12.sp,
                                color = DimText
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // STATISTICS ROW DISPLAY
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("MAX 3D FORCE", fontSize = 10.sp, color = DimText)
                                        Text(
                                            text = if (calibMaxP > 0) "%.3f".format(calibMaxP) else "0.00",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberGreen,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("TAP DELAY (MS)", fontSize = 10.sp, color = DimText)
                                        Text(
                                            text = if (calibAvgS > 0) "%.1f".format(calibAvgS) else "0.0",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberCyan,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("SAMPLED CLICKS", fontSize = 10.sp, color = DimText)
                                        Text(
                                            text = "$calibClickCount",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberAmber,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // THE CALIBRATOR PRESS-ZONE TARGET
                            var lastDownTime by remember { mutableStateOf(0L) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .border(2.dp, if (calibActive) CyberGreen else SteelGlass, RoundedCornerShape(12.dp))
                                    .background(CarbonGrey)
                                    .testTag("calibration_pad")
                                    .pointerInteropFilter { motionEvent ->
                                        val pressure = motionEvent.pressure
                                        when (motionEvent.action) {
                                            MotionEvent.ACTION_DOWN -> {
                                                lastDownTime = System.currentTimeMillis()
                                            }
                                            MotionEvent.ACTION_UP -> {
                                                val now = System.currentTimeMillis()
                                                if (calibActive) {
                                                    viewModel.registerClickPressure(pressure, lastDownTime, now)
                                                }
                                            }
                                        }
                                        true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                                    if (calibActive) {
                                        Icon(
                                            Icons.Default.Fingerprint,
                                            contentDescription = "Tap Target",
                                            tint = CyberGreen,
                                            modifier = Modifier.size(72.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "CALIBRATOR ACTIVE",
                                            color = CyberGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Flipping click taps with dynamic finger pressure inside this box is registering force-values and timing calculations.",
                                            color = ArcticWhite,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    } else {
                                        Icon(
                                            Icons.Default.Fingerprint,
                                            contentDescription = "Inactive Target",
                                            tint = DimText,
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "SYSTEM INACTIVE",
                                            color = DimText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Click below to start 3D Touch and friction tests to record customized physics indexes.",
                                            color = DimText,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // CONTROL ACTIONS FOR PRESSURE CALIB
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (calibActive) {
                                    Button(
                                        onClick = { viewModel.stopCalibration() },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Commit Calibration", color = MidnightSlate, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.startCalibration() },
                                        colors = ButtonDefaults.buttonColors(containerColor = SteelGlass),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Start Precision Sweep", color = ArcticWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // RECOMMENDATIONS ZONE IF CALIBRATED
                            if (touchCalibrated) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SteelGlass),
                                    border = BorderStroke(1.dp, CyberCyan)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("CALIBRATION COMMITTED", fontSize = 10.sp, color = CyberCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        Text(
                                            "Calculated custom Touch Multiplier: ${"%.2f".format(recommendedTouchS)}x",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ArcticWhite
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "This calibrated multiplier can absorb muscle micro-tremors dynamically during fast finger flicks. We've matched this to your profile database.",
                                            fontSize = 11.sp,
                                            color = DimText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "CROSSHAIR" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Crosshair Laboratory",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcticWhite
                            )
                            Text(
                                text = "Design interactive custom crosshairs, inspect opacity overlay values, and export console bindings.",
                                fontSize = 12.sp,
                                color = DimText
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // TARGET PREVIEW CANVAS WITH BACKGROUND SWITCH
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .border(1.dp, SteelGlass, RoundedCornerShape(8.dp))
                                    .background(MidnightSlate),
                                contentAlignment = Alignment.Center
                            ) {
                                // Background texture
                                when (activeBgStyle) {
                                    "GRID" -> {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            for (i in 1..20) {
                                                val x = (size.width / 20) * i
                                                drawLine(Color(0xFF1E2631).copy(alpha = 0.3f), Offset(x, 0f), Offset(x, size.height))
                                                val y = (size.height / 10) * i
                                                drawLine(Color(0xFF1E2631).copy(alpha = 0.3f), Offset(0f, y), Offset(size.width, y))
                                            }
                                        }
                                    }
                                    "TARGET" -> {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawCircle(Color.Red, radius = 50f, center = center, style = Stroke(width = 4f))
                                            drawCircle(Color.White, radius = 100f, center = center, style = Stroke(width = 3f))
                                            drawCircle(Color.Red, radius = 160f, center = center, style = Stroke(width = 2f))
                                        }
                                    }
                                    "CYAN" -> {
                                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF00E5FF).copy(alpha = 0.6f)))
                                    }
                                }

                                // Interactive crosshair painting on canvas!
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val colorVal = try {
                                        Color(android.graphics.Color.parseColor(crosshairColHex))
                                    } catch (e: Exception) {
                                        CyberGreen
                                    }.copy(alpha = crosshairOpac)

                                    val gapPx = crosshairG * density
                                    val sizePx = crosshairS * density
                                    val thicknessPx = crosshairThick * density
                                    val outlineThickPx = crosshairOutThick * density

                                    // Local helpers to draw crosshair segments (Left, Right, Top, Bottom)
                                    // With option for outline
                                    fun drawCrossSegment(startX: Float, startY: Float, endX: Float, endY: Float) {
                                        if (crosshairOut) {
                                            // Draw custom black border
                                            drawLine(
                                                color = Color.Black,
                                                start = Offset(startX, startY),
                                                end = Offset(endX, endY),
                                                strokeWidth = thicknessPx + (outlineThickPx * 2)
                                            )
                                        }
                                        // Draw primary segment line
                                        drawLine(
                                            color = colorVal,
                                            start = Offset(startX, startY),
                                            end = Offset(endX, endY),
                                            strokeWidth = thicknessPx
                                        )
                                    }

                                    // DRAW CENTER DOT IF CONFIGURED
                                    if (crosshairDotState) {
                                        if (crosshairOut) {
                                            drawCircle(Color.Black, radius = (thicknessPx / 2f) + outlineThickPx, center = center)
                                        }
                                        drawCircle(colorVal, radius = thicknessPx / 2f, center = center)
                                    }

                                    when (crosshairT) {
                                        "Classic Static" -> {
                                            // Draw 4 hairs
                                            drawCrossSegment(center.x - gapPx - sizePx, center.y, center.x - gapPx, center.y) // Left
                                            drawCrossSegment(center.x + gapPx, center.y, center.x + gapPx + sizePx, center.y) // Right
                                            drawCrossSegment(center.x, center.y - gapPx - sizePx, center.x, center.y - gapPx) // Top
                                            drawCrossSegment(center.x, center.y + gapPx, center.x, center.y + gapPx + sizePx) // Bottom
                                        }
                                        "T-Style" -> {
                                            // Classic but minus top line
                                            drawCrossSegment(center.x - gapPx - sizePx, center.y, center.x - gapPx, center.y)
                                            drawCrossSegment(center.x + gapPx, center.y, center.x + gapPx + sizePx, center.y)
                                            drawCrossSegment(center.x, center.y + gapPx, center.x, center.y + gapPx + sizePx)
                                        }
                                        "Circle" -> {
                                            if (crosshairOut) {
                                                drawCircle(Color.Black, radius = gapPx + (thicknessPx / 2f) + outlineThickPx, center = center, style = Stroke(width = thicknessPx + (outlineThickPx * 2)))
                                            }
                                            drawCircle(colorVal, radius = gapPx, center = center, style = Stroke(width = thicknessPx))
                                        }
                                        "Dot" -> {
                                            // Draw just a large styled center block
                                            if (crosshairOut) {
                                                drawRect(Color.Black, topLeft = Offset(center.x - (sizePx/2) - outlineThickPx, center.y - (sizePx/2) - outlineThickPx), size = androidx.compose.ui.geometry.Size(sizePx + (outlineThickPx * 2), sizePx + (outlineThickPx * 2)))
                                            }
                                            drawRect(colorVal, topLeft = Offset(center.x - (sizePx/2), center.y - (sizePx/2)), size = androidx.compose.ui.geometry.Size(sizePx, sizePx))
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // BACKGROUND SWITCH BUTTONS
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Pair("GRID", "Chess Grid"),
                                    Pair("TARGET", "Bullseye"),
                                    Pair("CYAN", "High Contrast")
                                ).forEach { (style, label) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                            .border(1.dp, if (activeBgStyle == style) CyberGreen else SteelGlass, RoundedCornerShape(4.dp))
                                            .background(if (activeBgStyle == style) SteelGlass else MidnightSlate)
                                            .clickable { activeBgStyle = style }
                                            .wrapContentSize(Alignment.Center)
                                    ) {
                                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ArcticWhite)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // CONTROLS LIST
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Style select
                                item {
                                    Text("Crosshair Geometry Style", fontSize = 11.sp, color = DimText)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("Classic Static", "T-Style", "Circle", "Dot").forEach { crStyle ->
                                            val isSelected = crosshairT == crStyle
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(32.dp)
                                                    .border(1.dp, if (isSelected) CyberGreen else SteelGlass, RoundedCornerShape(4.dp))
                                                    .background(if (isSelected) SteelGlass else MidnightSlate)
                                                    .clickable { viewModel.crosshairType.value = crStyle }
                                                    .wrapContentSize(Alignment.Center)
                                            ) {
                                                Text(crStyle, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) CyberGreen else ArcticWhite)
                                            }
                                        }
                                    }
                                }

                                // Color picker quick grid
                                item {
                                    Text("Interactive Color Core", fontSize = 11.sp, color = DimText)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        listOf("#00FF66", "#00E5FF", "#FFFF00", "#FF0077", "#FFFFFF", "#FF3333").forEach { color ->
                                            val isSelected = crosshairColHex == color
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(Color(android.graphics.Color.parseColor(color)), RoundedCornerShape(50))
                                                    .border(2.dp, if (isSelected) ArcticWhite else Color.Transparent, RoundedCornerShape(50))
                                                    .clickable { viewModel.crosshairColorHex.value = color }
                                            )
                                        }
                                    }
                                }

                                // Sliders: size, gap, thickness, outline
                                item {
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Hair Length / Size", fontSize = 11.sp, color = DimText)
                                            Text("${crosshairS.toInt()}dp", fontSize = 11.sp, color = CyberGreen)
                                        }
                                        Slider(
                                            value = crosshairS,
                                            onValueChange = { viewModel.crosshairSize.value = it },
                                            valueRange = 2f..30f,
                                            colors = SliderDefaults.colors(thumbColor = CyberGreen, activeTrackColor = CyberGreen)
                                        )
                                    }
                                }

                                item {
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Center Gap Size", fontSize = 11.sp, color = DimText)
                                            Text("${crosshairG.toInt()}dp", fontSize = 11.sp, color = CyberGreen)
                                        }
                                        Slider(
                                            value = crosshairG,
                                            onValueChange = { viewModel.crosshairGap.value = it },
                                            valueRange = 0f..20f,
                                            colors = SliderDefaults.colors(thumbColor = CyberGreen, activeTrackColor = CyberGreen)
                                        )
                                    }
                                }

                                item {
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Line Thickness", fontSize = 11.sp, color = DimText)
                                            Text("${crosshairThick.toInt()}dp", fontSize = 11.sp, color = CyberGreen)
                                        }
                                        Slider(
                                            value = crosshairThick,
                                            onValueChange = { viewModel.crosshairThickness.value = it },
                                            valueRange = 1f..12f,
                                            colors = SliderDefaults.colors(thumbColor = CyberGreen, activeTrackColor = CyberGreen)
                                        )
                                    }
                                }

                                // Outline checkbox & Dot checkbox
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = crosshairOut,
                                                onCheckedChange = { viewModel.crosshairOutline.value = it },
                                                colors = CheckboxDefaults.colors(checkedColor = CyberGreen)
                                            )
                                            Text("Add Tactical Outer Outline", fontSize = 12.sp, color = ArcticWhite)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = crosshairDotState,
                                                onCheckedChange = { viewModel.crosshairDot.value = it },
                                                colors = CheckboxDefaults.colors(checkedColor = CyberGreen)
                                            )
                                            Text("Center Dot", fontSize = 12.sp, color = ArcticWhite)
                                        }
                                    }
                                }

                                // Export config console command
                                item {
                                    val consoleCommand = "cl_crosshairsize $crosshairS; cl_crosshairthickness $crosshairThick; cl_crosshairgap $crosshairG; cl_crosshair_drawoutline ${if (crosshairOut) 1 else 0}; cl_crosshairdot ${if (crosshairDotState) 1 else 0}"
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = SteelGlass),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("GENERATED SOURCE CODE BINDINGS", fontSize = 10.sp, color = CyberCyan, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                consoleCommand,
                                                color = ArcticWhite,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.testTag("cmd_string")
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Button(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(consoleCommand))
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Copy Source In-Game Bind Script", color = MidnightSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "PROFILES" -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = "Profiles & Local Storage Catalog",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ArcticWhite
                                )
                                Text(
                                    text = "Maintain multiple gaming gears configurations offline, backup locally or trigger cloud syncing logs.",
                                    fontSize = 12.sp,
                                    color = DimText
                                )
                            }

                            // Cloud Sync Dashboard controls row
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    border = BorderStroke(1.dp, SteelGlass),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            "SECURE BACKUP SYSTEM TERMINAL",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberGreen,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            "Sync settings encrypted to server state",
                                            color = DimText,
                                            fontSize = 10.sp
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Button(
                                            onClick = { viewModel.triggerCloudSync() },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CloudUpload, "Sync Cloud", tint = MidnightSlate)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Sync Local Files to Cloud", color = MidnightSlate, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            // Synchronize Terminal live logs stream
                            if (cloudState == AimViewModel.CloudSyncStatus.Syncing || cloudState == AimViewModel.CloudSyncStatus.Success) {
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MidnightSlate),
                                        border = BorderStroke(1.dp, SteelGlass)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("TRANSMISSION LOGS", color = CyberCyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            syncTextLogs.forEach { logLine ->
                                                Text(
                                                    text = "> $logLine",
                                                    color = ArcticWhite,
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    modifier = Modifier.padding(bottom = 2.dp)
                                                )
                                            }

                                            if (cloudState == AimViewModel.CloudSyncStatus.Success) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Button(
                                                    onClick = { viewModel.dismissCloudSync() },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SteelGlass),
                                                    shape = RoundedCornerShape(4.dp),
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    Text("Dismiss Console Logs", color = ArcticWhite, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // SAVED LOADOUT LIST
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Saved Gear Loadouts", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ArcticWhite)
                                    Text("${savedProfilesList.size} Saved", fontSize = 12.sp, color = DimText)
                                }
                            }

                            if (savedProfilesList.isEmpty()) {
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                        border = BorderStroke(1.dp, SteelGlass),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.FolderOpen, "Empty Database", tint = DimText, modifier = Modifier.size(48.dp))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("No preserved loadouts found", color = ArcticWhite, fontWeight = FontWeight.Bold)
                                            Text("Calibrate or translate sensitivity under the 'Sens Science' tab to preserve custom parameters.", color = DimText, fontSize = 11.sp, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            } else {
                                items(savedProfilesList) { profile ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                        border = BorderStroke(1.dp, SteelGlass),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(profile.profileName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                                                    Text("Engine Target: ${profile.gameName.uppercase()}", fontSize = 11.sp, color = DimText)
                                                }
                                                IconButton(
                                                    onClick = { viewModel.deleteProfile(profile) },
                                                    modifier = Modifier.testTag("delete_${profile.id}")
                                                ) {
                                                    Icon(Icons.Default.Delete, "Delete Profile", tint = CoralRed)
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Divider(color = SteelGlass)
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text("SENSITIVITY", fontSize = 9.sp, color = DimText)
                                                    Text("%.3f".format(profile.sensitivity), color = ArcticWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                }
                                                Column {
                                                    Text("HARDWARE DPI", fontSize = 9.sp, color = DimText)
                                                    Text("${profile.dpi} DPI", color = ArcticWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                }
                                                Column {
                                                    Text("ACCELERATION", fontSize = 9.sp, color = DimText)
                                                    Text(if (profile.mouseAccelerationEnabled) "YES (${profile.accelerationCurve})" else "NONE", color = ArcticWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = { viewModel.applyPreset(profile) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SteelGlass),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Load Config to Workboard", color = AcademicNeonGreenBackingText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "AI_COACH" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Gemini Pro Aim Coach",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcticWhite
                            )
                            Text(
                                text = "Ask the state-of-the-art server-side Gemini intelligence for advice on tracing, micro-adjusting, crosshair designs, and DPI physics configs.",
                                fontSize = 12.sp,
                                color = DimText
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // DISPLAY QUESTION CORNER
                            var customQuestionText by remember { mutableStateOf("") }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                border = BorderStroke(1.dp, SteelGlass)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("QUERY TACTICAL INTELLIGENCE", fontSize = 10.sp, color = CyberGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = customQuestionText,
                                        onValueChange = { customQuestionText = it },
                                        placeholder = { Text("Ask about DPI, Valorant sens configs, mouse accel curves...", color = DimText, fontSize = 12.sp) },
                                        modifier = Modifier.fillMaxWidth().testTag("ai_coach_input"),
                                        textStyle = TextStyle(color = ArcticWhite),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberGreen,
                                            unfocusedBorderColor = SteelGlass,
                                            cursorColor = CyberGreen
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(
                                        onClick = {
                                            if (customQuestionText.isNotBlank()) {
                                                viewModel.triggerCoachQuery(customQuestionText)
                                            } else {
                                                viewModel.triggerCoachQuery()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !isCoachLoading
                                    ) {
                                        if (isCoachLoading) {
                                            CircularProgressIndicator(color = MidnightSlate, modifier = Modifier.size(16.dp))
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.PlayArrow, "Submit", tint = MidnightSlate, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Invoke AI Aim Advisor", color = MidnightSlate, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // DYNAMIC RESPONSE CANVAS
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                border = BorderStroke(1.dp, if (coachErr != null) CoralRed else CyberGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("COACH RESPONSE STATE", fontSize = 10.sp, color = DimText, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .weight(1f)
                                    ) {
                                        if (isCoachLoading) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                CircularProgressIndicator(color = CyberGreen)
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text("Consulting competitive mechanical database...", color = ArcticWhite, fontSize = 12.sp)
                                            }
                                        } else if (coachErr != null) {
                                            Column {
                                                Text("COATING LOGS WARNING:", color = CoralRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(coachErr!!, color = ArcticWhite, fontSize = 12.sp)
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text(
                                                    "Ensure a valid GEMINI_API_KEY is supplied in AI Studio Secrets panel. Meanwhile, feel free to use offline calculations and calibrations!",
                                                    color = DimText,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        } else if (aiCoachResp != null) {
                                            Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                                                Text(
                                                    text = aiCoachResp!!,
                                                    color = ArcticWhite,
                                                    fontSize = 13.sp,
                                                    lineHeight = 20.sp,
                                                    modifier = Modifier.testTag("coach_output_text")
                                                )
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(Icons.Default.Info, "Help", tint = MutedSlate, modifier = Modifier.size(48.dp))
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("Coach is waiting your input", color = ArcticWhite, fontWeight = FontWeight.Bold)
                                                Text("Submit your customizedFPS questions, or click 'Invoke AI Aim Advisor' to compile recommendations based on current DPI and touch calibrations.", color = DimText, fontSize = 11.sp, textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS & SHUTTERS ---

    // SAVE PROFILE POP-UP DIALOG
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = CarbonGrey,
            title = { Text("Save Gameplay Config Profile", color = ArcticWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column {
                    Text("Provide a descriptive tag name:", color = DimText, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = saveProfileNameInput,
                        onValueChange = { saveProfileNameInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("save_name_input"),
                        textStyle = TextStyle(color = ArcticWhite),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = SteelGlass,
                            cursorColor = CyberGreen
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (saveProfileNameInput.isNotBlank()) {
                            viewModel.saveProfile(saveProfileNameInput)
                        } else {
                            viewModel.saveProfile("Tactical Custom Preset")
                        }
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen)
                ) {
                    Text("Commit Save", color = MidnightSlate, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Discard", color = CoralRed)
                }
            }
        )
    }
}

// Help Color constant for nested backing text styles
val AcademicNeonGreenBackingText = CyberCyan
