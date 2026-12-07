package com.example.educatech

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.educatech.auth.RegisterForm
import com.example.educatech.auth.RegisterScreen
import com.example.educatech.data.Roles
import com.example.educatech.ui.theme.EducaTechTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Testes de interface do cadastro de aluno e de professor (biometria e Firebase simulados). */
@RunWith(AndroidJUnit4::class)
class RegisterScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun showRegister(
        diploma: String? = null,
        biometriaConfirmada: Boolean = true,
        onSubmit: suspend (RegisterForm) -> String? = { null }
    ) {
        rule.setContent {
            EducaTechTheme {
                RegisterScreen(
                    diplomaFileName = diploma,
                    onPickDiploma = {},
                    onRequestBiometric = { callback ->
                        callback(biometriaConfirmada, if (biometriaConfirmada) null else "Biometria não confirmada.")
                    },
                    onSubmit = onSubmit,
                    onRegistered = {},
                    onBack = {}
                )
            }
        }
    }

    private fun type(tag: String, text: String) {
        rule.onNodeWithTag(tag).performScrollTo().performTextInput(text)
    }

    private fun click(tag: String) {
        rule.onNodeWithTag(tag).performScrollTo().performClick()
    }

    private fun preencherAcesso(nome: String) {
        type("register_name", nome)
        type("register_email", "pessoa@educatech.com")
        type("register_password", "educa2026")
        type("register_confirm", "educa2026")
    }

    private fun preencherProfessor(cpf: String) {
        click("register_role_teacher")
        preencherAcesso("Maria Souza")
        type("register_cpf", cpf)
        type("register_course", "Ciência da Computação")
        type("register_institution", "Universidade Exemplo")
        type("register_references", "http://lattes.cnpq.br/0000000000000000")
    }

    @Test
    fun senhasDiferentesMostramErro() {
        showRegister()
        type("register_name", "Ana Lima")
        type("register_email", "ana@educatech.com")
        type("register_password", "educa2026")
        type("register_confirm", "educa2025")
        click("register_submit")
        rule.onNodeWithTag("register_confirm_error", useUnmergedTree = true).assertExists()
    }

    @Test
    fun cadastroDeAlunoValidoEnviaFormulario() {
        var formulario: RegisterForm? = null
        showRegister(onSubmit = { formulario = it; null })
        preencherAcesso("Ana Lima")
        click("register_submit")
        rule.waitUntil(3_000) { formulario != null }
        assertEquals(Roles.STUDENT, formulario?.role)
    }

    @Test
    fun professorVeCamposDeVerificacao() {
        showRegister()
        click("register_role_teacher")
        rule.onNodeWithTag("register_cpf").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("register_diploma").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun professorComCpfInvalidoNaoEnvia() {
        var enviado = false
        showRegister(diploma = "diploma.pdf", onSubmit = { enviado = true; null })
        preencherProfessor(cpf = "52998224724")
        click("register_submit")
        rule.onNodeWithText("CPF inválido.", useUnmergedTree = true).assertExists()
        assertFalse(enviado)
    }

    @Test
    fun professorSemDiplomaNaoEnvia() {
        var enviado = false
        showRegister(diploma = null, onSubmit = { enviado = true; null })
        preencherProfessor(cpf = "52998224725")
        click("register_submit")
        rule.onNodeWithTag("register_diploma_error", useUnmergedTree = true).assertExists()
        assertFalse(enviado)
    }

    @Test
    fun biometriaNegadaNaoConcluiCadastro() {
        var enviado = false
        showRegister(diploma = "diploma.pdf", biometriaConfirmada = false, onSubmit = { enviado = true; null })
        preencherProfessor(cpf = "52998224725")
        click("register_submit")
        rule.onNodeWithTag("register_message").assertExists()
        assertFalse(enviado)
    }

    @Test
    fun professorValidoComBiometriaEnviaCadastro() {
        var formulario: RegisterForm? = null
        showRegister(diploma = "diploma.pdf", onSubmit = { formulario = it; null })
        preencherProfessor(cpf = "529.982.247-25")
        click("register_submit")
        rule.waitUntil(3_000) { formulario != null }
        assertNotNull(formulario)
        assertEquals(Roles.TEACHER, formulario?.role)
        assertEquals("52998224725", formulario?.cpf)
        assertEquals("Ciência da Computação", formulario?.graduationCourse)
    }
}
