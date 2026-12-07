package com.example.educatech.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.data.Validators
import com.example.educatech.ui.theme.EducaColors
import kotlinx.coroutines.launch

/**
 * Tela de login (primeira tela do aplicativo).
 * onSignIn devolve null em caso de sucesso, ou a mensagem de erro.
 */
@Composable
fun LoginScreen(
    onSignIn: suspend (email: String, password: String) -> String?,
    onSignedIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "EducaTech Interativo",
            color = EducaColors.Blue,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Aprenda Computação com professores verificados",
            color = EducaColors.TextColor,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        FormField(
            value = email,
            onValueChange = { email = it; emailError = null; formError = null },
            label = "E-mail",
            error = emailError,
            tag = "login_email",
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(4.dp))
        PasswordField(
            value = password,
            onValueChange = { password = it; passwordError = null; formError = null },
            label = "Senha",
            error = passwordError,
            tag = "login_password"
        )

        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).testTag("login_forgot")
        ) {
            Text("Esqueci minha senha")
        }

        Button(
            onClick = {
                emailError = Validators.emailError(email)
                passwordError = Validators.loginPasswordError(password)
                if (emailError == null && passwordError == null) {
                    loading = true
                    formError = null
                    focusManager.clearFocus()
                    scope.launch {
                        val error = onSignIn(email.trim(), password)
                        loading = false
                        if (error == null) onSignedIn() else formError = error
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit"),
            shape = RoundedCornerShape(50)
        ) {
            Text(if (loading) "Entrando..." else "Entrar", fontSize = 16.sp)
        }

        formError?.let { MessageBox(it, isError = true, tag = "login_message") }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onCreateAccount,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_create"),
            shape = RoundedCornerShape(50)
        ) {
            Text("Criar conta", fontSize = 16.sp)
        }
    }
}

