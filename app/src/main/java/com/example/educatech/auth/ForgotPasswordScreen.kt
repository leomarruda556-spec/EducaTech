package com.example.educatech.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.data.Validators
import com.example.educatech.screens.ScreenHeader
import com.example.educatech.ui.theme.EducaColors
import kotlinx.coroutines.launch

/**
 * Recuperação de senha: o Firebase envia um link de redefinição para o e-mail.
 * Por segurança, a mensagem de sucesso não revela se o e-mail tem conta.
 */
@Composable
fun ForgotPasswordScreen(
    onSendReset: suspend (email: String) -> String?,
    onBack: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
    ) {
        ScreenHeader(
            title = "Recuperar senha",
            subtitle = "Enviaremos um link para redefinir sua senha",
            backgroundColor = EducaColors.Blue,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Informe o e-mail usado no cadastro.",
                color = EducaColors.TextColor,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            FormField(
                value = email,
                onValueChange = { email = it; emailError = null; message = null },
                label = "E-mail",
                error = emailError,
                tag = "forgot_email",
                keyboardType = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    emailError = Validators.emailError(email)
                    if (emailError == null) {
                        loading = true
                        scope.launch {
                            val error = onSendReset(email.trim())
                            loading = false
                            if (error == null) {
                                messageIsError = false
                                message = "Se houver uma conta com este e-mail, você receberá um link " +
                                    "para criar uma nova senha. Confira também a caixa de spam."
                            } else {
                                messageIsError = true
                                message = error
                            }
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("forgot_submit"),
                shape = RoundedCornerShape(50)
            ) {
                Text(if (loading) "Enviando..." else "Enviar link", fontSize = 16.sp)
            }
            message?.let { MessageBox(it, isError = messageIsError, tag = "forgot_message") }
        }
    }
}
