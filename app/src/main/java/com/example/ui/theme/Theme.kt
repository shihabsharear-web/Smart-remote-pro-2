package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext


// 1. AMOLED Black Theme Scheme
private val AMOLEDColorScheme = darkColorScheme(
    primary = ElectricBlue,
    secondary = CyberBlue,
    tertiary = LuxuryGold,
    background = Color.Black,
    surface = Color(0xFF101010),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A)
)

// 2. Midnight Blue Theme Scheme
private val MidnightColorScheme = darkColorScheme(
    primary = CyberBlue,
    secondary = ElectricBlue,
    tertiary = Color(0xFF8ECAE6),
    background = Color(0xFF040B14),
    surface = Color(0xFF0D182A),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFE2EAFC),
    onSurface = Color(0xFFE2EAFC),
    surfaceVariant = Color(0xFF162744)
)

// 3. Black Gold Theme Scheme
private val BlackGoldColorScheme = darkColorScheme(
    primary = LuxuryGold,
    secondary = PremiumGoldAccent,
    tertiary = Color(0xFF9A7B32),
    background = Color(0xFF0B0B0A),
    surface = Color(0xFF1A1916),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFFFFDF5),
    onSurface = Color(0xFFFFFDF5),
    surfaceVariant = Color(0xFF262420)
)

// 4. Emerald Dark Theme Scheme
private val EmeraldColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    secondary = Color(0xFF2EC4B6),
    tertiary = Color(0xFF80FFDB),
    background = Color(0xFF020A08),
    surface = Color(0xFF0A1A15),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFE6FFF7),
    onSurface = Color(0xFFE6FFF7),
    surfaceVariant = Color(0xFF122A22)
)

// 5. Classic Light Theme Scheme (Optimized Material Light Profile)
private val ClassicLightColorScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    secondary = Color(0xFF00A6FB),
    tertiary = Color(0xFF6B5778),
    background = Color(0xFFF4F6FA),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF111111),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE1E2EC)
)

@Composable
fun SmartRemoteTheme(
    selectedTheme: String = "AMOLED Black", // "AMOLED Black", "Midnight Blue", "Black Gold", "Emerald Dark", "Classic Light", "Dynamic"
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (selectedTheme) {
        "AMOLED Black" -> AMOLEDColorScheme
        "Midnight Blue" -> MidnightColorScheme
        "Black Gold" -> BlackGoldColorScheme
        "Emerald Dark" -> EmeraldColorScheme
        "Classic Light" -> ClassicLightColorScheme
        "Dynamic" -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                AMOLEDColorScheme
            }
        }
        else -> AMOLEDColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

