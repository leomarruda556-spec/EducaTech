package com.example.educatech

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.educatech.auth.ForgotPasswordScreen
import com.example.educatech.auth.LoginScreen
import com.example.educatech.ui.theme.EducaTechTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Testes de interface do login e da recuperação de senha (sem Firebase: ações simuladas). */
@RunWith(AndroidJUnit4::class)
class LoginAndPasswordTest {

    @get:Rule
    val rule = createComposeRule()

    private fun showLogin(
        onSignIn: suspend (String, String) -> String? = { _, _ -> null },
        onSignedIn: () -> Unit = {}
    ) {
        rule.setContent {
            EducaTechTheme {
                LoginScreen(onSignIn = onSignIn, onSignedIn = onSignedIn, onCreateAccount = {}, onForgotPassword = {})
            }
        }
    }

    @Test
    fun loginComCamposVaziosMostraErros() {
        showLogin()
        rule.onNodeWithTag("login_submit").performClick()
        rule.onNodeWithTag("login_email_error", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithTag("login_password_error", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun loginComEmailInvalidoMostraErro() {
        var chamado = false
        showLogin(onSignIn = { _, _ -> chamado = true; null })
        rule.onNodeWithTag("login_email").performTextInput("aluno.educatech")
        rule.onNodeWithTag("login_password").performTextInput("educa2026")
        rule.onNodeWithTag("login_submit").performClick()
        rule.onNodeWithText("E-mail em formato inválido.", useUnmergedTree = true).assertIsDisplayed()
        assertFalse(chamado)
    }

    @Test
    fun loginValidoEntraNoAplicativo() {
        var entrou = false
        var emailRecebido = ""
        showLogin(onSignIn = { email, _ -> emailRecebido = email; null }, onSignedIn = { entrou = true })
        rule.onNodeWithTag("login_email").performTextInput("aluno@educatech.com")
        rule.onNodeWithTag("login_password").performTextInput("educa2026")
        rule.onNodeWithTag("login_submit").performClick()
        rule.waitUntil(3_000) { entrou }
        assertEquals("aluno@educatech.com", emailRecebido)
    }

    @Test
    fun loginRecusadoMostraMensagem() {
        showLogin(onSignIn = { _, _ -> "E-mail ou senha incorretos." })
        rule.onNodeWithTag("login_email").performTextInput("aluno@educatech.com")
        rule.onNodeWithTag("login_password").performTextInput("senhaerrada1")
        rule.onNodeWithTag("login_submit").performClick()
        rule.onNodeWithTag("login_message").assertIsDisplayed()
        rule.onNodeWithText("E-mail ou senha incorretos.").assertIsDisplayed()
    }

    @Test
    fun recuperacaoComEmailInvalidoMostraErro() {
        var enviado = false
        rule.setContent {
            EducaTechTheme { ForgotPasswordScreen(onSendReset = { enviado = true; null }, onBack = {}) }
        }
        rule.onNodeWithTag("forgot_email").performTextInput("aluno@")
        rule.onNodeWithTag("forgot_submit").performClick()
        rule.onNodeWithTag("forgot_email_error", useUnmergedTree = true).assertIsDisplayed()
        assertFalse(enviado)
    }

    @Test
    fun recuperacaoValidaMostraConfirmacao() {
        rule.setContent {
            EducaTechTheme { ForgotPasswordScreen(onSendReset = { null }, onBack = {}) }
        }
        rule.onNodeWithTag("forgot_email").performTextInput("aluno@educatech.com")
        rule.onNodeWithTag("forgot_submit").performClick()
        rule.onNodeWithTag("forgot_message").assertIsDisplayed()
    }
}
