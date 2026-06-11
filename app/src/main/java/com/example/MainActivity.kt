package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.BorderStroke
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.data.db.RemoteDatabase
import com.example.data.repository.RemoteRepository
import com.example.ui.screens.*
import com.example.ui.theme.SmartRemoteTheme
import com.example.ui.viewmodel.RemoteViewModel
import com.example.ui.viewmodel.RemoteViewModelFactory

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        var grantedCount = 0
        permissions.forEach { (_, isGranted) ->
            if (isGranted) grantedCount++
        }
        if (grantedCount > 0) {
            Toast.makeText(this, "Hardware & Media systems active", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val permissionsToRequest = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.BLUETOOTH_SCAN,
                android.Manifest.permission.BLUETOOTH_CONNECT,
                android.Manifest.permission.READ_MEDIA_IMAGES,
                android.Manifest.permission.READ_MEDIA_VIDEO
            )
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            arrayOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.BLUETOOTH_SCAN,
                android.Manifest.permission.BLUETOOTH_CONNECT,
                android.Manifest.permission.READ_EXTERNAL_STORAGE
            )
        } else {
            arrayOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
        try {
            permissionLauncher.launch(permissionsToRequest)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 1. Setup Data persistence layer
        val database = RemoteDatabase.getDatabase(applicationContext)
        val repository = RemoteRepository(
            deviceDao = database.deviceDao(),
            automationDao = database.automationDao(),
            analyticsDao = database.analyticsDao(),
            securityDao = database.securityDao()
        )

        // 2. Setup ViewModel Provider Factory
        val factory = RemoteViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[RemoteViewModel::class.java]

        setContent {
            val selectedTheme by viewModel.selectedTheme.collectAsState()
            val isUnlocked by viewModel.isUnlocked.collectAsState()
            val lockConfig by viewModel.appLockConfig.collectAsState()

            SmartRemoteTheme(selectedTheme = selectedTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Core application navigation Host
                        MainNavigationGraph(viewModel = viewModel)

                        // 3. Security App PIN Lock Overlay Barrier
                        AnimatedVisibility(
                            visible = !isUnlocked && lockConfig.isAppLockEnabled,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically()
                        ) {
                            SecurePinLockScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainNavigationGraph(viewModel: RemoteViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isBengali by viewModel.isBengali.collectAsState()

    Scaffold(
        bottomBar = {
            val showBottomBar = currentRoute in listOf("dashboard", "wifi_remote", "ir_remote", "bt_remote", "settings")
            if (showBottomBar) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 4.dp)
                        .testTag("compact_bottom_table_nav")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val items = listOf(
                            Triple("dashboard", if (isBengali) "ড্যাশবোর্ড" else "Dashboard", Icons.Default.Home),
                            Triple("wifi_remote", if (isBengali) "ওয়াইফাই" else "Wi-Fi", Icons.Default.Wifi),
                            Triple("bt_remote", if (isBengali) "ব্লুটুথ" else "Bluetooth", Icons.Default.Bluetooth),
                            Triple("ir_remote", if (isBengali) "আইআর" else "IR Remote", Icons.Default.Tv),
                            Triple("settings", if (isBengali) "সেটিংস" else "Settings", Icons.Default.Settings)
                        )

                        items.forEachIndexed { index, (route, label, icon) ->
                            val selected = currentRoute == route
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (currentRoute != route) {
                                            navController.navigate(route) {
                                                popUpTo("dashboard") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    maxLines = 1
                                )
                            }

                            if (index < items.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(1.dp)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = "splash"
            ) {
                composable("splash") {
                    SplashScreen(
                        viewModel = viewModel,
                        onSplashComplete = {
                            val config = viewModel.appLockConfig.value
                            if (config.isAppLockEnabled) {
                                viewModel.lockApp()
                            }
                            navController.navigate("onboarding") {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    )
                }

                composable("onboarding") {
                    OnboardingScreen(
                        viewModel = viewModel,
                        onOnboardingComplete = {
                            navController.navigate("dashboard") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    )
                }

                composable("dashboard") {
                    HomeDashboardScreen(
                        viewModel = viewModel,
                        onNavigateToScans = { navController.navigate("scans") },
                        onNavigateToWiFi = { navController.navigate("wifi_remote") },
                        onNavigateToIR = { navController.navigate("ir_remote") },
                        onNavigateToBluetooth = { navController.navigate("bt_remote") },
                        onNavigateToCast = { navController.navigate("casting") },
                        onNavigateToAI = { navController.navigate("ai_assistant") },
                        onNavigateToDevice = { navController.navigate("device_manager") },
                        onNavigateToAutomation = { navController.navigate("automation") },
                        onNavigateToSettings = { navController.navigate("settings") },
                        onNavigateToPremium = { navController.navigate("premium") },
                        onNavigateToFullScreenRemote = { navController.navigate("full_screen_remote") }
                    )
                }

                composable("scans") {
                    DeviceScanScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("wifi_remote") {
                    WiFiRemoteScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToFullScreenRemote = { navController.navigate("full_screen_remote") }
                    )
                }

                composable("ir_remote") {
                    IRRemoteScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToFullScreenRemote = { navController.navigate("full_screen_remote") }
                    )
                }

                composable("full_screen_remote") {
                    FullScreenRemoteScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("bt_remote") {
                    BluetoothRemoteScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("casting") {
                    CastingScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("ai_assistant") {
                    AIAssistantScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("device_manager") {
                    DeviceManagerScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("automation") {
                    AutomationScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("analytics") {
                    AnalyticsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("security") {
                    SecurityScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToAnalytics = { navController.navigate("analytics") },
                        onNavigateToSecurity = { navController.navigate("security") }
                    )
                }

                composable("premium") {
                    PremiumScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

// SECURE AMOLED BIO PIN LOCK OVERLAY
@Composable
fun SecurePinLockScreen(viewModel: RemoteViewModel) {
    val isBengali by viewModel.isBengali.collectAsState()
    val context = LocalContext.current
    var inputPasscode by remember { mutableStateOf("") }
    var attemptsError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "locked state marker",
            tint = if (attemptsError) Color(0xFFEF476F) else Color(0xFFFFD700),
            modifier = Modifier.size(54.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isBengali) "এলিট লক প্রোটেকশন" else "ELITE LOCK PROTECTION",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Text(
            text = if (isBengali) "অগ্রসর হতে ৪-সংখ্যার সিকিউরিটি পিন লিখুন" else "Enter 4-digit PIN-key to gain access",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Visual passcode circles indicators
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            repeat(4) { idx ->
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                            if (idx < inputPasscode.length) {
                                if (attemptsError) Color(0xFFEF476F) else Color(0xFFFFD700)
                            } else {
                                Color(0xFF1E1E1E)
                            }
                        )
                        .border(
                            1.dp,
                            if (attemptsError) Color(0xFFEF476F) else Color.DarkGray,
                            CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Grid Keypad layout Domes
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("C", "0", "OK")
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            keys.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { digit ->
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F12))
                                .border(1.dp, Color(0xFF1F1F24), CircleShape)
                                .clickable {
                                    attemptsError = false
                                    when (digit) {
                                        "C" -> {
                                            if (inputPasscode.isNotEmpty()) {
                                                inputPasscode = inputPasscode.dropLast(1)
                                            }
                                        }
                                        "OK" -> {
                                            val valid = viewModel.pinUnlock(inputPasscode)
                                            if (!valid) {
                                                attemptsError = true
                                                inputPasscode = ""
                                                Toast.makeText(context, "Incorrect Master PIN. Access Denied.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        else -> {
                                            if (inputPasscode.length < 4) {
                                                inputPasscode += digit
                                            }
                                            // Auto validation on 4 digits entry
                                            if (inputPasscode.length == 4) {
                                                val valid = viewModel.pinUnlock(inputPasscode)
                                                if (!valid) {
                                                    attemptsError = true
                                                    inputPasscode = ""
                                                    Toast.makeText(context, "Incorrect Master PIN. Access Denied.", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit,
                                color = if (digit == "C" || digit == "OK") Color(0xFFFFD700) else Color.White,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
