package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RemoteDevice
import com.example.ui.viewmodel.RemoteViewModel

@Composable
fun HomeDashboardScreen(
    viewModel: RemoteViewModel,
    onNavigateToScans: () -> Unit,
    onNavigateToWiFi: () -> Unit,
    onNavigateToIR: () -> Unit,
    onNavigateToBluetooth: () -> Unit,
    onNavigateToCast: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToDevice: () -> Unit,
    onNavigateToAutomation: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToFullScreenRemote: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val activeDevice by viewModel.activeDevice.collectAsState()
    val savedDevices by viewModel.savedDevices.collectAsState()
    val powerOn by viewModel.isPowerOn.collectAsState()
    val vol by viewModel.volume.collectAsState()
    val muted by viewModel.isMuted.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("home_dashboard_container")
    ) {
        // --- TOP AREA: Elegant Header ---
        Spacer(modifier = Modifier.height(28.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isBengali) "নমস্কার, এলিট ইউজার" else "Welcome, Elite Client",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = if (isBengali) "স্মার্ট কন্ট্রোল হাব" else "Smart Remote Hub",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    ),
                    modifier = Modifier.testTag("home_app_headline")
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Sub Premium Button or Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigateToPremium() }
                        .background(
                            if (isPremium) Brush.horizontalGradient(
                                colors = listOf(Color(0xFFFFD700), Color(0xFFD4AF37))
                            ) else Brush.horizontalGradient(
                                colors = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                            )
                        )
                        .border(
                            1.dp,
                            if (isPremium) Color.Transparent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Premium logo icon",
                            tint = if (isPremium) Color.Black else Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPremium) "PRO" else "UPGRADE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isPremium) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }


            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- CONNECTED DEVICE STATUS CARD ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("connected_device_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF00A6FB).copy(alpha = 0.05f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (activeDevice != null && activeDevice!!.isOnline) Color(0xFF06D6A0)
                                        else Color(0xFFFFB703)
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (activeDevice == null) {
                                    viewModel.getLocalString("not_connected")
                                } else {
                                    if (activeDevice!!.isOnline) {
                                        if (isBengali) "সক্রিয়: " else "ONLINE: "
                                    } else {
                                        if (isBengali) "অফলাইন: " else "OFFLINE: "
                                    } + activeDevice!!.name
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (activeDevice != null && activeDevice!!.isOnline) Color(0xFF06D6A0) else Color.LightGray
                                )
                            )
                        }

                        // Connect Button leading to scanning view
                        Button(
                            onClick = onNavigateToScans,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B2A4A)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("dashboard_scan_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Device search glass tool",
                                tint = Color(0xFF00A6FB),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBengali) "স্ক্যান" else "Connect",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    if (activeDevice != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${activeDevice!!.brand} • ${if (activeDevice!!.type == "WI_FI") "Wi-Fi (IP: ${activeDevice!!.ipAddress ?: "Auto"})" else "Infrared blaster (IR)"}",
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isBengali) "স্মার্ট টিভি বা আইআর হাব স্ক্যান করে স্বয়ংক্রিয় পেয়ার করুন।"
                            else "Establish connection with active Smart TVs, TV-boxes, or ACs on local frequencies.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- RECENT DEVICES LIST ---
        Text(
            text = viewModel.getLocalString("recent_devices"),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (savedDevices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.getLocalString("empty"),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(savedDevices) { device ->
                    val isActive = activeDevice?.id == device.id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                        modifier = Modifier
                            .width(150.dp)
                            .clickable {
                                viewModel.selectActiveDevice(device)
                                onNavigateToFullScreenRemote()
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = if (device.type == "WI_FI") Icons.Default.Share else Icons.Default.KeyboardArrowDown,
                                contentDescription = "recent device indicator logo",
                                tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = device.name,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = device.brand,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // --- DASHBOARD ACTIONS MENU (6 Modules Grid) ---
        Text(
            text = if (isBengali) "কমান্ড মডিউল সমূহ" else "Command Modules",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("wi_fi_rem"),
                    subtitle = if (isBengali) "স্মার্ট টিভি কন্ট্রোল" else "Direct WiFi keys",
                    icon = Icons.Default.Wifi,
                    color = Color(0xFF00A6FB),
                    onClick = onNavigateToWiFi,
                    tag = "module_wifi_rem"
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("ir_rem"),
                    subtitle = if (isBengali) "ইউনিভার্সাল ব্লাস্টার" else "Infrared blaster",
                    icon = Icons.Default.Share,
                    color = Color(0xFFD4AF37),
                    onClick = onNavigateToIR,
                    tag = "module_ir_rem"
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("bt_rem"),
                    subtitle = if (isBengali) "মোবাইল ও টিভি ব্লুটুথ" else "Mobile & TV BT pair",
                    icon = Icons.Default.Bluetooth,
                    color = Color(0xFF1B8BE6),
                    onClick = onNavigateToBluetooth,
                    tag = "module_bt_rem"
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("cast_scr"),
                    subtitle = if (isBengali) "মিডিয়া শেয়ারিং" else "Galery / Mirroring",
                    icon = Icons.Default.Refresh,
                    color = Color(0xFFD4AF37),
                    onClick = onNavigateToCast,
                    tag = "module_cast_scr"
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("ai_assist"),
                    subtitle = if (isBengali) "জেমিনি চ্যাট সহকারী" else "Gemini AI Butler",
                    icon = Icons.Default.Star,
                    color = Color(0xFF00A6FB),
                    onClick = onNavigateToAI,
                    tag = "module_ai_assist"
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("dev_manager"),
                    subtitle = if (isBengali) "ডিভাইস বিবরণ ও অ্যাপস" else "Storage & Processes",
                    icon = Icons.Default.List,
                    color = Color(0xFF06D6A0),
                    onClick = onNavigateToDevice,
                    tag = "module_dev_manager"
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                ActionCard(
                    title = viewModel.getLocalString("autom_center"),
                    subtitle = if (isBengali) "রুটিন ও টাইমারসমূহ" else "Schedules / Profiles",
                    icon = Icons.Default.KeyboardArrowUp,
                    color = Color(0xFFEF476F),
                    onClick = onNavigateToAutomation,
                    tag = "module_autom_center"
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                // Symmetrical decorative spacer card to balance the layout
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // --- DASHBOARD ON-SCREEN QUICK CONTROLS ---
        AnimatedVisibility(visible = activeDevice != null) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isBengali) "সহজ কন্ট্রোল উইজেট" else "On-Screen Fast Controls",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Quick Mute Button
                            IconButton(
                                onClick = { viewModel.toggleMute() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (muted) Color(0xFFD4AF37) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            ) {
                                Icon(
                                    imageVector = if (muted) Icons.Default.Close else Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Quick volume control button",
                                    tint = if (muted) Color.Black else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Quick Power Button
                            IconButton(
                                onClick = { viewModel.togglePower() },
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(if (powerOn) Color(0xFFEF476F).copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                                    .border(
                                        2.dp,
                                        if (powerOn) Color(0xFFEF476F) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Quick hardware power button",
                                    tint = if (powerOn) Color(0xFFEF476F) else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Quick Source Button
                            IconButton(
                                onClick = { viewModel.changeSource() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Quick dynamic source selector",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (powerOn) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Volume Down Icon",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                                Slider(
                                    value = vol.toFloat(),
                                    onValueChange = { viewModel.changeVolume(it.toInt() - vol) },
                                    valueRange = 0f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF00A6FB),
                                        activeTrackColor = Color(0xFF00A6FB),
                                        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Volume Up Icon",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$vol%",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.5.dp,
            Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = 0.6f),
                    color.copy(alpha = 0.15f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            color.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LowerFastButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .testTag(tag)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFD4AF37),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
