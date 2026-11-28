package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DarkColorScheme = darkColorScheme(
    primary = EngineeringBlueLight,
    onPrimary = Color.White,
    primaryContainer = WorkshopSlate800,
    onPrimaryContainer = EngineeringBlueContainer,
    secondary = GradeAGreen,
    onSecondary = Color.White,
    tertiary = GradeBYellow,
    background = WorkshopSlate900,
    surface = WorkshopSlate800,
    onBackground = WorkshopSlate100,
    onSurface = WorkshopSlate100,
    surfaceVariant = WorkshopSlate700,
    onSurfaceVariant = WorkshopSlate100
)

private val LightColorScheme = lightColorScheme(
    primary = EngineeringBlue,
    onPrimary = Color.White,
    primaryContainer = EngineeringBlueContainer,
    onPrimaryContainer = WorkshopSlate900,
    secondary = GradeAGreen,
    onSecondary = Color.White,
    tertiary = GradeBYellow,
    background = WorkshopSlate50,
    surface = Color.White,
    onBackground = WorkshopSlate900,
    onSurface = WorkshopSlate900,
    surfaceVariant = WorkshopSlate100,
    onSurfaceVariant = WorkshopSlate700
)

@Composable
fun TheRightAdhesiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our curated engineering palette for brand consistency
    forceRtl: Boolean = true, // Arabic RTL is default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (forceRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
