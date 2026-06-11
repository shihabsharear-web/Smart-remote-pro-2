package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.RemoteViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FullScreenRemoteScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val activeDevice by viewModel.activeDevice.collectAsState()
    val powerOn by viewModel.isPowerOn.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val currentVolume by viewModel.volume.collectAsState()
    val currentChannel by viewModel.currentChannel.collectAsState()

    // AC Remote States
    val acPower by viewModel.acPower.collectAsState()
    val acTemp by viewModel.acTemp.collectAsState()
    val acMode by viewModel.acMode.collectAsState()
    val acFanSpeed by viewModel.acFanSpeed.collectAsState()
    val acSwing by viewModel.acSwing.collectAsState()

    // Fan Remote States
    val fanPower by viewModel.fanPower.collectAsState()
    val fanSpeed by viewModel.fanSpeed.collectAsState()
    val fanOscillation by viewModel.fanOscillation.collectAsState()
    val fanBreezeMode by viewModel.fanBreezeMode.collectAsState()

    var selectedCategory by remember { mutableStateOf("TV") }

    LaunchedEffect(activeDevice) {
        val name = activeDevice?.name?.lowercase() ?: ""
        if (name.contains("ac") || name.contains("cooler") || name.contains("air")) {
            selectedCategory = "AC"
        } else if (name.contains("fan") || name.contains("breeze")) {
            selectedCategory = "FAN"
        } else {
            selectedCategory = "TV"
        }
    }

    var showNumericPad by remember { mutableStateOf(false) }
    var lastPressedButton by remember { mutableStateOf<String?>(null) }
    var signalFlashActive by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Signal firing simulation visualizer
    LaunchedEffect(signalFlashActive) {
        if (signalFlashActive) {
            delay(250)
            signalFlashActive = false
        }
    }

    fun fireSignal(actionName: String) {
        lastPressedButton = actionName
        signalFlashActive = true
        viewModel.handleCustomIRButton(actionName)
        scope.launch {
            delay(1500)
            if (lastPressedButton == actionName) {
                lastPressedButton = null
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                Spacer(modifier = Modifier.height(28.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = activeDevice?.name ?: (if (isBengali) "রিমোট কন্ট্রোলার" else "Remote Controller"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (powerOn) Color(0xFF06D6A0) else Color(0xFFEF476F))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${activeDevice?.brand ?: "Universal"} • ${activeDevice?.type ?: "IR"}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    // Simulated Signal Transmitter LED in top header
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (signalFlashActive) Color(0xFFFF4757).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.5.dp,
                                if (signalFlashActive) Color(0xFFFF4757) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (signalFlashActive) Color(0xFFFF4757) else Color.Gray.copy(alpha = 0.6f))
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Toast notification for last fired button
                AnimatedVisibility(visible = lastPressedButton != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "fired", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBengali) "সংকেত প্রেরিত: ${lastPressedButton?.uppercase()}" else "Signal Transmitted: ${lastPressedButton?.uppercase()}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            )
                        }
                    }
                }

                // --- DYNAMIC CATEGORY PILLS SELECTOR (TV / AC / FAN) ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val categories = listOf(
                        Triple("TV", if (isBengali) "টিভি রিমোট" else "TV Remote", Icons.Default.Tv),
                        Triple("AC", if (isBengali) "এসি রিমোট" else "AC Remote", Icons.Default.Settings),
                        Triple("FAN", if (isBengali) "ফ্যান রিমোট" else "Fan Remote", Icons.Default.Refresh)
                    )
                    categories.forEach { (catId, catLabel, icon) ->
                        val isSelected = selectedCategory == catId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { selectedCategory = catId }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = catLabel,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = catLabel,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // --- STUNNING HARDWARE WAND CASING ---
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(18, 18, 18)),
                    border = BorderStroke(1.5.dp, Color.DarkGray.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("full_remote_wand_body")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (selectedCategory) {
                            "TV" -> {
                                // --- ROW 1: POWER, NUMERIC TOGGLE, MUTE ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Mute button
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleMute()
                                            fireSignal("MUTE")
                                        },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (isMuted) Color(0xFFFFB703).copy(alpha = 0.2f) else Color(33, 33, 33))
                                            .border(1.dp, if (isMuted) Color(0xFFFFB703) else Color.DarkGray.copy(alpha = 0.4f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = if (isMuted) Icons.Default.Close else Icons.Default.PlayArrow,
                                            contentDescription = "Mute key",
                                            tint = if (isMuted) Color(0xFFFFB703) else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // 123 Numeric Pad Toggle
                                    IconButton(
                                        onClick = { showNumericPad = !showNumericPad },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (showNumericPad) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color(33, 33, 33))
                                            .border(1.dp, if (showNumericPad) MaterialTheme.colorScheme.primary else Color.DarkGray.copy(alpha = 0.4f), CircleShape)
                                    ) {
                                        Text(
                                            text = "1 2 3",
                                            color = if (showNumericPad) MaterialTheme.colorScheme.primary else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Power Button (Premium Bright Red Circle)
                                    IconButton(
                                        onClick = {
                                            viewModel.togglePower()
                                            fireSignal("POWER")
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (powerOn) Color(0xFFEF476F) else Color(0x33EF476F))
                                            .border(1.5.dp, Color(0xFFEF476F), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PowerSettingsNew,
                                            contentDescription = "Power button",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // --- OPTIONAL ROW: NUMERIC KEYPAD GRID ---
                                AnimatedVisibility(visible = showNumericPad) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp)
                                            .background(Color(25, 25, 25), RoundedCornerShape(16.dp))
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        for (i in 0..2) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                for (j in 1..3) {
                                                    val num = i * 3 + j
                                                    NumericButton(text = "$num", onClick = { fireSignal("NUM_$num") })
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            NumericButton(text = "INFO", onClick = { fireSignal("INFO") })
                                            NumericButton(text = "0", onClick = { fireSignal("NUM_0") })
                                            NumericButton(text = "EXIT", onClick = { fireSignal("EXIT") })
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // --- ROW 2: SOURCE / OPTIONS / SETTINGS ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SecondaryKey(text = "SOURCE", icon = Icons.Default.Refresh, onClick = { fireSignal("SOURCE") })
                                    SecondaryKey(text = "MENU", icon = Icons.Default.Menu, onClick = { fireSignal("MENU") })
                                    SecondaryKey(text = "TOOLS", icon = Icons.Default.Settings, onClick = { fireSignal("SETTINGS") })
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // --- ROW 3: CIRCULAR D-PAD NAVIGATION CLUSTER ---
                                Box(
                                    modifier = Modifier
                                        .size(170.dp)
                                        .clip(CircleShape)
                                        .background(Color(28, 28, 28))
                                        .border(1.5.dp, Color.DarkGray.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Circular Navigation Sectors
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // UP
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clickable { fireSignal("UP") }
                                                .padding(top = 10.dp),
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = Color.LightGray, modifier = Modifier.size(24.dp))
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // LEFT
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clickable { fireSignal("LEFT") }
                                                    .padding(start = 10.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Left", tint = Color.LightGray, modifier = Modifier.size(24.dp))
                                            }

                                            // Solid central OK / SELECT Button
                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.radialGradient(
                                                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                                        )
                                                    )
                                                    .clickable { fireSignal("OK") }
                                                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "OK",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.White
                                                )
                                            }

                                            // RIGHT
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clickable { fireSignal("RIGHT") }
                                                    .padding(end = 10.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Right", tint = Color.LightGray, modifier = Modifier.size(24.dp))
                                            }
                                        }

                                        // DOWN
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clickable { fireSignal("DOWN") }
                                                .padding(bottom = 10.dp),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = Color.LightGray, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // --- ROW 4: BACK, HOME, INFO CONTROL KEYS ---
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Back Key
                                    ControlKeyCircle(icon = Icons.Default.KeyboardArrowLeft, label = "BACK", onClick = { fireSignal("BACK") })
                                    // Home Key
                                    ControlKeyCircle(icon = Icons.Default.Home, label = "HOME", onClick = { fireSignal("HOME") })
                                    // Guide Key
                                    ControlKeyCircle(icon = Icons.Default.List, label = "GUIDE", onClick = { fireSignal("GUIDE") })
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // --- ROW 5: VOLUME & CHANNEL VERTICAL CAPSULES ---
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(44.dp)
                                ) {
                                    // VOLUME CAPSULE
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(25, 25, 25))
                                            .border(1.dp, Color.DarkGray.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Default.KeyboardArrowUp,
                                            contentDescription = "Vol Up",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable {
                                                    viewModel.changeVolume(1)
                                                    fireSignal("VOLUME_UP")
                                                }
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "VOL",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.LightGray
                                        )
                                        Text(
                                            text = "$currentVolume",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Icon(
                                            Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Vol Down",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable {
                                                    viewModel.changeVolume(-1)
                                                    fireSignal("VOLUME_DOWN")
                                                }
                                        )
                                    }

                                    // CHANNEL CAPSULE
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(25, 25, 25))
                                            .border(1.dp, Color.DarkGray.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Default.KeyboardArrowUp,
                                            contentDescription = "CH Up",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable {
                                                    viewModel.changeChannel(1)
                                                    fireSignal("CHANNEL_UP")
                                                }
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "CH",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.LightGray
                                        )
                                        Text(
                                            text = "$currentChannel",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Icon(
                                            Icons.Default.KeyboardArrowDown,
                                            contentDescription = "CH Down",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable {
                                                    viewModel.changeChannel(-1)
                                                    fireSignal("CHANNEL_DOWN")
                                                }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // --- ROW 6: FOUR COLOR BUTTONS ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ColorCircleButton(color = Color(0xFFEF476F), onClick = { fireSignal("RED_BUTTON") })
                                    ColorCircleButton(color = Color(0xFF06D6A0), onClick = { fireSignal("GREEN_BUTTON") })
                                    ColorCircleButton(color = Color(0xFFFFB703), onClick = { fireSignal("YELLOW_BUTTON") })
                                    ColorCircleButton(color = Color(0xFF118AB2), onClick = { fireSignal("BLUE_BUTTON") })
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // --- ROW 7: SHORTCUT APPS ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppMacroButton(name = "NETFLIX", color = Color(0xFFE50914), onClick = { fireSignal("LAUNCH_NETFLIX") })
                                    AppMacroButton(name = "YOUTUBE", color = Color(0xFFFF0000), onClick = { fireSignal("LAUNCH_YOUTUBE") })
                                    AppMacroButton(name = "PRIME", color = Color(0xFF00A8E1), onClick = { fireSignal("LAUNCH_PRIME") })
                                }
                            }
                            "AC" -> {
                                // --- AC LED GLOWING DISPLAY SCREEN ---
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .background(Color(5, 20, 15), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(10, 150, 100).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (acPower) "${acTemp}°C" else "-- °C",
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (acPower) Color(0xFF00F5D4) else Color.DarkGray,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (acPower) "MODE: $acMode" else "POWER: OFF",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (acPower) Color(0xFF00F5D4).copy(alpha = 0.8f) else Color.DarkGray,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (acPower) "FAN: $acFanSpeed" else "STANDBY",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (acPower) Color(0xFF00F5D4).copy(alpha = 0.8f) else Color.DarkGray,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (acPower && acSwing) "SWING" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF00F5D4).copy(alpha = 0.8f),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // --- CONTROLS ---
                                // ROW 1: POWER & SWING
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleAcSwing()
                                            fireSignal("AC_SWING")
                                        },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (acSwing && acPower) Color(0xFF00A6FB).copy(alpha = 0.2f) else Color(33, 33, 33))
                                            .border(1.dp, if (acSwing && acPower) Color(0xFF00A6FB) else Color.DarkGray.copy(alpha = 0.4f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Swing key",
                                            tint = if (acSwing && acPower) Color(0xFF00A6FB) else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Text(
                                        text = if (isBengali) "এয়ার কন্ডিশনার" else "AIR CONDITIONER",
                                        color = Color.Gray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )

                                    IconButton(
                                        onClick = {
                                            viewModel.toggleAcPower()
                                            fireSignal("AC_POWER")
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (acPower) Color(0xFFEF476F) else Color(0x33EF476F))
                                            .border(1.5.dp, Color(0xFFEF476F), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PowerSettingsNew,
                                            contentDescription = "AC Power button",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                // TEMP CAPSULE ADJUSTER
                                Row(
                                    modifier = Modifier
                                        .widthIn(max = 240.dp)
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Color(25, 25, 25))
                                        .border(1.dp, Color.DarkGray.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (acPower) {
                                                viewModel.adjustAcTemp(-1)
                                                fireSignal("TEMP_DOWN")
                                            }
                                        },
                                        enabled = acPower
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Temp Down",
                                            tint = if (acPower) Color.White else Color.DarkGray,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }

                                    Text(
                                        text = if (isBengali) "তাপমাত্রা" else "TEMP",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (acPower) Color.White else Color.Gray
                                    )

                                    IconButton(
                                        onClick = {
                                            if (acPower) {
                                                viewModel.adjustAcTemp(1)
                                                fireSignal("TEMP_UP")
                                            }
                                        },
                                        enabled = acPower
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = "Temp Up",
                                            tint = if (acPower) Color.White else Color.DarkGray,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // MODES GRID
                                Text(
                                    text = if (isBengali) "মোড নির্বাচন" else "AC MODE SELECT",
                                    color = Color.Gray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.Start).padding(start = 12.dp, bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    val acModes = listOf("COOL", "HEAT", "DRY", "FAN")
                                    acModes.forEach { mode ->
                                        val active = acPower && acMode == mode
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                                .padding(horizontal = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (active) Color(0xFF00A6FB) else Color(30, 30, 30))
                                                .clickable(enabled = acPower) {
                                                    viewModel.setAcMode(mode)
                                                    fireSignal("MODE_$mode")
                                                }
                                                .border(1.dp, if (active) Color(0xFF00A6FB) else Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode,
                                                color = if (active) Color.White else Color.Gray,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // FAN SPEEDS GRID
                                Text(
                                    text = if (isBengali) "ফ্যান স্পীড" else "FAN SPEED CONTROL",
                                    color = Color.Gray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.Start).padding(start = 12.dp, bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    val fanSpeeds = listOf("LOW", "MEDIUM", "HIGH", "AUTO")
                                    fanSpeeds.forEach { speed ->
                                        val active = acPower && acFanSpeed == speed
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                                .padding(horizontal = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (active) Color(0xFF06D6A0) else Color(30, 30, 30))
                                                .clickable(enabled = acPower) {
                                                    viewModel.setAcFanSpeed(speed)
                                                    fireSignal("FAN_$speed")
                                                }
                                                .border(1.dp, if (active) Color(0xFF06D6A0) else Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                         ) {
                                             Text(
                                                 text = speed,
                                                 color = if (active) Color.Black else Color.Gray,
                                                 fontSize = 10.sp,
                                                 fontWeight = FontWeight.Bold
                                             )
                                         }
                                    }
                                }
                            }
                            "FAN" -> {
                                // --- FAN STATUS LED LIGHTS PANEL ---
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .background(Color(10, 10, 25), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(100, 100, 250).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (fanPower) "SPEED: LEVEL $fanSpeed" else "SYSTEM: POWER OFF",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (fanPower) Color(0xFFFFB703) else Color.DarkGray,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (fanPower && fanOscillation) "OSCILLATING ↔️" else "STATIONARY",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (fanPower && fanOscillation) Color(0xFFFFB703) else Color.DarkGray,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (fanPower && fanBreezeMode) "NATURAL WIND 🍃" else "NORMAL MODE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (fanPower && fanBreezeMode) Color(0xFFFFB703) else Color.DarkGray,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // --- CONTROLS ---
                                // ROW 1: POWER, OSCILLATION, BREEZE
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Oscillation Tab
                                    IconButton(
                                        onClick = {
                                            if (fanPower) {
                                                viewModel.toggleFanOscillation()
                                                fireSignal("FAN_OSCILLATE")
                                            }
                                        },
                                        enabled = fanPower,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (fanPower && fanOscillation) Color(0xFFFFB703).copy(alpha = 0.2f) else Color(33, 33, 33))
                                            .border(1.dp, if (fanPower && fanOscillation) Color(0xFFFFB703) else Color.DarkGray.copy(alpha = 0.4f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Swing/Oscillate",
                                            tint = if (fanPower && fanOscillation) Color(0xFFFFB703) else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Power Button in exact Center
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleFanPower()
                                            fireSignal("FAN_POWER")
                                        },
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(if (fanPower) Color(0xFFEF476F) else Color(0x33EF476F))
                                            .border(1.5.dp, Color(0xFFEF476F), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PowerSettingsNew,
                                            contentDescription = "Fan Power button",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    // Breeze Mode
                                    IconButton(
                                        onClick = {
                                            if (fanPower) {
                                                viewModel.toggleFanBreezeMode()
                                                fireSignal("FAN_BREEZE")
                                            }
                                        },
                                        enabled = fanPower,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (fanPower && fanBreezeMode) Color(0xFF06D6A0).copy(alpha = 0.2f) else Color(33, 33, 33))
                                            .border(1.dp, if (fanPower && fanBreezeMode) Color(0xFF06D6A0) else Color.DarkGray.copy(alpha = 0.4f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Natural Breeze Mode",
                                            tint = if (fanPower && fanBreezeMode) Color(0xFF06D6A0) else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // SPEED LEVELS CIRCLES (1 to 5)
                                Text(
                                    text = if (isBengali) "স্পীড লেভেল" else "SPEED LEVEL ADJUSTER",
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.align(Alignment.Start).padding(start = 12.dp, bottom = 12.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (lvl in 1..5) {
                                        val isSelected = fanPower && fanSpeed == lvl
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(30, 30, 30))
                                                .clickable(enabled = fanPower) {
                                                    viewModel.setFanSpeed(lvl)
                                                    fireSignal("SPEED_$lvl")
                                                }
                                                .border(
                                                    1.dp,
                                                    if (isSelected) MaterialTheme.colorScheme.primary else Color.DarkGray.copy(alpha = 0.3f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$lvl",
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.White,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // ADDITIONAL KEY MACROS: TIMER AND LIGHT
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SecondaryKey(
                                        text = if (isBengali) "টাইমার" else "TIMER",
                                        icon = Icons.Default.Refresh,
                                        onClick = { fireSignal("FAN_TIMER") }
                                    )
                                    SecondaryKey(
                                        text = if (isBengali) "লাইট অন/অফ" else "FAN LIGHT",
                                        icon = Icons.Default.Star,
                                        onClick = { fireSignal("FAN_LIGHT_TOGGLE") }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NumericButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(36, 36, 36))
            .clickable(onClick = onClick)
            .border(1.dp, Color.DarkGray.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SecondaryKey(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = text, tint = Color.LightGray, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = text, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ControlKeyCircle(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(33, 33, 33))
                .clickable(onClick = onClick)
                .border(1.dp, Color.DarkGray.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = Color.Gray, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ColorCircleButton(color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick)
            .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
    )
}

@Composable
fun AppMacroButton(name: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(74.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(25, 25, 25))
            .clickable(onClick = onClick)
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}
