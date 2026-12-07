package com.example.educatech.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Aula escrita pelo professor: título e texto. */
data class LessonDraft(
    val title: String = "",
    val content: String = ""
)

/** Módulo do curso, com suas aulas (começa com uma aula em branco). */
data class ModuleDraft(
    val title: String = "",
    val lessons: List<LessonDraft> = listOf(LessonDraft())
)

/** Curso em preenchimento na tela de cadastro (começa com o mínimo de módulos). */
data class CourseDraft(
    val title: String = "",
    val description: String = "",
    val level: String = "",
    val modules: List<ModuleDraft> = List(CourseDraftRules.MIN_MODULES) { ModuleDraft() }
)

/** Curso salvo por um professor. Fica "em análise" até a aprovação da equipe. */
data class TeacherCourse(
    val id: String,
    val ownerUid: String,
    val title: String,
    val description: String,
    val level: String,
    val status: String,
    val modules: List<ModuleDraft>
) {
    val lessonCount: Int get() = modules.sumOf { it.lessons.size }

    companion object {
        const val STATUS_UNDER_REVIEW = "em_analise"
    }
}

/**
 * Regras do cadastro de cursos: título, descrição e nível obrigatórios;
 * pelo menos 5 módulos com nome; cada módulo com pelo menos uma aula,
 * e cada aula com título e texto.
 */
object CourseDraftRules {
    const val MIN_MODULES = 5
    const val MIN_TITLE_LENGTH = 3
    val levels: List<String> = listOf("Básico", "Intermediário", "Avançado")

    fun moduleKey(module: Int) = "module_$module"
    fun lessonTitleKey(module: Int, lesson: Int) = "lesson_title_${module}_$lesson"
    fun lessonContentKey(module: Int, lesson: Int) = "lesson_content_${module}_$lesson"

    /** Devolve os erros encontrados (campo → mensagem). Mapa vazio = curso válido. */
    fun errors(draft: CourseDraft): Map<String, String> {
        val result = linkedMapOf<String, String>()
        if (draft.title.trim().length < MIN_TITLE_LENGTH) {
            result["title"] = "Informe o título do curso (mínimo de $MIN_TITLE_LENGTH caracteres)."
        }
        if (draft.description.isBlank()) result["description"] = "Informe uma descrição do curso."
        if (draft.level !in levels) result["level"] = "Escolha o nível do curso."
        if (draft.modules.size < MIN_MODULES) {
            result["modules"] = "O curso precisa ter pelo menos $MIN_MODULES módulos."
        }
        draft.modules.forEachIndexed { m, module ->
            if (module.title.isBlank()) result[moduleKey(m)] = "Informe o nome do módulo ${m + 1}."
            if (module.lessons.isEmpty()) result[moduleKey(m)] = "O módulo ${m + 1} precisa de pelo menos uma aula."
            module.lessons.forEachIndexed { l, lesson ->
                if (lesson.title.isBlank()) result[lessonTitleKey(m, l)] = "Informe o título da aula."
                if (lesson.content.isBlank()) result[lessonContentKey(m, l)] = "Escreva o conteúdo da aula."
            }
        }
        return result
    }

    /** Remove espaços sobrando antes de salvar. */
    fun normalized(draft: CourseDraft): CourseDraft = draft.copy(
        title = draft.title.trim(),
        description = draft.description.trim(),
        modules = draft.modules.map { module ->
            module.copy(
                title = module.title.trim(),
                lessons = module.lessons.map { it.copy(title = it.title.trim(), content = it.content.trim()) }
            )
        }
    )
}

/** Cursos cadastrados pelos professores (implementado com Cloud Firestore). */
interface TeacherCourseRepository {
    suspend fun createCourse(ownerUid: String, draft: CourseDraft): Result<String>
    suspend fun loadMyCourses(ownerUid: String): Result<List<TeacherCourse>>
}

class FirestoreTeacherCourseRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TeacherCourseRepository {

    private val courses get() = db.collection("courses")

    override suspend fun createCourse(ownerUid: String, draft: CourseDraft): Result<String> = runCatching {
        val course = CourseDraftRules.normalized(draft)
        val data = mapOf(
            "ownerUid" to ownerUid,
            "title" to course.title,
            "description" to course.description,
            "level" to course.level,
            "status" to TeacherCourse.STATUS_UNDER_REVIEW,
            "createdAt" to FieldValue.serverTimestamp(),
            "modules" to course.modules.map { module ->
                mapOf(
                    "title" to module.title,
                    "lessons" to module.lessons.map { mapOf("title" to it.title, "content" to it.content) }
                )
            }
        )
        courses.add(data).await().id
    }

    override suspend fun loadMyCourses(ownerUid: String): Result<List<TeacherCourse>> = runCatching {
        val snapshot = courses.whereEqualTo("ownerUid", ownerUid).get().await()
        snapshot.documents
            .sortedByDescending { (it.get("createdAt") as? Timestamp)?.seconds ?: Long.MAX_VALUE }
            .map { doc ->
                @Suppress("UNCHECKED_CAST")
                val modules = (doc.get("modules") as? List<Map<String, Any?>>).orEmpty().map { m ->
                    val lessons = (m["lessons"] as? List<Map<String, Any?>>).orEmpty().map { l ->
                        LessonDraft(l["title"] as? String ?: "", l["content"] as? String ?: "")
                    }
                    ModuleDraft(m["title"] as? String ?: "", lessons)
                }
                TeacherCourse(
                    id = doc.id,
                    ownerUid = ownerUid,
                    title = doc.getString("title").orEmpty(),
                    description = doc.getString("description").orEmpty(),
                    level = doc.getString("level").orEmpty(),
                    status = doc.getString("status") ?: TeacherCourse.STATUS_UNDER_REVIEW,
                    modules = modules
                )
            }
    }
}
