package com.mlbbcounter.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFF8B5CF6),
    onPrimary = Color.White,
    secondary = Color(0xFF38BDF8),
    background = Color(0xFF0C0D12),
    onBackground = Color(0xFFECEDF5),
    surface = Color(0xFF161821),
    onSurface = Color(0xFFECEDF5),
    onSurfaceVariant = Color(0xFFA4A8BC)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, content = content)
