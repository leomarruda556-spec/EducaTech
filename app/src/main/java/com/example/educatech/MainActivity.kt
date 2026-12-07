package com.example.educatech

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.example.educatech.navigation.AppNavigation
import com.example.educatech.notifications.StudyReminderNotifier
import com.example.educatech.ui.theme.EducaColors
import com.example.educatech.ui.theme.EducaTechTheme

/**
 * Ponto de entrada do aplicativo.
 * Configura o tema e entrega o controle das telas para o AppNavigation.
 * Usa FragmentActivity porque a confirmação biométrica (BiometricPrompt) exige.
 */
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Barras do sistema transparentes, com ícones escuros (fundo do app é claro).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        // Sprint 06: o canal de notificação precisa existir antes de enviar um lembrete.
        StudyReminderNotifier.createChannel(this)

        setContent {
            EducaTechTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = EducaColors.Background
                ) {
                    // safeDrawingPadding evita que o conteúdo fique atrás da barra de
                    // status, da barra de navegação ou do teclado.
                    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}
