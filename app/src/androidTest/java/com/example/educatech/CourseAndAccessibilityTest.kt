package com.example.educatech

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.educatech.auth.LoginScreen
import com.example.educatech.auth.RegisterScreen
import com.example.educatech.data.CourseCatalog
import com.example.educatech.screens.CourseDetailScreen
import com.example.educatech.ui.theme.EducaTechTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Testes de interface da liberação progressiva de módulos e aulas,
 * e verificações automáticas de acessibilidade (área mínima de toque de 48 dp
 * e descrição para leitores de tela nos ícones de bloqueio).
 */
@RunWith(AndroidJUnit4::class)
class CourseAndAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    private fun showCourse(completed: Set<Int>, onLesson: (Int) -> Unit = {}) {
        rule.setContent {
            EducaTechTheme {
                CourseDetailScreen(
                    course = CourseCatalog.findCourse(1),
                    completed = completed,
                    loading = false,
                    loadError = null,
                    onLessonClick = onLesson,
                    onRetry = {},
                    onBack = {}
                )
            }
        }
    }

    @Test
    fun semProgressoModuloDoisEstaBloqueado() {
        showCourse(emptySet())
        rule.onNodeWithContentDescription("Módulo 2 bloqueado").assertExists()
    }

    @Test
    fun semProgressoSoAPrimeiraAulaEstaLiberada() {
        showCourse(emptySet())
        rule.onNodeWithTag("lesson_0").assertHasClickAction()
        rule.onNodeWithTag("lesson_1").assertHasNoClickAction()
        rule.onAllNodesWithContentDescription("Aula bloqueada").assertCountEquals(4)
    }

    @Test
    fun concluirModuloUmLiberaModuloDois() {
        showCourse((0..4).toSet())
        rule.onNodeWithContentDescription("Módulo 2 bloqueado").assertDoesNotExist()
        rule.onNodeWithTag("lesson_5").performScrollTo().assertHasClickAction()
    }

    @Test
    fun tocarEmAulaLiberadaAbreAAula() {
        var aberta = -1
        showCourse(setOf(0), onLesson = { aberta = it })
        rule.onNodeWithTag("lesson_1").performClick()
        assertEquals(1, aberta)
    }

    @Test
    fun acessibilidadeAreaDeToqueDasAulas() {
        showCourse(emptySet())
        (0..4).forEach { rule.onNodeWithTag("lesson_$it").assertHeightIsAtLeast(48.dp) }
        rule.onNodeWithTag("module_2").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun acessibilidadeAreaDeToqueDoLogin() {
        rule.setContent {
            EducaTechTheme { LoginScreen({ _, _ -> null }, {}, {}, {}) }
        }
        listOf("login_submit", "login_create", "login_forgot").forEach {
            rule.onNodeWithTag(it).assertHeightIsAtLeast(48.dp)
        }
    }

    @Test
    fun acessibilidadeAreaDeToqueDoCadastro() {
        rule.setContent {
            EducaTechTheme { RegisterScreen(null, {}, { it(true, null) }, { null }, {}, {}) }
        }
        listOf("register_role_student", "register_role_teacher", "register_submit").forEach {
            rule.onNodeWithTag(it).performScrollTo().assertHeightIsAtLeast(48.dp)
        }
    }
}
