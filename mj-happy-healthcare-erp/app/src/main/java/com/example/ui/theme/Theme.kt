package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),                  // Clean Teal Blue for dark accessibility
    onPrimary = Color(0xFF0F172A),
    secondary = SlateGray,
    background = Color(0xFF020617),               // Absolute Dark Slate
    surface = SterileSlateDark,                   // Dominant layout background
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E293B),
    outline = SlateGray
)

private val LightColorScheme = lightColorScheme(
    primary = CorporateBlue,                      // Deep Corporate Blue (#0284C7)
    onPrimary = Color.White,
    secondary = SlateGray,                        // Sterile Slate text (#64748b)
    background = SurfaceSlateLight,               // Canvas background (#F8FAFC)
    surface = Color.White,
    onBackground = SterileSlateDark,              // Sterile Slate titles (#0f172a)
    onSurface = SterileSlateDark,
    surfaceVariant = CorporateBlueLight,
    outline = SurfaceSlateBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We force custom color mappings specifically tailored to healthcare aesthetics,
    // avoiding standard system dynamic colors that break hospital branding limits.
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
