package com.example.educatech.data

/**
 * Regras de liberação progressiva de aulas e módulos.
 * Cada aula tem um índice global no curso: Módulo 1 = 0..4, Módulo 2 = 5..9, e assim por diante.
 * - Uma aula é liberada quando a aula anterior foi concluída (a primeira já começa liberada).
 * - Um módulo é liberado quando todas as aulas do módulo anterior foram concluídas.
 */
object ProgressRules {

    const val LESSONS_PER_MODULE = 5

    fun lessonIndex(module: Int, lessonInModule: Int): Int =
        (module - 1) * LESSONS_PER_MODULE + (lessonInModule - 1)

    fun moduleOf(index: Int): Int = index / LESSONS_PER_MODULE + 1

    fun lessonInModuleOf(index: Int): Int = index % LESSONS_PER_MODULE + 1

    fun isLessonUnlocked(completed: Set<Int>, index: Int): Boolean =
        index == 0 || (index - 1) in completed

    fun isModuleUnlocked(completed: Set<Int>, module: Int): Boolean =
        module == 1 || (1..LESSONS_PER_MODULE).all { lessonIndex(module - 1, it) in completed }

    fun completedInModule(completed: Set<Int>, module: Int): Int =
        (1..LESSONS_PER_MODULE).count { lessonIndex(module, it) in completed }
}
