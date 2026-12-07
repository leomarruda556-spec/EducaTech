package com.example.educatech.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.notifications.ReminderStatus
import com.example.educatech.notifications.StudyReminderNotifier
import com.example.educatech.ui.theme.EducaColors

/**
 * Sprint 06 — cartão "Lembrete de estudo".
 * Fluxo: toque no botão → (pede permissão, se necessário) → envia a notificação
 * → mostra o estado: enviado, permissão negada ou notificações desativadas.
 */
@Composable
fun StudyReminderCard(studentName: String) {
    val context = LocalContext.current
    var status by remember { mutableStateOf<ReminderStatus>(ReminderStatus.Idle) }

    // Recebe a resposta do usuário ao pedido de permissão (Android 13+).
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        status = if (granted) {
            StudyReminderNotifier.showReminder(context, studentName)
        } else {
            ReminderStatus.PermissionDenied
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, EducaColors.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = EducaColors.Blue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lembrete de estudo",
                    color = EducaColors.Blue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Receba uma notificação para lembrar de continuar seus estudos.",
                color = EducaColors.TextColor,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (StudyReminderNotifier.hasPermission(context)) {
                        status = StudyReminderNotifier.showReminder(context, studentName)
                    } else {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50)
            ) {
                Text(text = "Enviar lembrete agora", fontSize = 15.sp)
            }

            ReminderFeedback(
                status = status,
                onOpenSettings = { StudyReminderNotifier.openNotificationSettings(context) }
            )
        }
    }
}

@Composable
private fun ReminderFeedback(status: ReminderStatus, onOpenSettings: () -> Unit) {
    when (status) {
        ReminderStatus.Idle -> Unit

        ReminderStatus.Sent -> FeedbackBox(
            message = "Lembrete enviado! Confira a barra de notificações.",
            textColor = EducaColors.SuccessText,
            background = EducaColors.SuccessBg
        )

        ReminderStatus.PermissionDenied -> {
            FeedbackBox(
                message = "Permissão de notificação negada. Sem ela, o EducaTech não consegue " +
                    "enviar lembretes. Você pode permitir nas configurações do aplicativo.",
                textColor = EducaColors.ErrorText,
                background = EducaColors.ErrorBg
            )
            SettingsButton(onOpenSettings)
        }

        ReminderStatus.NotificationsDisabled -> {
            FeedbackBox(
                message = "As notificações do EducaTech estão desativadas no aparelho. " +
                    "Ative-as nas configurações para receber lembretes.",
                textColor = EducaColors.WarningText,
                background = EducaColors.WarningBg
            )
            SettingsButton(onOpenSettings)
        }

        is ReminderStatus.Failed -> FeedbackBox(
            message = "Não foi possível enviar o lembrete: ${status.reason}",
            textColor = EducaColors.ErrorText,
            background = EducaColors.ErrorBg
        )
    }
}

@Composable
private fun FeedbackBox(message: String, textColor: Color, background: Color) {
    Spacer(modifier = Modifier.height(12.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50)
    ) {
        Text("Abrir configurações")
    }
}
