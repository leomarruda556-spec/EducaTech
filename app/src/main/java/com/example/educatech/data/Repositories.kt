package com.example.educatech.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/** Login e conta (implementado com Firebase Authentication). */
interface AuthService {
    val currentUserId: String?
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<String>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun signOut()
    fun messageFor(error: Throwable): String
}

/** Perfil do usuário e progresso nos cursos (implementado com Cloud Firestore). */
interface ProfileRepository {
    suspend fun saveProfile(profile: UserProfile): Result<Unit>
    suspend fun loadProfile(uid: String): Result<UserProfile?>
    suspend fun loadProgress(uid: String, courseId: Int): Result<Set<Int>>
    suspend fun markLessonCompleted(uid: String, courseId: Int, lessonIndex: Int): Result<Unit>
}

class FirebaseAuthService(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthService {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    override suspend fun register(email: String, password: String): Result<String> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        result.user?.uid ?: error("Não foi possível criar a conta.")
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    override fun signOut() = auth.signOut()

    override fun messageFor(error: Throwable): String = when (error) {
        is FirebaseAuthUserCollisionException -> "Já existe uma conta com este e-mail."
        is FirebaseAuthWeakPasswordException -> "Senha fraca. Use pelo menos 8 caracteres, com letras e números."
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> "E-mail ou senha incorretos."
        is FirebaseNetworkException -> "Sem conexão com a internet. Verifique e tente novamente."
        is FirebaseTooManyRequestsException -> "Muitas tentativas. Aguarde alguns minutos e tente novamente."
        else -> "Não foi possível concluir a operação. Tente novamente."
    }
}

class FirestoreProfileRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ProfileRepository {

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    override suspend fun saveProfile(profile: UserProfile): Result<Unit> = runCatching {
        val data = mutableMapOf<String, Any>(
            "name" to profile.name,
            "email" to profile.email,
            "role" to profile.role,
            "createdAt" to FieldValue.serverTimestamp()
        )
        profile.teacher?.let { t ->
            data["teacher"] = mapOf(
                "cpf" to t.cpf,
                "graduationCourse" to t.graduationCourse,
                "institution" to t.institution,
                "references" to t.references,
                "diplomaFileName" to t.diplomaFileName,
                "biometricConfirmed" to t.biometricConfirmed,
                "status" to t.status
            )
        }
        userDoc(profile.uid).set(data).await()
        Unit
    }

    override suspend fun loadProfile(uid: String): Result<UserProfile?> = runCatching {
        val snapshot = userDoc(uid).get().await()
        if (!snapshot.exists()) {
            null
        } else {
            @Suppress("UNCHECKED_CAST")
            val teacherMap = snapshot.get("teacher") as? Map<String, Any?>
            UserProfile(
                uid = uid,
                name = snapshot.getString("name").orEmpty(),
                email = snapshot.getString("email").orEmpty(),
                role = snapshot.getString("role") ?: Roles.STUDENT,
                teacher = teacherMap?.let { m ->
                    TeacherInfo(
                        cpf = m["cpf"] as? String ?: "",
                        graduationCourse = m["graduationCourse"] as? String ?: "",
                        institution = m["institution"] as? String ?: "",
                        references = m["references"] as? String ?: "",
                        diplomaFileName = m["diplomaFileName"] as? String ?: "",
                        biometricConfirmed = m["biometricConfirmed"] as? Boolean ?: false,
                        status = m["status"] as? String ?: TeacherInfo.STATUS_UNDER_REVIEW
                    )
                }
            )
        }
    }

    override suspend fun loadProgress(uid: String, courseId: Int): Result<Set<Int>> = runCatching {
        val snapshot = userDoc(uid).collection("progress").document(courseId.toString()).get().await()
        val list = snapshot.get("completed") as? List<*> ?: emptyList<Any>()
        list.mapNotNull { (it as? Number)?.toInt() }.toSet()
    }

    override suspend fun markLessonCompleted(uid: String, courseId: Int, lessonIndex: Int): Result<Unit> =
        runCatching {
            userDoc(uid).collection("progress").document(courseId.toString())
                .set(mapOf("completed" to FieldValue.arrayUnion(lessonIndex)), SetOptions.merge())
                .await()
            Unit
        }
}

/** Instâncias usadas pelo aplicativo. Os testes usam implementações falsas. */
object AppServices {
    val auth: AuthService by lazy { FirebaseAuthService() }
    val profiles: ProfileRepository by lazy { FirestoreProfileRepository() }
    val teacherCourses: TeacherCourseRepository by lazy { FirestoreTeacherCourseRepository() }
}
