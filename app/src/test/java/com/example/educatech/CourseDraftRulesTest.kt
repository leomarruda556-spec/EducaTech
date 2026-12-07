package com.example.educatech

import com.example.educatech.data.CourseDraft
import com.example.educatech.data.CourseDraftRules
import com.example.educatech.data.LessonDraft
import com.example.educatech.data.ModuleDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testes de unidade das regras do cadastro de cursos pelo professor. */
class CourseDraftRulesTest {

    private fun modulo(n: Int, aulas: Int = 1) = ModuleDraft(
        title = "Módulo $n",
        lessons = List(aulas) { LessonDraft("Aula ${it + 1}", "Conteúdo da aula ${it + 1}") }
    )

    private val cursoValido = CourseDraft(
        title = "Introdução ao Python",
        description = "Primeiros passos com Python",
        level = "Básico",
        modules = (1..5).map { modulo(it) }
    )

    @Test fun cursoNovoComecaComCincoModulos() = assertEquals(5, CourseDraft().modules.size)
    @Test fun cursoValidoNaoTemErros() = assertTrue(CourseDraftRules.errors(cursoValido).isEmpty())
    @Test fun cursoComSeisModulosEValido() =
        assertTrue(CourseDraftRules.errors(cursoValido.copy(modules = (1..6).map { modulo(it) })).isEmpty())
    @Test fun moduloComVariasAulasEValido() =
        assertTrue(CourseDraftRules.errors(cursoValido.copy(modules = (1..5).map { modulo(it, aulas = 3) })).isEmpty())

    @Test fun tituloCurtoEInvalido() =
        assertTrue("title" in CourseDraftRules.errors(cursoValido.copy(title = "Py")))
    @Test fun descricaoVaziaEInvalida() =
        assertTrue("description" in CourseDraftRules.errors(cursoValido.copy(description = "  ")))
    @Test fun nivelForaDaListaEInvalido() =
        assertTrue("level" in CourseDraftRules.errors(cursoValido.copy(level = "Expert")))
    @Test fun menosDeCincoModulosEInvalido() =
        assertTrue("modules" in CourseDraftRules.errors(cursoValido.copy(modules = (1..4).map { modulo(it) })))

    @Test fun moduloSemNomeEInvalido() {
        val modulos = cursoValido.modules.toMutableList().apply { this[2] = this[2].copy(title = "") }
        assertTrue(CourseDraftRules.moduleKey(2) in CourseDraftRules.errors(cursoValido.copy(modules = modulos)))
    }

    @Test fun moduloSemAulasEInvalido() {
        val modulos = cursoValido.modules.toMutableList().apply { this[0] = this[0].copy(lessons = emptyList()) }
        assertTrue(CourseDraftRules.moduleKey(0) in CourseDraftRules.errors(cursoValido.copy(modules = modulos)))
    }

    @Test fun aulaSemTituloOuTextoEInvalida() {
        val modulos = cursoValido.modules.toMutableList().apply {
            this[4] = this[4].copy(lessons = listOf(LessonDraft("", "")))
        }
        val erros = CourseDraftRules.errors(cursoValido.copy(modules = modulos))
        assertTrue(CourseDraftRules.lessonTitleKey(4, 0) in erros)
        assertTrue(CourseDraftRules.lessonContentKey(4, 0) in erros)
    }

    @Test fun cursoEmBrancoApontaTodosOsCampos() {
        val erros = CourseDraftRules.errors(CourseDraft())
        assertTrue(listOf("title", "description", "level").all { it in erros })
        assertTrue((0 until 5).all { CourseDraftRules.moduleKey(it) in erros })
        assertFalse("modules" in erros)
    }

    @Test fun normalizarRemoveEspacos() {
        val curso = cursoValido.copy(title = "  Python  ", modules = listOf(ModuleDraft(" M1 ", listOf(LessonDraft(" A ", " T ")))))
        val normal = CourseDraftRules.normalized(curso)
        assertEquals("Python", normal.title)
        assertEquals("M1", normal.modules[0].title)
        assertEquals(LessonDraft("A", "T"), normal.modules[0].lessons[0])
    }
}
