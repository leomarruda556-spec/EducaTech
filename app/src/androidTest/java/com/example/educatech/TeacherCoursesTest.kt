package com.example.educatech

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.educatech.data.CourseDraft
import com.example.educatech.data.LessonDraft
import com.example.educatech.data.ModuleDraft
import com.example.educatech.data.TeacherCourse
import com.example.educatech.screens.CreateCourseScreen
import com.example.educatech.screens.HomeScreen
import com.example.educatech.screens.MyCoursesScreen
import com.example.educatech.ui.theme.EducaTechTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Testes de interface da área do professor: acesso por perfil e cadastro de cursos. */
@RunWith(AndroidJUnit4::class)
class TeacherCoursesTest {

    @get:Rule
    val rule = createComposeRule()

    private fun type(tag: String, text: String) {
        rule.onNodeWithTag(tag).performScrollTo().performTextInput(text)
    }

    private fun click(tag: String) {
        rule.onNodeWithTag(tag).performScrollTo().performClick()
    }

    private fun showHome(isTeacher: Boolean, onOpenMyCourses: () -> Unit = {}) {
        rule.setContent {
            EducaTechTheme {
                HomeScreen(
                    name = "Maria Souza",
                    isTeacher = isTeacher,
                    onOpenCourses = {},
                    onLogout = {},
                    onOpenMyCourses = onOpenMyCourses
                )
            }
        }
    }

    @Test
    fun alunoNaoVeAreaDeCadastroDeCursos() {
        showHome(isTeacher = false)
        rule.onNodeWithTag("home_courses").assertExists()
        rule.onNodeWithTag("home_my_courses").assertDoesNotExist()
    }

    @Test
    fun professorVeEAbreMeusCursos() {
        var abriu = false
        showHome(isTeacher = true, onOpenMyCourses = { abriu = true })
        click("home_my_courses")
        assertTrue(abriu)
    }

    @Test
    fun meusCursosVazioMostraAviso() {
        rule.setContent {
            EducaTechTheme {
                MyCoursesScreen(emptyList(), loading = false, loadError = null, onNewCourse = {}, onRetry = {}, onBack = {})
            }
        }
        rule.onNodeWithTag("my_courses_empty").assertIsDisplayed()
        rule.onNodeWithTag("my_courses_new").assertIsDisplayed()
    }

    @Test
    fun cursoCadastradoApareceEmAnalise() {
        val curso = TeacherCourse(
            id = "c1", ownerUid = "u1", title = "Python para iniciantes", description = "Do zero ao primeiro programa",
            level = "Básico", status = TeacherCourse.STATUS_UNDER_REVIEW,
            modules = List(5) { ModuleDraft("Módulo", listOf(LessonDraft("Aula", "Texto"), LessonDraft("Aula", "Texto"))) }
        )
        rule.setContent {
            EducaTechTheme {
                MyCoursesScreen(listOf(curso), loading = false, loadError = null, onNewCourse = {}, onRetry = {}, onBack = {})
            }
        }
        rule.onNodeWithText("Python para iniciantes").assertIsDisplayed()
        rule.onNodeWithText("Em análise").assertIsDisplayed()
        rule.onNodeWithText("Básico · 5 módulos · 10 aulas").assertIsDisplayed()
    }

    private fun showCreate(onSave: suspend (CourseDraft) -> String?) {
        rule.setContent {
            EducaTechTheme {
                CreateCourseScreen(onSave = onSave, onSaved = {}, onBack = {})
            }
        }
    }

    @Test
    fun cursoEmBrancoNaoESalvo() {
        var salvo: CourseDraft? = null
        showCreate { salvo = it; null }
        click("course_save")
        rule.onNodeWithTag("course_title_error", useUnmergedTree = true).assertExists()
        rule.onNodeWithTag("course_level_error").assertExists()
        rule.onNodeWithTag("course_message").assertExists()
        assertNull(salvo)
    }

    @Test
    fun adicionarModuloCriaOSexto() {
        showCreate { null }
        rule.onNodeWithTag("module_title_5").assertDoesNotExist()
        click("add_module")
        rule.onNodeWithTag("module_title_5").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cursoCompletoESalvo() {
        var salvo: CourseDraft? = null
        showCreate { salvo = it; null }
        type("course_title", "Python para iniciantes")
        type("course_description", "Do zero ao primeiro programa")
        click("course_level_0")
        for (m in 0 until 5) {
            type("module_title_$m", "Módulo ${m + 1}")
            type("lesson_title_${m}_0", "Aula 1")
            type("lesson_content_${m}_0", "Texto da aula")
        }
        click("add_lesson_0")
        type("lesson_title_0_1", "Aula 2")
        type("lesson_content_0_1", "Mais um texto")
        click("course_save")
        rule.waitUntil(3_000) { salvo != null }
        assertNotNull(salvo)
        assertEquals("Básico", salvo?.level)
        assertEquals(5, salvo?.modules?.size)
        assertEquals(2, salvo?.modules?.get(0)?.lessons?.size)
    }
}
