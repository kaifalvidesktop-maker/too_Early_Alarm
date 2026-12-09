package com.tooearly.alarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun TooEarlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, onPrimary = NightTop,
            background = NightTop, onBackground = TextMain,
            surface = NightBottom, onSurface = TextMain,
            error = Danger
        ),
        typography = AppTypography,
        content = content
    )
}
