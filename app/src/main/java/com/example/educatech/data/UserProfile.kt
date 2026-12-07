package com.example.educatech.data

object Roles {
    const val STUDENT = "aluno"
    const val TEACHER = "professor"
}

/** Dados do cadastro de professor. A biometria nunca é armazenada: só o resultado (confirmada). */
data class TeacherInfo(
    val cpf: String,
    val graduationCourse: String,
    val institution: String,
    val references: String,
    val diplomaFileName: String,
    val biometricConfirmed: Boolean,
    val status: String = STATUS_UNDER_REVIEW
) {
    companion object {
        const val STATUS_UNDER_REVIEW = "em_analise"
    }
}

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val role: String,
    val teacher: TeacherInfo? = null
)
