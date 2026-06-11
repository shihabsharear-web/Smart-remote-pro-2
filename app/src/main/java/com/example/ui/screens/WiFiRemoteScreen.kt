package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.RemoteViewModel

@Composable
fun WiFiRemoteScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit,
    onNavigateToFullScreenRemote: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val powerOn by viewModel.isPowerOn.collectAsState()
    val vol by viewModel.volume.collectAsState()
    val muted by viewModel.isMuted.collectAsState()
    val currentChannel by viewModel.currentChannel.collectAsState()
    val currentSource by viewModel.currentSource.collectAsState()
    val activeDevice by viewModel.activeDevice.collectAsState()

    var showNumberPad by remember { mutableStateOf(false) }
    var useTouchpadMode by remember { mutableStateOf(false) }
    var keyboardInputBuffer by remember { mutableStateOf("") }
    var inputModeEnabled by remember { mutableStateOf(false) }

    val cursorX by viewModel.cursorX.collectAsState()
    val cursorY by viewModel.cursorY.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("wifi_remote_container")
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // --- TOP NAV BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back to dashboard",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = activeDevice?.name ?: (if (isBengali) "ওয়াই-ফাই রিমোট" else "Smart WiFi Remote"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp
                )
            )

            // Switch layout modes (Pad vs Touchpad)
            IconButton(
                onClick = { useTouchpadMode = !useTouchpadMode },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (useTouchpadMode) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = if (useTouchpadMode) Icons.Default.Menu else Icons.Default.Build,
                    contentDescription = "Toggle Touchpad Mode",
                    tint = if (useTouchpadMode) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- FULL SCREEN REMOTE OPTION CARD ---
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            ),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable { onNavigateToFullScreenRemote() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "Full Screen Remote Option",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isBengali) "রিমোট ফুল স্ক্রিন করুন" else "Full Screen Remote Mode",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isBengali) "সব বাটন সহ একটি পূর্ণাঙ্গ রিমোট লেআউট খুলুন।" else "Access all standard keys in a realistic remote control design.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 11.sp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Open full screen",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- HARDWARE POWER ROW ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Source Selector
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { viewModel.changeSource() }
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Source code launcher",
                        tint = Color(0xFFD4AF37),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = currentSource,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Power key
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .clickable { viewModel.togglePower() }
                    .background(if (powerOn) Color(0xFFEF476F).copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    .border(
                        2.dp,
                        if (powerOn) Color(0xFFEF476F) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Power button toggler",
                    tint = if (powerOn) Color(0xFFEF476F) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Indicator Channel Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (isBengali) "চ্যানেল: $currentChannel" else "CH: $currentChannel",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- REMOTE BODY AREA ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // 1. TOUCHPAD MODE CANVAS
            if (useTouchpadMode) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBengali) "স্মার্ট টাচপ্যাড কনসোল" else "Precision Touch Cushion",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    viewModel.updateTouchpadCursor(dragAmount.x, dragAmount.y)
                                }
                            }
                            .clickable { viewModel.tapTouchpad() }
                            .testTag("touchpad_canvas")
                    ) {
                        // Drawing cursor position inside coordinate
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Cross lines representing focus grids
                            drawLine(
                                color = Color.DarkGray.copy(alpha = 0.5f),
                                start = androidx.compose.ui.geometry.Offset(0f, cursorY),
                                end = androidx.compose.ui.geometry.Offset(size.width, cursorY),
                                strokeWidth = 1f
                            )
                            drawLine(
                                color = Color.DarkGray.copy(alpha = 0.5f),
                                start = androidx.compose.ui.geometry.Offset(cursorX, 0f),
                                end = androidx.compose.ui.geometry.Offset(cursorX, size.height),
                                strokeWidth = 1f
                            )

                            // Interactive center target indicator glowing blue-gold
                            drawCircle(
                                color = Color(0xFF00A6FB).copy(alpha = 0.3f),
                                radius = 30f,
                                center = androidx.compose.ui.geometry.Offset(cursorX, cursorY)
                            )
                            drawCircle(
                                color = Color(0xFF00A6FB),
                                radius = 10f,
                                center = androidx.compose.ui.geometry.Offset(cursorX, cursorY)
                            )
                            drawCircle(
                                color = Color(0xFFFFD700),
                                radius = 3f,
                                center = androidx.compose.ui.geometry.Offset(cursorX, cursorY)
                            )
                        }

                        Text(
                            text = if (isBengali) "কার্সার নাড়াতে আঙুল টানুন। ক্লিক করতে আলতো চাপুন।"
                            else "Drag cursor. Tap once to submit virtual TV clicks.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                        )
                    }
                }
            }

            // 2. TACTILE BUTTONS & D-PAD DOME MODE
            if (!useTouchpadMode) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // --- SMART SHORTCUT CIRCLE BUTTONS ROW ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // YouTube (Red)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF0000))
                                .clickable { viewModel.logAction("LAUNCH_YOUTUBE", "TV") }
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "YouTube",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Netflix (Crimson Red)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE50914))
                                .clickable { viewModel.logAction("LAUNCH_NETFLIX", "TV") }
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = "Netflix",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Browser (Light Blue)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1F8BE6))
                                .clickable { viewModel.logAction("LAUNCH_BROWSER", "TV") }
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Browser",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Prime Video (Teal Blue)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00A8E8))
                                .clickable { viewModel.logAction("LAUNCH_PRIME_VIDEO", "TV") }
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "Prime Video",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // VOLUME ROCKER, CHANNEL ROCKER AND D-PAD COMPACTLY INTEGRATED
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Volume rocker
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .padding(vertical = 4.dp)
                        ) {
                            IconButton(onClick = { viewModel.changeVolume(5) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Add, "vol +", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            }
                            Text(text = "VOL", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                            Text(text = "$vol", color = Color(0xFF00A6FB), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = { viewModel.changeVolume(-5) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, "vol -", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            }
                        }

                        // Compact Center D-Pad
                        Box(
                            modifier = Modifier
                                .size(145.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            // OK button at the center
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
                                    .clickable { viewModel.tapTouchpad() }
                                    .testTag("dpad_center_ok"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "OK",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }

                            // UP Direction Key
                            IconDirectionKeyMini(
                                icon = Icons.Default.KeyboardArrowUp,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 4.dp),
                                onClick = { viewModel.updateTouchpadCursor(0f, -40f) },
                                tag = "dpad_up"
                            )

                            // DOWN Direction Key
                            IconDirectionKeyMini(
                                icon = Icons.Default.KeyboardArrowDown,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 4.dp),
                                onClick = { viewModel.updateTouchpadCursor(0f, 40f) },
                                tag = "dpad_down"
                            )

                            // LEFT Direction Key
                            IconDirectionKeyMini(
                                icon = Icons.Default.KeyboardArrowLeft,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 4.dp),
                                onClick = { viewModel.updateTouchpadCursor(-40f, 0f) },
                                tag = "dpad_left"
                            )

                            // RIGHT Direction Key
                            IconDirectionKeyMini(
                                icon = Icons.Default.KeyboardArrowRight,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 4.dp),
                                onClick = { viewModel.updateTouchpadCursor(40f, 0f) },
                                tag = "dpad_right"
                            )
                        }

                        // Channel Rocker
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .padding(vertical = 4.dp)
                        ) {
                            IconButton(onClick = { viewModel.changeChannel(1) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.KeyboardArrowUp, "ch +", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            }
                            Text(text = "CH", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                            Text(text = "$currentChannel", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = { viewModel.changeChannel(-1) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.KeyboardArrowDown, "ch -", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // SECONDARY KEY ACTIONS (Mute, Home, Back, Menu, Source)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircleFunctionButtonMini(icon = if (muted) Icons.Default.Close else Icons.Default.VolumeMute, label = "Mute", onClick = { viewModel.toggleMute() })
                        CircleFunctionButtonMini(icon = Icons.Default.Home, label = "Home", onClick = { viewModel.logAction("WIFI_HOME", "TV") })
                        CircleFunctionButtonMini(icon = Icons.Default.ArrowBack, label = "Back", onClick = { viewModel.logAction("WIFI_BACK", "TV") })
                        CircleFunctionButtonMini(icon = Icons.Default.List, label = "Menu", onClick = { viewModel.logAction("WIFI_MENU", "TV") })
                        CircleFunctionButtonMini(icon = Icons.Default.Refresh, label = "Source", onClick = { viewModel.changeSource() })
                    }
                }
            }
        }

        // --- EXPANDABLE NUMBER KEYPAD SHELF ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Transparent
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clickable { showNumberPad = !showNumberPad }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBengali) "কীপ্যাড প্যানেল" else "Numerical Keypad Layout",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (showNumberPad) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expand Keypad Row",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(visible = showNumberPad) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        val numbers = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("CLEAR", "0", "ENTER")
                        )

                        numbers.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                row.forEach { num ->
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp, 44.dp)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                            .clickable {
                                                if (num.toIntOrNull() != null) {
                                                    viewModel.selectChannelNo(num.toInt())
                                                } else {
                                                    viewModel.logAction("KEYPAD_$num", "TV")
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = num,
                                            color = if (num == "CLEAR" || num == "ENTER") Color(0xFFD4AF37) else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (num.length > 1) 10.sp else 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- VIRTUAL KEYBOARD ENVELOPE INPUT ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .navigationBarsPadding(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = keyboardInputBuffer,
                    onValueChange = { keyboardInputBuffer = it },
                    placeholder = {
                        Text(
                            text = if (isBengali) "টিভিতে টাইপ করুন..." else "Send keys to smart TV...",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("keypad_keyboard_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (keyboardInputBuffer.isNotBlank()) {
                            viewModel.logAction("SEND_KEYBOARD_TEXT: $keyboardInputBuffer", "TV")
                            keyboardInputBuffer = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF00A6FB))
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Submit typed key texts",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IconDirectionKey(
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit,
    tag: String
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Direction key navigation button",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun CircleFunctionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 10.sp)
    }
}

@Composable
fun IconDirectionKeyMini(
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit,
    tag: String
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Direction key",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun CircleFunctionButtonMini(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 8.sp)
    }
}
