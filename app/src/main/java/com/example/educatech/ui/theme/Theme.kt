package com.example.educatech.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Sprint 07 — consistência visual.
 * Todas as telas usam as mesmas cores, definidas em um único lugar.
 * Paleta baseada no protótipo do Figma.
 */
object EducaColors {
    val Blue = Color(0xFF2563EB)
    val DarkBlue = Color(0xFF1E40AF)
    val LightBlue = Color(0xFFE5EEFF)
    val Background = Color(0xFFF3F7FF)
    val TextColor = Color(0xFF374151)
    val MutedText = Color(0xFF6B7280)
    val Border = Color(0xFFE5E7EB)

    val SuccessText = Color(0xFF176B3A)
    val SuccessBg = Color(0xFFE1F3E8)
    val ErrorText = Color(0xFFB3261E)
    val ErrorBg = Color(0xFFFDECEA)
    val WarningText = Color(0xFF92400E)
    val WarningBg = Color(0xFFFEF3C7)
}

private val EducaColorScheme = lightColorScheme(
    primary = EducaColors.Blue,
    onPrimary = Color.White,
    secondary = EducaColors.DarkBlue,
    onSecondary = Color.White,
    background = EducaColors.Background,
    surface = Color.White,
    error = EducaColors.ErrorText
)

@Composable
fun EducaTechTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EducaColorScheme,
        content = content
    )
}
