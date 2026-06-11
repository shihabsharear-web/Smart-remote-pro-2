package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.RemoteViewModel

@Composable
fun BluetoothRemoteScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isBengali by viewModel.isBengali.collectAsState()

    // Determine required permissions depending on SDK version
    val requiredPermissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        listOf(
            android.Manifest.permission.BLUETOOTH_SCAN,
            android.Manifest.permission.BLUETOOTH_CONNECT,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )
    } else {
        listOf(
            android.Manifest.permission.BLUETOOTH,
            android.Manifest.permission.BLUETOOTH_ADMIN,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    // Check pre-existing status
    var permissionsGranted by remember {
        mutableStateOf(
            requiredPermissions.all { perm ->
                androidx.core.content.ContextCompat.checkSelfPermission(context, perm) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
        )
    }

    // Permission launcher in Jetpack Compose
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it }
    }

    if (!permissionsGranted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp)
                .testTag("bluetooth_permissions_request_container"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00A6FB).copy(alpha = 0.15f))
                    .border(2.dp, Color(0xFF00A6FB), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = "Bluetooth Icon Permission",
                    tint = Color(0xFF00A6FB),
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBengali) "ব্লুটুথ পারমিশন প্রয়োজন" else "Bluetooth Controller Permission",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isBengali) 
                            "আশেপাশের টিভি এবং রিসিভার মিডিয়া কানেক্ট করার জন্য ব্লুটুথ ডিভাইস স্ক্যানিং এবং কানেকশন পারমিশন প্রয়োজন। দয়া করে পারমিশন মঞ্জুর করুন।"
                            else "To search for and pair with physical smart screens, we require standard scanning and connecting authorizations. Please grant the requested permissions.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 20.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { launcher.launch(requiredPermissions.toTypedArray()) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6FB)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, "agree", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = if (isBengali) "অনুমতি দিন এবং শুরু করুন" else "GRANT PERMISSION & ENABLE", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = onBack) {
                        Text(text = if (isBengali) "ফিরে যান" else "GO BACK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        return
    }

    val isConnected by viewModel.isBluetoothConnected.collectAsState()
    val connectedDeviceName by viewModel.bluetoothConnectedDeviceName.collectAsState()
    val isScanning by viewModel.isBtScanning.collectAsState()
    val scannedDevices by viewModel.btScannedDevices.collectAsState()
    val btConnectionHistory by viewModel.btConnectionHistory.collectAsState()
    val isBluetoothHardwareEnabled by viewModel.isBluetoothHardwareEnabled.collectAsState()
    val pairingDevice by viewModel.pairingDevice.collectAsState()
    val isPairingInProgress by viewModel.isPairingInProgress.collectAsState()

    var activeDropdownDevice by remember { mutableStateOf<String?>(null) }
    var deviceToDelete by remember { mutableStateOf<String?>(null) }

    val powerOn by viewModel.isPowerOn.collectAsState()
    val vol by viewModel.volume.collectAsState()
    val muted by viewModel.isMuted.collectAsState()
    val currentChannel by viewModel.currentChannel.collectAsState()
    val currentSource by viewModel.currentSource.collectAsState()

    // --- BLUETOOTH PAIRING DIALOG WIZARD (context aware button combos) ---
    if (pairingDevice != null) {
        val device = pairingDevice!!
        AlertDialog(
            onDismissRequest = { viewModel.cancelPairing() },
            title = {
                Text(
                    text = if (isBengali) "নতুন ডিভাইস পেয়ার করুন" else "Pair New Device",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isBengali) "আপনি কি '${device.name}' স্ক্রীনের সাথে নতুন করে পেয়ার ও কানেক্ট করতে চান?" else "Would you like to authorize secure Bluetooth pairing with '${device.name}'?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // BRAND SPECIFIC SHORTCUT GRAPHIC CARD
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "info button combos",
                                    tint = Color(0xFF00A6FB),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBengali) "টিভি পেয়ারিং বাটন কম্বিনেশন:" else "Required TV Remote Combo:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF00A6FB))
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val (guideBengali, guideEnglish) = when {
                                device.name.contains("Xiaomi", ignoreCase = true) || device.name.contains("Mi", ignoreCase = true) -> {
                                    "টিভির ২০ সেন্টিমিটার কাছে গিয়ে অরিজিনাল ফিজিক্যাল রিমোটের 'হোম' (Home) এবং 'ব্যাক' (Back) বাটন দুটি একসাথে ৩ সেকেন্ড চেপে ধরে রাখুন।" to
                                    "Hold your remote within 20cm of the TV, press and hold Home and Back buttons together for 3 seconds."
                                }
                                device.name.contains("Samsung", ignoreCase = true) -> {
                                    "রিমোটের 'আগের পেজ' (Back) এবং 'প্লে/পজ' (Play/Pause) বাটন দুটি একসাথে ৩ সেকেন্ড চেপে ধরে রাখুন।" to
                                    "Press and hold Back and Play/Pause keys together on your remote for 3 seconds."
                                }
                                device.name.contains("LG", ignoreCase = true) -> {
                                    "রিমোটের 'ব্যাক' (Back) এবং 'হোম' (Home) বোতাম দুটি একসাথে ৫ সেকেন্ডের জন্য চেপে ধরে রাখুন।" to
                                    "Hold down Back + Home buttons on your LG Magic Remote for 5 seconds."
                                }
                                device.name.contains("Sony", ignoreCase = true) || device.name.contains("BRAVIA", ignoreCase = true) -> {
                                    "রিমোটের 'ভলিউম কমানোর (-)' এবং 'মাঝের ওকে (OK)' বোতাম দুটি একসাথে ৫ সেকেন্ডের বেশি ধরে রাখুন।" to
                                    "Press and hold Volume Down (-) and central OK buttons together for 5 seconds."
                                }
                                else -> {
                                    "টিভির ব্লুটুথ সিগন্যাল সচল করতে রিমোটের 'হোম' (Home) অথবা 'ব্যাক' (Back) বাটনটি ৫-১০ সেকেন্ড ধরে থাকুন।" to
                                    "Press and hold Home or Back button on your remote for 5-10 seconds to make TV discoverable."
                                }
                            }
                            
                            Text(
                                text = if (isBengali) guideBengali else guideEnglish,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    if (isPairingInProgress) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF00A6FB))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isBengali) "পেয়ার করা হচ্ছে..." else "Pairing in progress...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.proceedWithPairingAndConnection() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6FB)),
                    enabled = !isPairingInProgress
                ) {
                    Text(text = if (isBengali) "ফেয়ার করুন" else "Confirm Pair", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.cancelPairing() },
                    enabled = !isPairingInProgress
                ) {
                    Text(text = if (isBengali) "বাতিল" else "Cancel")
                }
            }
        )
    }

    if (deviceToDelete != null) {
        AlertDialog(
            onDismissRequest = { deviceToDelete = null },
            title = {
                Text(
                    text = if (isBengali) "ডিভাইস ডিলিট করুন" else "Delete Device",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isBengali) 
                        "আপনি কি সত্যিই '${deviceToDelete}' কে সম্প্রতি সংযুক্ত ডিভাইসের তালিকা থেকে মুছে ফেলতে চান?"
                        else "Are you sure you want to permanently delete '${deviceToDelete}' from previously connected history?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeBluetoothFromHistory(deviceToDelete!!)
                        deviceToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(text = if (isBengali) "ডিলিট করুন" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deviceToDelete = null }) {
                    Text(text = if (isBengali) "বাতিল" else "Cancel")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("bluetooth_remote_container")
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // --- TOP HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = if (isBengali) "ব্লুটুথ স্মার্ট রিমোট" else "Bluetooth Smart Remote",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp
                )
            )

            // Bluetooth Status light
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isConnected) Color(0xFF00A6FB).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                    .border(1.dp, if (isConnected) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = "Bluetooth Status",
                    tint = if (isConnected) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- BLUETOOTH PAIRING & SCANNING SECTION (WHEN NOT CONNECTED) ---
        if (!isConnected) {
            if (!isBluetoothHardwareEnabled) {
                // Automatic Bluetooth Activation Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                                    .border(2.dp, MaterialTheme.colorScheme.error, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bluetooth,
                                    contentDescription = "Bluetooth deactivated",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(46.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = if (isBengali) "ব্লুটুথ সচল করা নেই" else "Bluetooth is Switched Off",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (isBengali) "টিভির সাথে সংযোগ করার পূর্বে আপনার ডিভাইসের ব্লুটুথ অন করতে হবে। এটি সয়ংক্রিয়ভাবে অন করতে নিচের বোতামে চাপুন।" else "Bluetooth radio is disabled on your mobile device. Click below to automatically activate the antenna for nearby scans.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = { viewModel.enableBluetoothDevice() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6FB)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Default.Bluetooth, "Activate Bluetooth", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBengali) "ব্লুটুথ চালু করুন" else "AUTOMATICALLY ENABLE BLUETOOTH",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Visual Bluetooth pairing graphic
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00A6FB).copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BluetoothConnected,
                                    contentDescription = "BT link icon",
                                    tint = Color(0xFF00A6FB),
                                    modifier = Modifier.size(48.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = if (isBengali) "ব্লুটুথ সংযোগ করুন" else "Bluetooth Device Pairing",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isBengali) "আপনার মোবাইল এবং স্মার্ট টিভির ব্লুটুথ ব্যবহার করে নিরাপদে সংযুক্ত হোন।" 
                                       else "Link your Android mobile's Bluetooth with the smart television receiver module.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Scan Bluetooth Button
                            Button(
                                onClick = { viewModel.startBtRemoteScanning() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A6FB)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isScanning) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = if (isBengali) "ডিভাইস খোঁজা হচ্ছে..." else "Scanning nearby...", fontWeight = FontWeight.Bold, color = Color.White)
                                } else {
                                    Icon(Icons.Default.Refresh, "Scan", tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = if (isBengali) "টিভির ব্লুটুথ স্ক্যান করুন" else "Scan television BT signal", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            // Scanned Devices List (Differentiating Paired vs Unpaired)
                            if (scannedDevices.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = if (isBengali) "সংযুক্ত করার উপযোগী ডিভাইসসমূহ:" else "Available Bluetooth Screens:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.align(Alignment.Start)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                scannedDevices.forEach { dev ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                                            .clickable { viewModel.selectBtDeviceForConnection(dev) }
                                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(
                                                imageVector = Icons.Default.Tv,
                                                contentDescription = "Bluetooth TV",
                                                tint = Color(0xFF00A6FB),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = dev.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = dev.address,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                                )
                                            }
                                        }
                                        
                                        // Badge indicating Paired or Unpaired state
                                        SuggestionChip(
                                            onClick = { viewModel.selectBtDeviceForConnection(dev) },
                                            label = {
                                                Text(
                                                    text = if (dev.isBonded) {
                                                        if (isBengali) "সংযুক্ত" else "Paired"
                                                    } else {
                                                        if (isBengali) "নতুন" else "Pair Needed"
                                                    },
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (dev.isBonded) Color(0xFF2EC4B6) else Color(0xFFE50914)
                                                )
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, if (dev.isBonded) Color(0xFF2EC4B6).copy(alpha = 0.4f) else Color(0xFFE50914).copy(alpha = 0.4f)),
                                            modifier = Modifier.height(24.dp)
                                        )
                                    }
                                }
                            }

                            // Connection History list
                            if (btConnectionHistory.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = if (isBengali) "পূর্বে সংযুক্ত ডিভাইসসমূহ:" else "Previously Connected Devices:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary),
                                    modifier = Modifier.align(Alignment.Start)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                btConnectionHistory.forEach { devName ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                                            .clickable { viewModel.connectBluetoothDevice(devName) }
                                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.BluetoothConnected,
                                                contentDescription = "Bluetooth History Dev",
                                                tint = Color(0xFF00A6FB),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = devName,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Close, contentDescription = null) /*
                                            contentDescription = "Connect",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)*/; Box { IconButton(onClick = { activeDropdownDevice = devName }, modifier = Modifier.size(24.dp)) { Icon(imageVector = Icons.Default.Close, contentDescription = "Remove device menu button", tint = Color.Gray, modifier = Modifier.size(14.dp)) }; DropdownMenu(expanded = activeDropdownDevice == devName, onDismissRequest = { activeDropdownDevice = null }) { DropdownMenuItem(text = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete device icon", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(text = if (isBengali) "ডিলিট করুন" else "Delete Device", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) } }, onClick = { activeDropdownDevice = null; deviceToDelete = devName }) } }; println(
                                        )
                                    }
                                }
                            }

                            // --- TV Bluetooth Brand Pairing Key Guides Accordion ---
                            Spacer(modifier = Modifier.height(20.dp))
                            Divider(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (isBengali) "টিভি ব্র্যান্ড ওয়াইজ পেয়ারিং বোতাম কম্বো" else "TV Brand Specific Pairing Guide",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isBengali) "যদি স্ক্যান লিস্টে আপনার নাম না আসে, তবে স্মার্ট টিভির মূল রিমোট থেকে নিচের বোতামটি একসাথে চেপে ধরে সচল করুন:" else "If your TV doesn't appear in the scan, hold the physical remote keys specified below to enable discovery:",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)),
                                modifier = Modifier.align(Alignment.Start)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            val tvBrands = listOf(
                                Triple("Xiaomi / Mi TV / Redmi", "Home + Back", if (isBengali) "টিভির ২০ সেন্টিমিটারের মধ্যে মূল রিমোটের হোম এবং ব্যাক বাটন ৩ সেকেন্ড চেপে রাখুন।" else "Press and hold Home + Back keys together within 20cm of the TV."),
                                Triple("Samsung Smart QLED TV", "Return + Play", if (isBengali) "রিমোটের রিটার্ন এবং প্লে/পজ বাটন একসাথে ৩ সেকেন্ডের জন্য চেপে ধরে রাখুন।" else "Hold Return and Play/Pause buttons together for 3 seconds."),
                                Triple("Sony Bravia / Android TV", "Vol(-) + OK", if (isBengali) "রিমোটের ভলিউম কমানোর বাটন (-) এবং ওকে (OK) একসাথে ৫ সেকেন্ড চাপুন।" else "Press Volume Down (-) and OK buttons together for 5 seconds."),
                                Triple("LG webOS Smart TV", "Back + Home", if (isBengali) "রিমোটের ব্যাক এবং হোম বোতাম একসাথে ৫ সেকেন্ড এলইডি ফ্ল্যাশ করা পর্যন্ত চাপুন।" else "Hold Back and Home buttons together for 5 seconds until lights flash.")
                            )

                            tvBrands.forEach { (brandName, shortcutKeys, guideText) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF00A6FB).copy(alpha = 0.12f))
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = shortcutKeys,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = Color(0xFF00A6FB)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = brandName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = guideText,
                                                fontSize = 10.sp,
                                                lineHeight = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // --- BLUETOOTH TACTILE REMOTE DECK (WHEN CONNECTED - FULLY ONE SCREEN NO SCROLL) ---
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Device connection details row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Bluetooth,
                            contentDescription = "Connected indicator",
                            tint = Color(0xFF00A6FB),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBengali) "সংযুক্ত: $connectedDeviceName" else "Receiver: $connectedDeviceName",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        )
                    }

                    Text(
                        text = if (isBengali) "ডিসকানেক্ট" else "Disconnect",
                        color = Color(0xFFEF476F),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable { viewModel.disconnectBluetooth() }
                            .padding(4.dp)
                    )
                }

                // --- TACTILE POWER & SOURCE PANEL ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Source toggle launcher key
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
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Source code launcher",
                                tint = Color(0xFFD4AF37),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentSource,
                                color = MaterialTheme.colorScheme.onSurface,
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
                            .background(if (powerOn) Color(0xFF00A6FB).copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            .border(1.dp, if (powerOn) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Power button toggler",
                            tint = if (powerOn) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Channel monitor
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

                Spacer(modifier = Modifier.height(4.dp))

                // --- SMART SHORTCUT CIRCLE BUTTONS ROW (YOUTUBE, NETFLIX, BROWSER, PRIME VIDEO) ---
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
                            .clickable { viewModel.logAction("LAUNCH_YOUTUBE", connectedDeviceName) }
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
                            .clickable { viewModel.logAction("LAUNCH_NETFLIX", connectedDeviceName) }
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
                            .clickable { viewModel.logAction("LAUNCH_BROWSER", connectedDeviceName) }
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
                            .clickable { viewModel.logAction("LAUNCH_PRIME_VIDEO", connectedDeviceName) }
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
                                .testTag("bt_dpad_center_ok"),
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
                        BtIconDirectionKeyMini(
                            icon = Icons.Default.KeyboardArrowUp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp),
                            onClick = { viewModel.updateTouchpadCursor(0f, -40f) },
                            tag = "bt_dpad_up"
                        )

                        // DOWN Direction Key
                        BtIconDirectionKeyMini(
                            icon = Icons.Default.KeyboardArrowDown,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp),
                            onClick = { viewModel.updateTouchpadCursor(0f, 40f) },
                            tag = "bt_dpad_down"
                        )

                        // LEFT Direction Key
                        BtIconDirectionKeyMini(
                            icon = Icons.Default.KeyboardArrowLeft,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 4.dp),
                            onClick = { viewModel.updateTouchpadCursor(-40f, 0f) },
                            tag = "bt_dpad_left"
                        )

                        // RIGHT Direction Key
                        BtIconDirectionKeyMini(
                            icon = Icons.Default.KeyboardArrowRight,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp),
                            onClick = { viewModel.updateTouchpadCursor(40f, 0f) },
                            tag = "bt_dpad_right"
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
                    BtCircleFunctionButtonMini(icon = if (muted) Icons.Default.Close else Icons.Default.VolumeMute, label = "Mute", onClick = { viewModel.toggleMute() })
                    BtCircleFunctionButtonMini(icon = Icons.Default.Home, label = "Home", onClick = { viewModel.logAction("BT_HOME", connectedDeviceName) })
                    BtCircleFunctionButtonMini(icon = Icons.Default.ArrowBack, label = "Back", onClick = { viewModel.logAction("BT_BACK", connectedDeviceName) })
                    BtCircleFunctionButtonMini(icon = Icons.Default.List, label = "Menu", onClick = { viewModel.logAction("BT_MENU", connectedDeviceName) })
                    BtCircleFunctionButtonMini(icon = Icons.Default.Refresh, label = "Source", onClick = { viewModel.changeSource() })
                }
            }
        }
    }
}

@Composable
private fun BtIconDirectionKeyMini(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    tag: String
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(34.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun BtCircleFunctionButtonMini(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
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
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}
