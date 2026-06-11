package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.viewmodel.RemoteViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: RemoteViewModel,
    onSplashComplete: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()

    var startAnimation by remember { mutableStateOf(false) }
    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1.1f else 0.8f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logo_scale"
    )
    val opacityAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 1500),
        label = "logo_fade"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2500)
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("splash_screen_container"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle blue radial background glow
        Box(
            modifier = Modifier
                .size(450.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00A6FB).copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(scaleAnim)
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF101010))
                    .border(
                        2.dp,
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00A6FB), Color(0xFFD4AF37))
                        ),
                        RoundedCornerShape(32.dp)
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                // Foreground Image loading from our generated smart_remote_icon asset
                Image(
                    painter = painterResource(id = R.drawable.smart_remote_icon),
                    contentDescription = "Smart Remote Pro Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = if (isBengali) "স্মার্ট রিমোট প্রো" else "Smart Remote Pro",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("splash_app_title")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isBengali) "প্রিমিয়াম হোম ও টিভি কন্ট্রোল" else "UNIVERSAL ELITE CONTROLLER",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD4AF37),
                    letterSpacing = 3.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    viewModel: RemoteViewModel,
    onOnboardingComplete: () -> Unit
) {
    val isBengali by viewModel.isBengali.collectAsState()
    var currentStep by remember { mutableStateOf(0) }

    val steps = listOf(
        OnboardingStepData(
            titleEn = "Welcome to Luxury Command",
            titleBn = "অভিজাত নিয়ন্ত্রক স্বাগতম",
            descEn = "Control your entire house and smart entertainment system with gorgeous AMOLED interfaces.",
            descBn = "একটি সুন্দর অ্যামোলেড ইন্টারফেসের অভিজ্ঞতা নিন যাতে আপনার পুরো ঘরের স্মার্ট বিনোদন নিয়ন্ত্রণ করা যায়।",
            icon = Icons.Default.Settings
        ),
        OnboardingStepData(
            titleEn = "Wi-Fi TV Controller",
            titleBn = "ওয়াই-ফাই স্মার্ট রিমোট",
            descEn = "Seamless local discoverer for Android TV, Google TV, Fire TV, and top connected media devices.",
            descBn = "অ্যান্ড্রয়েড টিভি, গুগল টিভি, এবং স্মার্ট মিডিয়ার নিরবচ্ছিন্ন অটো সংযোগ ও ওয়াই-ফাই সংকেত প্রেরণ।",
            icon = Icons.Default.Share
        ),
        OnboardingStepData(
            titleEn = "IR Universal Blaster",
            titleBn = "আইআর ব্ল্যাস্টার সমর্থন",
            descEn = "Simulate native infrared blaster and download smart brand codes for legacy television, AC, and fans.",
            descBn = "শত শত টিভি ও এসি ব্র্যান্ডের সিগন্যাল কি-কোড সেটআপ করুন রিমোটে ওয়ান-ট্যাপে।",
            icon = Icons.Default.Refresh
        ),
        OnboardingStepData(
            titleEn = "AI Smart Butler",
            titleBn = "ইনটেলিজেন্ট এআই অ্যাসিস্ট্যান্ট",
            descEn = "Control TV volume, load channels, and switch apps using voice commands powered by Google Gemini AI.",
            descBn = "গুগল জেমিনি এআই চালিত ভয়েস কমান্ডে টিভির ক্ষমতা, ভলিউম, এবং ইনপুট সোর্স পরিবর্তন করুন।",
            icon = Icons.Default.Star
        ),
        OnboardingStepData(
            titleEn = "Casting Center",
            titleBn = "আল্ট্রা স্ক্রিন কাস্টিং",
            descEn = "Cast high resolution galleries, offline videos, audios, and documents instantly onto active screens.",
            descBn = "পিকচার গ্যালারি, অফলাইন অডিও ট্র্যাক, এবং গুরুত্বপূর্ণ ফাইল এক ক্লিকে টিভিতে কাস্ট এবং মিররিং।",
            icon = Icons.Default.PlayArrow
        ),
        OnboardingStepData(
            titleEn = "Privacy & Authorization",
            titleBn = "অ্যাপ লক ও পূর্ণ নিরাপত্তা",
            descEn = "Enable trusted fingerprint scanning, app locker protection, and automatic sleep shutdown triggers.",
            descBn = "নিরাপদ বায়োমেট্রিক ও পিন সুরক্ষা সক্রিয় করার মাধ্যমে চাইল্ড লক নিশ্চিত করুন।",
            icon = Icons.Default.Lock
        )
    )

    val step = steps[currentStep]

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skip Button
                if (currentStep < steps.size - 1) {
                    Text(
                        text = viewModel.getLocalString("skip"),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .clickable { onOnboardingComplete() }
                            .padding(8.dp)
                            .testTag("onboarding_skip_button")
                    )
                } else {
                    Spacer(modifier = Modifier.width(50.dp))
                }

                // Page Indicator Dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .size(if (index == currentStep) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (index == currentStep) Color(0xFF00A6FB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                        )
                    }
                }

                // Next / Finish Button
                Button(
                    onClick = {
                        if (currentStep < steps.size - 1) {
                            currentStep++
                        } else {
                            onOnboardingComplete()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentStep == steps.size - 1) Color(0xFFD4AF37) else Color(0xFF00A6FB)
                    ),
                    modifier = Modifier.testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (currentStep == steps.size - 1) viewModel.getLocalString("get_started") else viewModel.getLocalString("next"),
                        color = if (currentStep == steps.size - 1) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (currentStep < steps.size - 1) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next icon",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Language Switcher in Onboarding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = { viewModel.toggleLanguage() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), CircleShape)
                ) {
                    Text(
                        text = if (isBengali) "EN" else "বাং",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Icon Showcase (Glow Circle)
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        2.dp,
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00A6FB).copy(alpha = 0.8f), Color(0xFFD4AF37).copy(alpha = 0.8f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Accent circular glow
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF00A6FB).copy(alpha = 0.15f), Color.Transparent)
                            )
                        )
                )
                Icon(
                    imageVector = step.icon,
                    contentDescription = "Onboarding icon illustration",
                    tint = if (currentStep % 2 == 0) Color(0xFF00A6FB) else Color(0xFFD4AF37),
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Card details
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBengali) step.titleBn else step.titleEn,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isBengali) step.descBn else step.descEn,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 22.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1.2f))
        }
    }
}

data class OnboardingStepData(
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val icon: ImageVector
)
