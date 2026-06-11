package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.RemoteViewModel

@Composable
fun DeviceScanScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val scannedDevices by viewModel.scannedDevices.collectAsState()

    var manualIp by remember { mutableStateOf("") }
    var manualName by remember { mutableStateOf("") }
    var manualBrand by remember { mutableStateOf("Samsung") }
    
    var showPairCodeDialog by remember { mutableStateOf(false) }
    var pairCodeInput by remember { mutableStateOf("") }
    var showManualTab by remember { mutableStateOf(false) } // Default to QR Scanner tab first
    var isTorchEnabled by remember { mutableStateOf(false) }
    var isScanningComplete by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // Pulsing circle scale animation for discovery logo
    val infiniteTransition = rememberInfiniteTransition(label = "radar_scale")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_laser"
    )
    val radarProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("device_scan_container")
    ) {
        Spacer(modifier = Modifier.height(28.dp))

        // --- NAV HEADER ---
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = viewModel.getLocalString("auto_scan"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // --- RADAR VISUALIZER CARD ---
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
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (isScanning) {
                                drawCircle(
                                    color = Color(0xFF00A6FB).copy(alpha = 1f - radarProgress),
                                    radius = size.minDimension / 2 * radarProgress,
                                    style = Stroke(width = 4f)
                                )
                                drawCircle(
                                    color = Color(0xFF00A6FB).copy(alpha = (1f - radarProgress) * 0.5f),
                                    radius = size.minDimension / 1.4f * radarProgress,
                                    style = Stroke(width = 2f)
                                )
                            }

                            drawCircle(
                                color = Color(0xFF162A40),
                                radius = 35f
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Radar wifi icon symbol",
                            tint = Color(0xFF00A6FB),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (isScanning) {
                                viewModel.stopBluetoothScanning()
                            } else {
                                viewModel.startBluetoothScanning()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isScanning) Color(0xFFEF476F) else Color(0xFF00A6FB)
                        ),
                        modifier = Modifier.testTag("radar_scan_start_button")
                    ) {
                        Text(
                            text = if (isScanning) {
                                if (isBengali) "সার্চিং বন্ধ করুন" else "STOP DISCOVERY SCAN"
                            } else {
                                if (isBengali) "সার্চিং শুরু করুন" else "START DISCOVERY SCAN"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- SCAN RESULTS LIST ---
            if (scannedDevices.isNotEmpty()) {
                Text(
                    text = "DISCOVERED DEVICES NEARBY",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    scannedDevices.forEach { device ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.addNewDevice(device.name, device.type, device.brand, device.ipAddress)
                                    onBack()
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = device.name,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${device.brand} • ${device.ipAddress}",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AddCircle,
                                contentDescription = "pair device",
                                tint = Color(0xFF00A6FB)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // --- QR CODE PAIRING CAP ---
            Text(
                text = viewModel.getLocalString("pair_qr"),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPairCodeDialog = true }
                    .testTag("pair_qr_card")
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Original pairing QR",
                            tint = Color(0xFF00A6FB),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (isBengali) "কিউআর ও পেয়ার কোড" else "Pair via Scan code",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isBengali) "স্ক্রিনে দেখানো পেয়ার কোড লিখুন অথবা কিউআর কোড স্ক্যান করে পেয়ার করুন।" else "Scan the QR code displayed on the TV screen or enter code.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (showPairCodeDialog) {
                AlertDialog(
                    onDismissRequest = { showPairCodeDialog = false },
                    confirmButton = {
                        if (showManualTab) {
                            TextButton(
                                onClick = {
                                    if (pairCodeInput.length >= 4) {
                                        viewModel.addNewDevice(
                                            name = if (isBengali) "ওয়াই-ফাই স্মার্ট টিভি (${pairCodeInput})" else "WiFi Smart TV (${pairCodeInput})",
                                            type = "WI_FI",
                                            brand = "Smart Hub",
                                            ip = "192.168.1.18"
                                        )
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isBengali) "পেয়ার করা সম্পন্ন হয়েছে!" else "Pairing successfully completed!",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                        showPairCodeDialog = false
                                        pairCodeInput = ""
                                        onBack()
                                    } else {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isBengali) "অনুগ্রহ করে কমপক্ষে ৪ ডিজিটের পেয়ারিং কোড দিন।" else "Please enter at least a 4-digit pairing code.",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            ) {
                                Text(
                                    text = if (isBengali) "পেয়ার করুন" else "Connect Pair",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPairCodeDialog = false }) {
                            Text(text = if (isBengali) "বাতিল" else "Cancel")
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = "Pairing Code Icon",
                                tint = Color(0xFF00A6FB),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isBengali) "টিভি পেয়ারিং ও স্ক্যান" else "TV Pairing & QR Panel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // --- Segmented Tab Controller Row ---
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (!showManualTab) Color(0xFF00A6FB) else Color.Transparent)
                                        .clickable { showManualTab = false }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.QrCode,
                                            contentDescription = "qr icon",
                                            tint = if (!showManualTab) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isBengali) "কিউআর স্ক্যান" else "QR Scan",
                                            fontWeight = FontWeight.Bold,
                                            color = if (!showManualTab) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (showManualTab) MaterialTheme.colorScheme.secondary else Color.Transparent)
                                        .clickable { showManualTab = true }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isBengali) "পেয়ার কোড দিয়ে" else "PIN Code",
                                        fontWeight = FontWeight.Bold,
                                        color = if (showManualTab) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            if (showManualTab) {
                                // --- MANUAL PIN TAB ---
                                Text(
                                    text = if (isBengali) "আপনার স্মার্ট টিভির পর্দায় প্রদর্শিত ৪-৬ ডিজিটের পেয়ারিং কোডটি এখানে লিখুন সংকেত পাঠাতে:" 
                                           else "Enter the 4-6 digit pairing PIN code displayed on your Smart TV screen to establish secure remote link:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                
                                OutlinedTextField(
                                    value = pairCodeInput,
                                    onValueChange = { if (it.length <= 6) pairCodeInput = it },
                                    label = { Text(text = if (isBengali) "কোড লিখুন (যেমন: ৫২৫১)" else "Enter Pair PIN (e.g. 5251)") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedBorderColor = Color(0xFF00A6FB)
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                // --- QR SCANNER TAB ---
                                Text(
                                    text = if (isBengali) "টিভির স্ক্রিনে থাকা কিউআর (QR) কোডটি ক্যামেরার ফ্রেমে ধরুন পেয়ার করার জন্য:"
                                           else "Align TV screen QR code inside the camera viewfinder frame to pair device:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )

                                // Simulated camera viewport
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF101317))
                                        .border(2.dp, if (isScanningComplete) Color.Green else Color(0xFF00A6FB).copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Custom Grid Background
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokeWidth = 1f
                                        val step = 40.dp.toPx()
                                        for (x in 0..size.width.toInt() step step.toInt()) {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.04f),
                                                start = androidx.compose.ui.geometry.Offset(x.toFloat(), 0f),
                                                end = androidx.compose.ui.geometry.Offset(x.toFloat(), size.height),
                                                strokeWidth = strokeWidth
                                            )
                                        }
                                        for (y in 0..size.height.toInt() step step.toInt()) {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.04f),
                                                start = androidx.compose.ui.geometry.Offset(0f, y.toFloat()),
                                                end = androidx.compose.ui.geometry.Offset(size.width, y.toFloat()),
                                                strokeWidth = strokeWidth
                                            )
                                        }
                                    }

                                    // Moving laser line animation
                                    if (!isScanningComplete) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .align(Alignment.TopCenter)
                                                .offset(y = (scanLineProgress * 177).dp)
                                                .background(
                                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                        listOf(
                                                            Color.Transparent,
                                                            Color(0xFFFF0055),
                                                            Color(0xFFFF0055),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                        )
                                    }

                                    // Viewfinder bounding frame
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .border(
                                                1.5.dp,
                                                if (isScanningComplete) Color.Green else Color(0xFF00A6FB),
                                                RoundedCornerShape(8.dp)
                                            )
                                    )

                                    if (isScanningComplete) {
                                        Text(
                                            text = if (isBengali) "স্ক্যান সফল!" else "Scan Success!",
                                            color = Color.Green,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.QrCode,
                                                contentDescription = "scanning logo",
                                                tint = Color.White.copy(alpha = 0.3f),
                                                modifier = Modifier.size(36.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (isBengali) "ক্যামেরা প্রিভিউ..." else "Camera Preview...",
                                                color = Color.White.copy(alpha = 0.3f),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    // Flashlight controller button in top corner
                                    IconButton(
                                        onClick = { isTorchEnabled = !isTorchEnabled },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(36.dp)
                                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = if (isTorchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                            contentDescription = "Torch",
                                            tint = if (isTorchEnabled) Color.Yellow else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Interactive Scan Trigger
                                Button(
                                    onClick = {
                                        isScanningComplete = true
                                        viewModel.addNewDevice(
                                            name = if (isBengali) "ওয়াইফাই টিভি (QR-9831)" else "WiFi TV (QR-9831)",
                                            type = "WI_FI",
                                            brand = "Sony Bravia",
                                            ip = "192.168.1.189"
                                        )
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isBengali) "কিউআর কোড স্ক্যান সম্পন্ন হয়েছে!" else "QR Code paired successfully!",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                        showPairCodeDialog = false
                                        isScanningComplete = false
                                        onBack()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6FB)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = "scan button icon",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isBengali) "টিভি কিউআর স্ক্যান করুন" else "Capture QR Scan",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- DIRECT MANUAL IP PROXY CARD ---
            Text(
                text = "DIRECT LAN MANUAL IP BINDING",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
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
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = manualName,
                        onValueChange = { manualName = it },
                        label = { Text(text = "Device Custom Nickname (e.g. Cinema TV)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = Color(0xFF00A6FB),
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = manualIp,
                        onValueChange = { manualIp = it },
                        label = { Text(text = "Direct Network IP Address (e.g. 192.168.1.100)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = Color(0xFF00A6FB),
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = manualBrand,
                        onValueChange = { manualBrand = it },
                        label = { Text(text = "Appliance Brand (e.g. Sony, LG)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = Color(0xFF00A6FB),
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (manualIp.isNotBlank() && manualName.isNotBlank()) {
                                viewModel.addNewDevice(manualName, "WI_FI", manualBrand, manualIp)
                                manualIp = ""
                                manualName = ""
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6FB)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "CONNECT & STORE LOCAL TV", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
