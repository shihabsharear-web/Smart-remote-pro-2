package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.RemoteViewModel

@Composable
fun IRRemoteScreen(
    viewModel: RemoteViewModel,
    onBack: () -> Unit,
    onNavigateToFullScreenRemote: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    val checkResult by viewModel.irCompatibilityCheckResult.collectAsState()
    val brandSelected by viewModel.irBrandSelected.collectAsState()
    val categorySelected by viewModel.irCategorySelected.collectAsState()

    val irProtocolSelected by viewModel.irProtocolSelected.collectAsState()
    val irTestStatus by viewModel.irTestStatus.collectAsState()
    val irTestLogs by viewModel.irTestLogs.collectAsState()

    var showBrandSelector by remember { mutableStateOf(false) }
    var signalFlashActive by remember { mutableStateOf(false) }
    var customRemoteName by remember { mutableStateOf("") }

    val isLight = MaterialTheme.colorScheme.background.red > 0.5f

    val bangladeshiBrands = listOf("Walton", "Singer", "Vision", "Jamuna", "Minister", "MyOne", "Eco+", "Konka", "Transtec", "Rangs")
    val internationalBrands = listOf("Sony", "Samsung", "LG", "TCL", "Panasonic", "Xiaomi", "Sharp", "Haier", "General", "Carrier", "Daikin", "Epson", "Dyson", "Toshiba", "Philips")
    val categories = listOf("TV", "AC", "Fan", "Projector", "DVD", "STB")
    val protocols = listOf(
        "NEC Protocol API",
        "Samsung Hex Protocol",
        "Sony SIRC Pulse Protocol",
        "RC5/RC6 Standard API",
        "Panasonic Burst API",
        "Sharp Raw Hex protocol"
    )

    // Set custom remote name default whenever brand or category changes
    LaunchedEffect(brandSelected, categorySelected) {
        customRemoteName = if (isBengali) "${brandSelected} ${categorySelected} রিমোট" else "$brandSelected $categorySelected Remote"
    }

    // Coroutine effect to flash the IR blast indicator
    LaunchedEffect(signalFlashActive) {
        if (signalFlashActive) {
            kotlinx.coroutines.delay(200)
            signalFlashActive = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("ir_remote_container")
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // --- HEADER BAR ---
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
                    contentDescription = "Navigate back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = if (isBengali) "আইআর ইউনিভার্সাল রিমোট" else "Universal IR Remote",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            // IR Blasting Flash signal indicator
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (signalFlashActive) Color(0xFFFFD700) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "IR blast flash",
                    tint = if (signalFlashActive) Color.Black else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Large list of items inside scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // --- HARDWARE VERIFIER DIAGNOSTIC BANNER (MINI ROW) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isLight) Color(0xFFE8F6EE) else Color(0xFF0F1A0F))
                    .border(1.dp, if (isLight) Color(0xFF8CD8B2) else Color(0xFF1B4D24), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "IR Active",
                    tint = Color(0xFF06D6A0),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = if (isBengali) "আইআর ব্লাস্টার সক্রিয় আছে" else "Internal IR Blaster Active",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF06D6A0)
                        )
                    )
                }
            }

            // --- COMPATIBILITY CONFIGURATION CARD ---
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Selector Row trigger layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBengali) "নির্বাচিত রিমোট টার্গেট" else "Selected Target Brand & API",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                            Text(
                                text = "$brandSelected • $categorySelected",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "API Protocol: $irProtocolSelected",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = { showBrandSelector = !showBrandSelector },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (showBrandSelector) (if (isBengali) "বন্ধ করুন" else "Hide Options") else (if (isBengali) "ডিভাইস ব্যাংক" else "Device Database"),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Interactive Expandable selection grid
                    AnimatedVisibility(visible = showBrandSelector) {
                        Column(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // 1. SELECT DEVICE CATEGORY
                            Column {
                                Text(
                                    text = if (isBengali) "১. ডিভাইস ক্যাটাগরি নির্বাচন করুন:" else "1. Choose Device Category:",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    categories.forEach { cat ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (categorySelected == cat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                                .clickable { viewModel.setIRBrandAndCategory(brandSelected, cat) }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = cat,
                                                color = if (categorySelected == cat) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. CHOOSE IR TRANSMISSION API PROTOCOL
                            Column {
                                Text(
                                    text = if (isBengali) "২. আইআর এ পি আই প্রোটোকল নির্বাচন:" else "2. Choose IR Transmission API / Protocol:",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isBengali) "*একেক ব্র্যান্ডের টিভির জন্য একেক এপিআই কার্যকরী হয়" else "*Different manufacturers require specific digital API protocols",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(modifier = Modifier.height(100.dp)) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(protocols) { pcol ->
                                            val active = irProtocolSelected == pcol
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (active) MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                    .border(1.dp, if (active) MaterialTheme.colorScheme.secondary else Color.Transparent, RoundedCornerShape(8.dp))
                                                    .clickable { viewModel.setIRProtocol(pcol) }
                                                    .padding(vertical = 8.dp, horizontal = 10.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Info,
                                                        contentDescription = "protocol indicator",
                                                        tint = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = pcol,
                                                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 3a. BANGLADESHI BRANDS (CODE BANKS)
                            Column {
                                Text(
                                    text = if (isBengali) "৩. দেশীয় জনপ্রিয় ব্র্যান্ড (কোড ব্যাংক) নির্বাচন করুন:" else "3. Choose Bangladeshi Brand (Local Code Database):",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(modifier = Modifier.height(100.dp)) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(3),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(bangladeshiBrands) { brand ->
                                            val active = brandSelected == brand
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                    .border(
                                                        1.dp,
                                                        if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        viewModel.testIRBrandCompatibility(brand, categorySelected)
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = "local Bangladeshi brand indicator icon",
                                                        tint = if (active) Color(0xFFFFB703) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = brand,
                                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 3b. INTERNATIONAL BRANDS
                            Column {
                                Text(
                                    text = if (isBengali) "৪. আন্তর্জাতিক ব্র্যান্ড নির্বাচন করুন:" else "4. Choose International Brand:",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(modifier = Modifier.height(120.dp)) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(3),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(internationalBrands) { brand ->
                                            val active = brandSelected == brand
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                    .border(
                                                        1.dp,
                                                        if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        viewModel.testIRBrandCompatibility(brand, categorySelected)
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = brand,
                                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom general feedback check result
                    checkResult?.let { result ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isLight) Color(0xFFFFFDF0) else Color(0xFF2C2412))
                                .border(1.dp, if (isLight) Color(0xFFF0C850) else Color(0xFFD4AF37).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = "Active compatibility signal logo", tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = result, color = if (isLight) Color(0xFF8B7000) else Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // --- GORGEOUS DYNAMIC API TEST SHIELD PANEL ---
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (irTestStatus) {
                        "PASSED" -> if (isLight) Color(0xFFE8F5E9) else Color(0xFF0F1B10)
                        "FAILED" -> if (isLight) Color(0xFFFFEBEE) else Color(0xFF261012)
                        "TESTING" -> if (isLight) Color(0xFFE3F2FD) else Color(0xFF0A1B28)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                ),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    when (irTestStatus) {
                        "PASSED" -> Color(0xFF2E7D32)
                        "FAILED" -> Color(0xFFC62828)
                        "TESTING" -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (irTestStatus) {
                                "PASSED" -> Icons.Default.CheckCircle
                                "FAILED" -> Icons.Default.Warning
                                "TESTING" -> Icons.Default.Build
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = "IR Test Shield",
                            tint = when (irTestStatus) {
                                "PASSED" -> Color(0xFF4CAF50)
                                "FAILED" -> Color(0xFFF44336)
                                "TESTING" -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBengali) "এপিআই সিগন্যাল টেস্টিং গ্রাউন্ড" else "IR Transmission API Test Ground",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isBengali)
                            "রিমোটটি সেভ করার আগে অবশ্যই আইআর সিগন্যাল টেস্ট করা আবশ্যক। একেক ডিভাইসের এপিআই আলাদা হওয়ায় সিগন্যালটি যাচাই করতে হবে।"
                        else
                            "To ensure compatibility, you must successfully test the IR payload transmission configuration before storing this remote.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // UNTESTED/FAILED Control button
                    if (irTestStatus == "UNTESTED" || irTestStatus == "FAILED") {
                        Button(
                            onClick = {
                                signalFlashActive = true
                                viewModel.startIRTest()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Flash Test and Blast Signal")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBengali) "⚡ টেস্ট সিগন্যাল পাঠান (${irProtocolSelected})" else "⚡ Send & Test Payload (${irProtocolSelected})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // TESTING logs view
                    if (irTestStatus == "TESTING" || irTestLogs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Real-time terminal styling console
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E1E1E))
                                .border(1.dp, Color(0xFF444444), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                irTestLogs.forEach { log ->
                                    Text(
                                        text = log,
                                        color = if (log.startsWith("[Error]")) Color(0xFFEF476F)
                                        else if (log.startsWith("[System]")) Color(0xFF06D6A0)
                                        else if (log.startsWith("[HEX Payload]")) Color(0xFFFFD700)
                                        else if (log.startsWith("[API-Transmitter]")) Color(0xFF00A6FB)
                                        else Color.LightGray,
                                        fontSize = 11.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                                if (irTestStatus == "TESTING") {
                                    Text(
                                        text = "📡 BLASTING INFRARED SIGNALS... PLEASE WAIT...",
                                        color = Color(0xFFFFD700),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    LinearProgressIndicator(
                                        color = Color(0xFF00A6FB),
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Verification Response Pending Prompt
                    if (irTestStatus == "RESPONSE_PENDING") {
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isBengali) "আপনার টিভি বা ডিভাইসটি কি সাড়া দিয়েছে?" else "Did your television/device successfully turn ON or respond?",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // NO FAIL
                                Button(
                                    onClick = { viewModel.setIRTestResult(false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF476F)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Test Failed", tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = if (isBengali) "না, কাজ করেনি" else "No, Fail", color = Color.White)
                                }

                                // YES PASS
                                Button(
                                    onClick = { viewModel.setIRTestResult(true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06D6A0)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = "Test Succeeded", tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = if (isBengali) "হ্যাঁ, করেছে!" else "Yes, Succeeded", color = Color.White)
                                }
                            }
                        }
                    }

                    // Success Store Control unlocked
                    if (irTestStatus == "PASSED") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF4CAF50).copy(alpha = 0.15f))
                                .border(1.dp, Color(0xFF4CAF50), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isBengali) "🎉 অভিনন্দন! টেস্ট পাস হয়েছে। রিমোটটির নাম সেট করে সংরক্ষণ করুন।" else "🎉 Success! Test Passed. Give a name and save your custom layout below.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isLight) Color(0xFF2E7D32) else Color(0xFF81C784)
                            )

                            // Name TextField
                            OutlinedTextField(
                                value = customRemoteName,
                                onValueChange = { customRemoteName = it },
                                label = { Text(text = if (isBengali) "রিমোটের নাম" else "Custom Remote Name") },
                                textStyle = MaterialTheme.typography.bodyMedium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF4CAF50),
                                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // SAVE ACTION BUTTON UNLOCKED!
                            Button(
                                onClick = {
                                    viewModel.addNewDevice(
                                        name = customRemoteName.ifBlank { "IR: $brandSelected" },
                                        type = "IR",
                                        brand = brandSelected,
                                        ip = null
                                    )
                                    viewModel.resetIRTestStatus()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.FavoriteBorder, contentDescription = "save", tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBengali) "💾 রিমোট লাইব্রেরিতে সেভ করুন" else "💾 Save Custom Remote to Database",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Failed Retry Option
                    if (irTestStatus == "FAILED") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    showBrandSelector = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isBengali) "এপিআই / কোড ব্যাংক পরিবর্তন" else "Change API / Code Bank",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = { viewModel.startIRTest() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isBengali) "পুনরায় টেস্ট করুন" else "Retry Test Signal",
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // --- FULL SCREEN REMOTE OPTION CARD ---
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onNavigateToFullScreenRemote() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AspectRatio,
                                contentDescription = "Full Screen Remote Option",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = if (isBengali) "রিমোট ফুল স্ক্রিন করুন" else "Full Screen Remote Mode",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (isBengali) "সব বাটন সহ একটি পূর্ণাঙ্গ রিমোট লেআউট খুলুন।" else "Access all standard keys in a realistic remote control design.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Open full screen",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- UNIVERSAL TACTILE CONTROLS PANEL (COMPACT DECK) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isBengali) "Tactile কন্ট্রোল প্যাড (টেস্ট সংকেত)" else "Tactile Control Pad (Test Signals)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: VOL & Mute
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                            .padding(vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("vol_up") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, "vol +", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "VOL", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                        IconButton(
                            onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("vol_down") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Delete, "vol -", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // MUTE key
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable { signalFlashActive = true; viewModel.handleCustomIRButton("mute") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, "Mute", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(14.dp))
                        }
                    }

                    // Middle Column: Power & Media Players
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Power red metallic key
                        IconButton(
                            onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("power") },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isLight) Color(0xFFFFEBEE) else Color(0xFF250A0F))
                                .border(2.dp, Color(0xFFEF476F), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Power",
                                tint = Color(0xFFEF476F),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Compact Media Player Panel
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("skip_prev") }, modifier = Modifier.size(28.dp)) {
                                Icon(imageVector = Icons.Default.KeyboardArrowLeft, contentDescription = "Prev", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("play_pause") },
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("skip_next") }, modifier = Modifier.size(28.dp)) {
                                Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Next", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Right Column: CH & HDMI
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                            .padding(vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("ch_up") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, "ch +", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "CH", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                        IconButton(
                            onClick = { signalFlashActive = true; viewModel.handleCustomIRButton("ch_down") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, "ch -", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // HDMI key
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .clickable { signalFlashActive = true; viewModel.handleCustomIRButton("input") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Share, "HDMI", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun IRGridActionRow(
    label1: String, icon1: ImageVector, onClick1: () -> Unit,
    label2: String, icon2: ImageVector, onClick2: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Option 1
        Box(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .clickable { onClick1() },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon1, contentDescription = label1, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = label1, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // Option 2
        Box(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .clickable { onClick2() },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon2, contentDescription = label2, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = label2, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}
