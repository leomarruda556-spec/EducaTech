package com.example.educatech.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.educatech.MainActivity
import com.example.educatech.R

/** Resultado de uma tentativa de enviar o lembrete (estados exibidos na interface). */
sealed interface ReminderStatus {
    data object Idle : ReminderStatus
    data object Sent : ReminderStatus
    data object PermissionDenied : ReminderStatus
    data object NotificationsDisabled : ReminderStatus
    data class Failed(val reason: String) : ReminderStatus
}

/**
 * Sprint 06 — integração com um recurso do dispositivo: notificações do Android.
 *
 * O aplicativo envia um lembrete de estudo para ajudar o estudante a manter a rotina
 * (problema definido na Sprint 01). Toda a lógica de notificação fica aqui;
 * a tela apenas chama estas funções e mostra o resultado.
 */
object StudyReminderNotifier {

    const val CHANNEL_ID = "study_reminders"
    private const val NOTIFICATION_ID = 1001

    /** Cria o canal de notificação (obrigatório a partir do Android 8). Pode ser chamado várias vezes. */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lembretes de estudo",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Lembretes para manter a rotina de estudos no EducaTech"
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    /** No Android 13+ é preciso pedir permissão; nas versões anteriores ela é concedida na instalação. */
    fun hasPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    /** Tenta exibir o lembrete e devolve o estado resultante. Nunca lança exceção para a tela. */
    @SuppressLint("MissingPermission")
    fun showReminder(context: Context, studentName: String): ReminderStatus {
        if (!hasPermission(context)) return ReminderStatus.PermissionDenied

        val notificationManager = NotificationManagerCompat.from(context)

        // O usuário pode ter desligado as notificações do app ou do canal nas configurações.
        if (!notificationManager.areNotificationsEnabled()) {
            return ReminderStatus.NotificationsDisabled
        }
        createChannel(context)
        val channel = notificationManager.getNotificationChannel(CHANNEL_ID)
        if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
            return ReminderStatus.NotificationsDisabled
        }

        // Tocar na notificação abre o aplicativo.
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = if (studentName.isBlank()) "Hora de estudar!" else "Hora de estudar, $studentName!"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_educatech)
            .setContentTitle(title)
            .setContentText("Reserve alguns minutos para continuar sua trilha no EducaTech.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            notificationManager.notify(NOTIFICATION_ID, notification)
            ReminderStatus.Sent
        } catch (e: SecurityException) {
            ReminderStatus.Failed("O sistema bloqueou o envio da notificação.")
        }
    }

    /** Abre as configurações de notificação do app para o usuário reativar a permissão. */
    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Alternativa: tela de detalhes do aplicativo.
            val fallback = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
    }
}
