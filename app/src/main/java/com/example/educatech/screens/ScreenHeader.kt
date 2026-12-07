package com.example.educatech.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Cabeçalho colorido com botão de voltar, usado nas telas de cursos (Sprint 07).
 * Reaproveitar o mesmo componente mantém as telas visualmente consistentes.
 */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    backgroundColor: Color,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = Color.White
            )
        }
        Text(
            text = title,
            modifier = Modifier.padding(start = 12.dp),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            modifier = Modifier.padding(start = 12.dp, top = 2.dp),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp
        )
    }
}
