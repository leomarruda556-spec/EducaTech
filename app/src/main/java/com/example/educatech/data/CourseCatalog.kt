package com.example.educatech.data

/**
 * Catálogo de cursos de demonstração.
 * Na proposta do EducaTech, os cursos são cadastrados pelos professores;
 * estes dados fixos servem para exibir a estrutura (módulos e aulas) no protótipo.
 */
data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val level: String,
    val emoji: String,
    val colorHex: Long
)

data class CourseModule(
    val number: Int,
    val title: String
)

object CourseCatalog {

    val courses: List<Course> = listOf(
        Course(1, "Informática Básica", "Primeiros passos no mundo digital", "Básico", "🖥️", 0xFFEC4899),
        Course(2, "Fundamentos da Computação", "Como o computador funciona", "Básico", "📘", 0xFF6366F1),
        Course(3, "Lógica de Programação", "Base para todo programador", "Básico", "🧩", 0xFF8B5CF6),
        Course(4, "Algoritmos", "Resolução de problemas", "Intermediário", "🔀", 0xFF3B82F6),
        Course(5, "Estruturas de Dados", "Organização eficiente de dados", "Intermediário", "🗂️", 0xFF22C55E),
        Course(6, "Python", "Linguagem moderna e versátil", "Intermediário", "🐍", 0xFFEAB308),
        Course(7, "C e C++", "Performance e controle total", "Avançado", "⚙️", 0xFFEF4444)
    )

    /** Todo curso tem pelo menos 5 módulos, com 5 aulas cada. */
    val modules: List<CourseModule> = listOf(
        CourseModule(1, "Introdução e conceitos básicos"),
        CourseModule(2, "Conceitos intermediários"),
        CourseModule(3, "Aplicações práticas"),
        CourseModule(4, "Tópicos avançados"),
        CourseModule(5, "Projeto final e revisão")
    )

    val lessonTitles: List<String> = listOf(
        "Introdução ao tema",
        "Conceitos fundamentais",
        "Exemplos práticos",
        "Exercícios guiados",
        "Revisão e fixação"
    )

    fun findCourse(id: Int): Course? = courses.firstOrNull { it.id == id }

    fun lessonTitle(index: Int): String =
        lessonTitles[index % ProgressRules.LESSONS_PER_MODULE]
}
