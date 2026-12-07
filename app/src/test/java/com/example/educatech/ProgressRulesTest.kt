package com.example.educatech

import com.example.educatech.data.ProgressRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testes de unidade da liberação progressiva de aulas e módulos. */
class ProgressRulesTest {

    private val moduloUmCompleto = (0..4).toSet()

    @Test fun primeiraAulaSempreLiberada() = assertTrue(ProgressRules.isLessonUnlocked(emptySet(), 0))
    @Test fun segundaAulaBloqueadaNoInicio() = assertFalse(ProgressRules.isLessonUnlocked(emptySet(), 1))
    @Test fun segundaAulaLiberadaAposAPrimeira() = assertTrue(ProgressRules.isLessonUnlocked(setOf(0), 1))
    @Test fun aulaNaoPulaEtapas() = assertFalse(ProgressRules.isLessonUnlocked(setOf(0), 2))
    @Test fun moduloUmSempreLiberado() = assertTrue(ProgressRules.isModuleUnlocked(emptySet(), 1))
    @Test fun moduloDoisBloqueadoNoInicio() = assertFalse(ProgressRules.isModuleUnlocked(emptySet(), 2))
    @Test fun moduloDoisBloqueadoComModuloUmIncompleto() =
        assertFalse(ProgressRules.isModuleUnlocked(setOf(0, 1, 2, 3), 2))
    @Test fun moduloDoisLiberadoComModuloUmCompleto() =
        assertTrue(ProgressRules.isModuleUnlocked(moduloUmCompleto, 2))
    @Test fun primeiraAulaDoModuloDoisLiberadaAposModuloUm() =
        assertTrue(ProgressRules.isLessonUnlocked(moduloUmCompleto, 5))
    @Test fun indiceGlobalDaAula() = assertEquals(7, ProgressRules.lessonIndex(2, 3))
    @Test fun moduloEAulaDoIndice() {
        assertEquals(2, ProgressRules.moduleOf(7))
        assertEquals(3, ProgressRules.lessonInModuleOf(7))
    }
    @Test fun contagemDeAulasConcluidasNoModulo() =
        assertEquals(2, ProgressRules.completedInModule(setOf(0, 1, 7), 1))
}
