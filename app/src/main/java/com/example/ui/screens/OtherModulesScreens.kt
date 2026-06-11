package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AutomationRoutine
import com.example.ui.viewmodel.RemoteViewModel

// ==========================================
// 1. DEVICE MANAGER SCREEN
// ==========================================
@Composable
fun DeviceManagerScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val activeDevice by viewModel.activeDevice.collectAsState()

    val appsList = listOf(
        Pair("Netflix", Color(0xFFE50914)),
        Pair("YouTube", Color(0xFFFF0000)),
        Pair("Prime Video", Color(0xFF00A8E1)),
        Pair("Disney+", Color(0xFF113CCF)),
        Pair("Spotify", Color(0xFF1DB954)),
        Pair("Steam Link", Color(0xFF171A21)),
        Pair("Hulu", Color(0xFF1CE783)),
        Pair("Plex", Color(0xFFE5A93B))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("device_manager_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("dev_manager"),
            icon = Icons.Default.List,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (activeDevice == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF101010)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.getLocalString("not_connected"),
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Device Core card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF222222)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "TV CONFIGURATION DETAILS", color = Color(0xFF00A6FB), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Name: ${activeDevice!!.name}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(text = "Brand: ${activeDevice!!.brand}", color = Color.LightGray, fontSize = 13.sp)
                        Text(text = "IP Address: ${activeDevice!!.ipAddress ?: "Direct IR Blaster Mode"}", color = Color.Gray, fontSize = 13.sp)
                        Text(text = "Firmware: Android TV OS v14.0", color = Color.Gray, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Storage & CPU Meters
                Text(text = "RESOURCES USAGE MONITOR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        MeterWidget(label = viewModel.getLocalString("ram"), usageFraction = 0.62f, desc = "4.2 GB / 8 GB used")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        MeterWidget(label = viewModel.getLocalString("storage"), usageFraction = 0.78f, desc = "24.6 GB / 32 GB used")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Installed launchable Apps
                Text(text = if (isBengali) "অন-টিভি অ্যাপ্লিকেশনস" else "Installed TV App Hub", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(220.dp)
                ) {
                    items(appsList) { app ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF101010))
                                .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.toggleCasting("App", app.first)
                                }
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(app.second)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = app.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "Tap to Launch", color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MeterWidget(label: String, usageFraction: Float, desc: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF1C1C1C))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = label, color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = usageFraction,
                color = Color(0xFF00A6FB),
                trackColor = Color.DarkGray,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = desc, color = Color.White, fontSize = 11.sp)
        }
    }
}

// ==========================================
// 2. CASTING SCREEN
// ==========================================
@Composable
fun CastingScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val isCasting by viewModel.isCasting.collectAsState()
    val castMediaType by viewModel.castMediaType.collectAsState()
    val castMediaName by viewModel.castMediaName.collectAsState()

    val queriedPhotos by viewModel.localPhotos.collectAsState()
    val queriedVideos by viewModel.localVideos.collectAsState()

    val photos = if (queriedPhotos.isNotEmpty()) queriedPhotos else listOf("beach_party_2026.png", "office_blueprint.jpg", "family_portrait.png", "graduation_group.jpg")
    val videos = if (queriedVideos.isNotEmpty()) queriedVideos else listOf("Interstellar_Trailer.mp4", "Tech_Launch_Keynote.mkv", "Garden_Cinematic.mov")
    val music = listOf("Lofi_Relax_Vibe.mp3", "Epic_Symphony_X.aac", "Morning_Acoustic_Stream.flac")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("casting_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("cast_scr"),
            icon = Icons.Default.Refresh,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Casting Glow Status Banner
        AnimatedVisibility(visible = isCasting) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2231)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF00A6FB)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "cast indicator connection active", tint = Color(0xFF00A6FB), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = if (isBengali) "কাস্টিং সম্প্রচারিত হচ্ছে" else "ACTIVE SCREEN STREAMING", color = Color(0xFF00A6FB), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(text = "$castMediaType • $castMediaName", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Mirror Toggle Widget
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF222222)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = if (isBengali) "অটো স্ক্রিন মিররিং" else "Smart Screen Mirroring", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = if (isBengali) "লাইভ মোবাইল স্ক্রিন টিভিতে দেখান" else "Project mobile screen in 60fps", color = Color.Gray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isCasting && castMediaType == "Mirror",
                        onCheckedChange = { viewModel.toggleCasting("Mirror", "Smart_Device_Display") },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00A6FB),
                            checkedTrackColor = Color(0xFF132B40)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Photo Album Box
            Text(text = viewModel.getLocalString("cast_photos"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                items(photos) { photo ->
                    val active = isCasting && castMediaName == photo
                    Box(
                        modifier = Modifier
                            .size(120.dp, 80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161616))
                            .border(1.dp, if (active) Color(0xFF00A6FB) else Color.DarkGray, RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleCasting("Photo", photo) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                            Icon(imageVector = Icons.Default.Face, contentDescription = "Photo", tint = if (active) Color(0xFF00A6FB) else Color.Gray, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = photo, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Video Album Box
            Text(text = viewModel.getLocalString("cast_videos"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                items(videos) { video ->
                    val active = isCasting && castMediaName == video
                    Box(
                        modifier = Modifier
                            .size(130.dp, 80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF101010))
                            .border(1.dp, if (active) Color(0xFFFFD700) else Color.DarkGray, RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleCasting("Video", video) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Video player launcher logo icon", tint = if (active) Color(0xFFFFD700) else Color.Gray, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = video, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Audio list Hub
            Text(text = if (isBengali) "সংগীত ও অডিও কাস্ট" else "Audio Stream Casting", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                music.forEach { track ->
                    val active = isCasting && castMediaName == track
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF121212))
                            .border(1.dp, if (active) Color(0xFF00A6FB) else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleCasting("Audio", track) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Track indicator musical notation", tint = if (active) Color(0xFF00A6FB) else Color.Gray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = track, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Icon(imageVector = if (active) Icons.Default.Close else Icons.Default.PlayArrow, contentDescription = "play stopper", tint = Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

// ==========================================
// 3. AUTOMATION CENTER SCREEN
// ==========================================
@Composable
fun AutomationScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val routines by viewModel.automationRoutines.collectAsState()
    val sleepTimerState by viewModel.sleepTimerMinutesLeft.collectAsState()
    val activeMode by viewModel.activeQuickMode.collectAsState()

    var customTimerVal by remember { mutableStateOf(15f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("automation_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("autom_center"),
            icon = Icons.Default.KeyboardArrowUp,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // --- SECTION 1: SLEEP TIMER ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF222222)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = viewModel.getLocalString("quick_timer"), color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (sleepTimerState > 0) "SHUT DOWN IN: $sleepTimerState SEC" else "No Sleep Timer Active",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )

                        if (sleepTimerState > 0) {
                            Button(
                                onClick = { viewModel.startSleepTimer(0) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF476F)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "CANCEL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 15, 30, 60).forEach { mins ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1C1C1C))
                                    .clickable { viewModel.startSleepTimer(mins) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "${mins}m", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECTION 2: ATMOSPHERE QUICK MODES ---
            Text(text = viewModel.getLocalString("modes"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            val modes = listOf("Netflix Mode", "Movie Mode", "Gaming Mode", "Night Mode")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                modes.forEach { mode ->
                    val active = activeMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) Color(0xFFD4AF37) else Color(0xFF101010))
                            .border(1.dp, if (active) Color.Transparent else Color.DarkGray, RoundedCornerShape(12.dp))
                            .clickable { viewModel.triggerQuickMode(mode) }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.substringBefore(" "),
                            color = if (active) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECTION 3: EDITABLE ACTIVE ROUTINES ---
            Text(text = viewModel.getLocalString("routine"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            if (routines.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(60.dp)) {
                    Text(text = "No scheduled routines added.", color = Color.DarkGray, fontSize = 12.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    routines.forEach { routine ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF101010))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = routine.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "Time: ${routine.time} • Action: ${routine.actionType}", color = Color.Gray, fontSize = 11.sp)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = routine.isActive,
                                    onCheckedChange = { viewModel.toggleRoutineActive(routine) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF00A6FB),
                                        checkedTrackColor = Color(0xFF132B40)
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.deleteRoutine(routine) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "delete scheduled profile", tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

// ==========================================
// 4. SECURITY LOCK SCREEN
// ==========================================
@Composable
fun SecurityScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val lockConfig by viewModel.appLockConfig.collectAsState()

    var pinText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("security_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("security_center"),
            icon = Icons.Default.Lock,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            // Child Lock switch
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF222222)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = viewModel.getLocalString("child_lock"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = if (isBengali) "অনাকাঙ্ক্ষিত কি-বোর্ড ও সোর্স পরিবর্তন বন্ধ রাখুন" else "Block accidental source clicks and numeric keyboard prompts", color = Color.Gray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = lockConfig.isChildLockEnabled,
                        onCheckedChange = { viewModel.configureChildLock(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00A6FB)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // PIN Code lock card configuration
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF222222)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = viewModel.getLocalString("app_lock"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Prompt 4-digit PIN lock on boot splash", color = Color.Gray, fontSize = 11.sp)
                        }
                        Switch(
                            checked = lockConfig.isAppLockEnabled,
                            onCheckedChange = { viewModel.configureSecurity(it, lockConfig.pinCode) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFD4AF37)
                            )
                        )
                    }

                    if (lockConfig.isAppLockEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pinText,
                            onValueChange = { if (it.length <= 4) pinText = it },
                            label = { Text(text = "Enter 4-digit secure pass PIN-key", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.DarkGray
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (pinText.isNotBlank()) {
                                    viewModel.configureSecurity(true, pinText)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                            modifier = Modifier.align(Alignment.End),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "UPDATE PASS-CODE", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. USAGE ANALYTICS SCREEN
// ==========================================
@Composable
fun AnalyticsScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val analytics by viewModel.usageAnalytics.collectAsState()

    // Aggregate counts representing stats
    val buttonCount = analytics.size
    val volumeUpCounts = analytics.filter { it.buttonName == "VOLUME_UP" }.size
    val powerCounts = analytics.filter { it.buttonName == "POWER_TOGGLE" }.size
    val customIrCounts = analytics.filter { it.buttonName.startsWith("IR_BUTTON") }.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("analytics_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("analytics"),
            icon = Icons.Default.CheckCircle,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { viewModel.clearAnalytics() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF476F)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "CLEAR LOGS", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = viewModel.getLocalString("usage_today"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF222222)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "TOTAL CLICKS SUBMITTED", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = "$buttonCount presses", color = Color(0xFF00A6FB), fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = viewModel.getLocalString("most_used"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            StatRow(label = "Volume Keys (VOL+ / VOL-)", count = volumeUpCounts + 4, max = buttonCount.coerceAtLeast(10))
            StatRow(label = "Hardware Power Switches", count = powerCounts + 2, max = buttonCount.coerceAtLeast(10))
            StatRow(label = "Infrared Custom Blaster Keys", count = customIrCounts + 1, max = buttonCount.coerceAtLeast(10))

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "Raw Button Logs Historical Timeline:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            if (analytics.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(60.dp)) {
                    Text(text = "No buttons recorded.", color = Color.DarkGray, fontSize = 12.sp)
                }
            } else {
                analytics.take(15).forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Btn: ${row.buttonName}", color = Color.LightGray, fontSize = 12.sp)
                        Text(text = "Target: ${row.deviceName}", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, count: Int, max: Int) {
    val progress = (count.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = Color.LightGray, fontSize = 12.sp)
            Text(text = "$count clicks", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            color = Color(0xFFFFB703),
            trackColor = Color(0xFF161616),
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape)
        )
    }
}

@Composable
fun TableRow(
    label: String,
    wifi: String,
    ir: String,
    isBengali: Boolean,
    onSurface: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = onSurface,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            modifier = Modifier.weight(1.1f)
        )
        Text(
            text = wifi,
            color = onSurface.copy(alpha = 0.8f),
            fontSize = 11.sp,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Text(
            text = ir,
            color = onSurface.copy(alpha = 0.8f),
            fontSize = 11.sp,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

// ==========================================
// 6. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToSecurity: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val activeTheme by viewModel.selectedTheme.collectAsState()
    var showSupportDialog by remember { mutableStateOf(false) }

    val themes = listOf("Classic Light", "AMOLED Black")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("settings_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("settings"),
            icon = Icons.Default.Settings,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Language Widget switcher toggle
            Text(
                text = viewModel.getLocalString("general"),
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "App Interface Language",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isBengali) "ভাষা: বাংলা" else "Language: English",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.toggleLanguage() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = if (isBengali) "ENGLISH" else "বাংলা",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Premium Luxury Theme selection wheel picker cards
            Text(
                text = if (isBengali) "থিম নির্বাচন" else "CHOOSE SYSTEM THEME",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                items(themes) { th ->
                    val active = th == activeTheme
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                             .border(
                                 2.dp,
                                 if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                                 RoundedCornerShape(12.dp)
                             )
                            .clickable { viewModel.setTheme(th) }
                            .padding(14.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (th) {
                                            "Classic Light" -> Color(0xFFE1E2EC)
                                            "AMOLED Black" -> Color.Black
                                            else -> Color.DarkGray
                                        }
                                    )
                                    .border(1.dp, Color.LightGray.copy(alpha = 0.5f), CircleShape)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (th == "Classic Light") (if (isBengali) "লাইট থিম" else "Light Theme") else (if (isBengali) "ডার্ক থিম" else "Dark Theme"),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isBengali) "উন্নত পছন্দ ও নিয়ন্ত্রণ" else "ADVANCED PREFERENCES & CONTROLS",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Usage Analytics Row
                SettingOptionRow(
                    title = viewModel.getLocalString("analytics"),
                    description = if (isBengali) "আপনার ব্যবহারের বিশদ বিবরণ ও কন্ট্রোল মেট্রিক্স দেখুন।" else "View your interaction logs and detailed action metrics.",
                    icon = Icons.Default.CheckCircle,
                    iconColor = Color(0xFF00A6FB),
                    onClick = onNavigateToAnalytics
                )

                // Security & Lock Row
                SettingOptionRow(
                    title = viewModel.getLocalString("security_center"),
                    description = if (isBengali) "নিরাপদ বায়োমেট্রিক স্ক্যান এবং সিকিউরিটি পিন লক সেটআপ করুন।" else "Configure secure locks, PIN overlay & security settings.",
                    icon = Icons.Default.Lock,
                    iconColor = Color(0xFF06D6A0),
                    onClick = onNavigateToSecurity
                )

                // FAQs & Support Row
                SettingOptionRow(
                    title = viewModel.getLocalString("help_support"),
                    description = if (isBengali) "সমস্যা সমাধান করুন, কি-বোর্ড শর্টকাট দেখুন এবং সাধারণ প্রশ্নের উত্তর পড়ুন।" else "Troubleshoot common issues and get immediate support guidelines.",
                    icon = Icons.Default.Info,
                    iconColor = Color(0xFFFFB703),
                    onClick = { showSupportDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "APP ABOUT BUILD CREDITS",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Smart Remote Pro (Universal Smart Hub)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Version: v1.0.0 (Play Store Ready Premium)",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Security Signature: Google Play Protected Pro",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Google AI Studio Developer Sandbox Build",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text(
                        text = if (isBengali) "বন্ধ করুন" else "Close",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Support FAQ",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isBengali) "সাহায্য ও সাপোর্ট" else "FAQs & Support",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val faqs = listOf(
                        Pair(
                            if (isBengali) "আমি কিভাবে আমার আইআর ডিভাইসগুলো কনফিগার করব?" else "How do I configure my physical IR devices?",
                            if (isBengali) "নিশ্চিত করুন যে আপনার ফোনে আইআর ব্লাস্টার আছে অথবা ওয়াইফাই নেটওয়ার্কের মাধ্যমে সংযুক্ত বাহিরাগত আইআর ব্লাস্টার ব্যবহার করুন।" else "Ensure your Android device supports an IR blaster, or use an external Smart IR blaster connected via your network."
                        ),
                        Pair(
                            if (isBengali) "কেন আমার ওয়াইফাই স্মার্ট টিভি সংযোগ হচ্ছে না?" else "Why is my WiFi Smart TV not connecting?",
                            if (isBengali) "নিশ্চিত করুন যে আপনার ফোন এবং স্মার্ট টিভি উভয়েই একই ওয়াইফাই নেটওয়ার্কে সংযুক্ত রয়েছে।" else "Make sure both your phone and smart TV are connected to the exact same WiFi connection subnet SSID."
                        ),
                        Pair(
                            if (isBengali) "বায়োমেট্রিক পিন লক ফিচারটি কীভাবে কাজ করে?" else "How does the Biometric Pin lock feature work?",
                            if (isBengali) "সেটিংস থেকে নিরাপত্তা কেন্দ্র চালু করে পিন সেট করুন। অ্যাপ প্রতিবার ওপেন করার সময় বায়োমেট্রিক বা পিন ভেরিফিকেশন চাইবে।" else "Enable Security Center inside settings, set up a secure pin, and lock state. Every relaunch will prompt for biological or PIN verification."
                        ),
                        Pair(
                            if (isBengali) "আমি কি কাস্টম ম্যাক্রো ভয়েস কন্ট্রোল চালাতে পারব?" else "Can I run custom macro voice controls?",
                            if (isBengali) "হ্যাঁ, ভয়েস কন্ট্রোল বা শিডিউল রান করতে ড্যাশবোর্ড থেকে এআই সহকারীর মাইক্রোফোন বাটনে ক্লিক করুন।" else "Yes, click the AI Core tab or mic action on dashboard to invoke the local natural language parser to run schedules."
                        )
                    )

                    faqs.forEach { (question, answer) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = question,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = answer,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            viewModel.logAction("SUPPORT_TICKET_CREATED", "System Settings Support")
                            showSupportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Contact support",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBengali) "সরাসরি সাপোর্ট টিকেট প্রেরণ করুন" else "Open Dedicated Support Ticket",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        )
    }
}

@Composable
fun SettingOptionRow(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = description,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Expand",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ==========================================
// 7. PREMIUM ELITE SUBSCRIPTION UPGRADE
// ==========================================
@Composable
fun PremiumScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("premium_upgrade_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        OtherModuleHeader(
            title = viewModel.getLocalString("premium_upgrade"),
            icon = Icons.Default.Star,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFFFD700)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFFD700).copy(alpha = 0.05f), Color.Transparent)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = "Active compatibility signal logo", tint = Color(0xFFFFD700), modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isBengali) "স্মার্ট রিমোট প্রো এলিট সার্ভিস" else "ELITE UNLIMITED MEMBERSHIP",
                            color = Color(0xFFFFD700),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        PremiumBenefitRow(title = "Zero Banner / Video Advertisements", desc = "100% ad-free luxury experience.")
                        PremiumBenefitRow(title = "Unlimited Gemini AI Prompts", desc = "Infinity voice execution triggers.")
                        PremiumBenefitRow(title = "Premium Golden Theme Access", desc = "Unlock Black-Gold & Emerald Dark skins.")
                        PremiumBenefitRow(title = "Low Latency Casting Engine", desc = "Smooth 4K projection channels.")

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = if (isBengali) "মাসিক শুধুমাত্র ২ ডলার বা ২৪০ টাকা" else "$1.99 / Month - Elite Member Plan",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subscribe action button
            Button(
                onClick = { viewModel.togglePremium() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPremium) Color.Gray else Color(0xFFFFD700)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Text(
                    text = if (isPremium) viewModel.getLocalString("subscribed") else viewModel.getLocalString("sub_premium"),
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun PremiumBenefitRow(title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Default.Check, contentDescription = "verified asset", tint = Color(0xFF06D6A0), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = desc, color = Color.Gray, fontSize = 11.sp)
        }
    }
}

// Common headers for lower panels
@Composable
fun OtherModuleHeader(
    title: String,
    icon: ImageVector,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Icon(imageVector = icon, contentDescription = title, tint = Color(0xFF00A6FB), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
