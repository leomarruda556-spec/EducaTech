package com.example.educatech.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.educatech.auth.BiometricHelper
import com.example.educatech.auth.DiplomaStorage
import com.example.educatech.auth.ForgotPasswordScreen
import com.example.educatech.auth.LoginScreen
import com.example.educatech.auth.RegisterForm
import com.example.educatech.auth.RegisterScreen
import com.example.educatech.auth.findFragmentActivity
import com.example.educatech.data.AppServices
import com.example.educatech.data.AuthService
import com.example.educatech.data.CourseCatalog
import com.example.educatech.data.CourseDraft
import com.example.educatech.data.ProfileRepository
import com.example.educatech.data.Roles
import com.example.educatech.data.TeacherCourse
import com.example.educatech.data.TeacherCourseRepository
import com.example.educatech.data.TeacherInfo
import com.example.educatech.data.UserProfile
import com.example.educatech.screens.CourseDetailScreen
import com.example.educatech.screens.CoursesScreen
import com.example.educatech.screens.CreateCourseScreen
import com.example.educatech.screens.HomeScreen
import com.example.educatech.screens.LessonScreen
import com.example.educatech.screens.MyCoursesScreen
import kotlinx.coroutines.launch

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT = "forgot"
    const val HOME = "home"
    const val COURSES = "courses"
    const val MY_COURSES = "my_courses"
    const val CREATE_COURSE = "create_course"
    const val ARG_COURSE_ID = "courseId"
    const val ARG_LESSON = "lessonIndex"
    const val COURSE_DETAIL = "course/{courseId}"
    const val LESSON = "lesson/{courseId}/{lessonIndex}"

    fun courseDetail(courseId: Int) = "course/$courseId"
    fun lesson(courseId: Int, lessonIndex: Int) = "lesson/$courseId/$lessonIndex"
}

private const val KEY_LESSON_DONE = "lessonDone"

/**
 * Grafo de navegação:
 * login → (cadastro | recuperar senha) → principal → cursos → curso → aula
 * principal → meus cursos → novo curso (somente professores)
 * O aplicativo abre direto no login; se já houver sessão, abre na tela principal.
 */
@Composable
fun AppNavigation(
    auth: AuthService = AppServices.auth,
    profiles: ProfileRepository = AppServices.profiles,
    teacherCourses: TeacherCourseRepository = AppServices.teacherCourses
) {
    val nav = rememberNavController()
    val start = remember { if (auth.currentUserId != null) Routes.HOME else Routes.LOGIN }

    NavHost(navController = nav, startDestination = start) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onSignIn = { email, password ->
                    auth.signIn(email, password).exceptionOrNull()?.let { auth.messageFor(it) }
                },
                onSignedIn = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onCreateAccount = { nav.navigate(Routes.REGISTER) { launchSingleTop = true } },
                onForgotPassword = { nav.navigate(Routes.FORGOT) { launchSingleTop = true } }
            )
        }

        composable(Routes.FORGOT) {
            ForgotPasswordScreen(
                onSendReset = { email ->
                    auth.sendPasswordReset(email).exceptionOrNull()?.let { auth.messageFor(it) }
                },
                onBack = { nav.popBackIfCurrent(Routes.FORGOT) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterRoute(
                auth = auth,
                profiles = profiles,
                onRegistered = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(nav.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = { nav.popBackIfCurrent(Routes.REGISTER) }
            )
        }

        composable(Routes.HOME) {
            HomeRoute(
                auth = auth,
                profiles = profiles,
                onOpenCourses = { nav.navigate(Routes.COURSES) { launchSingleTop = true } },
                onOpenMyCourses = { nav.navigate(Routes.MY_COURSES) { launchSingleTop = true } },
                onLogout = {
                    auth.signOut()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(nav.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.MY_COURSES) {
            MyCoursesRoute(
                auth = auth,
                teacherCourses = teacherCourses,
                onNewCourse = { nav.navigate(Routes.CREATE_COURSE) { launchSingleTop = true } },
                onBack = { nav.popBackIfCurrent(Routes.MY_COURSES) }
            )
        }

        composable(Routes.CREATE_COURSE) {
            CreateCourseScreen(
                onSave = { draft -> saveCourse(auth, teacherCourses, draft) },
                onSaved = { nav.popBackIfCurrent(Routes.CREATE_COURSE) },
                onBack = { nav.popBackIfCurrent(Routes.CREATE_COURSE) }
            )
        }

        composable(Routes.COURSES) {
            CoursesScreen(
                onBack = { nav.popBackIfCurrent(Routes.COURSES) },
                onCourseClick = { id -> nav.navigate(Routes.courseDetail(id)) { launchSingleTop = true } }
            )
        }

        composable(
            route = Routes.COURSE_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_COURSE_ID) { type = NavType.IntType })
        ) { entry ->
            val courseId = entry.arguments?.getInt(Routes.ARG_COURSE_ID) ?: -1
            val lastDone by entry.savedStateHandle.getStateFlow(KEY_LESSON_DONE, -1).collectAsState()
            CourseDetailRoute(courseId, lastDone, auth, profiles, nav)
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(
                navArgument(Routes.ARG_COURSE_ID) { type = NavType.IntType },
                navArgument(Routes.ARG_LESSON) { type = NavType.IntType }
            )
        ) { entry ->
            val courseId = entry.arguments?.getInt(Routes.ARG_COURSE_ID) ?: -1
            val lessonIndex = entry.arguments?.getInt(Routes.ARG_LESSON) ?: 0
            LessonRoute(courseId, lessonIndex, auth, profiles, nav)
        }
    }
}

@Composable
private fun RegisterRoute(
    auth: AuthService,
    profiles: ProfileRepository,
    onRegistered: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var diplomaName by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            diplomaName = DiplomaStorage.saveLocalCopy(context, uri)
        }
    }

    RegisterScreen(
        diplomaFileName = diplomaName,
        onPickDiploma = { picker.launch(arrayOf("application/pdf", "image/*")) },
        onRequestBiometric = { onResult ->
            val activity = context.findFragmentActivity()
            val reason = BiometricHelper.unavailableReason(context)
            when {
                activity == null -> onResult(false, "Não foi possível abrir a biometria.")
                reason != null -> onResult(false, reason)
                else -> BiometricHelper.authenticate(activity, onResult)
            }
        },
        onSubmit = { form -> registerUser(auth, profiles, form) },
        onRegistered = onRegistered,
        onBack = onBack
    )
}

/** Cria a conta no Firebase Authentication e salva o perfil no Firestore. */
private suspend fun registerUser(
    auth: AuthService,
    profiles: ProfileRepository,
    form: RegisterForm
): String? {
    val uid = auth.register(form.email, form.password).getOrElse { return auth.messageFor(it) }
    val teacher = if (form.role == Roles.TEACHER) {
        TeacherInfo(
            cpf = form.cpf,
            graduationCourse = form.graduationCourse,
            institution = form.institution,
            references = form.references,
            diplomaFileName = form.diplomaFileName,
            biometricConfirmed = true
        )
    } else {
        null
    }
    val profile = UserProfile(uid, form.name, form.email, form.role, teacher)
    return if (profiles.saveProfile(profile).isSuccess) {
        null
    } else {
        "A conta foi criada, mas o perfil não foi salvo. Verifique a conexão e entre novamente."
    }
}

@Composable
private fun HomeRoute(
    auth: AuthService,
    profiles: ProfileRepository,
    onOpenCourses: () -> Unit,
    onOpenMyCourses: () -> Unit,
    onLogout: () -> Unit
) {
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    LaunchedEffect(Unit) {
        val uid = auth.currentUserId
        if (uid != null) {
            profile = profiles.loadProfile(uid).getOrNull()
        }
    }
    HomeScreen(
        name = profile?.name.orEmpty(),
        isTeacher = profile?.role == Roles.TEACHER,
        onOpenCourses = onOpenCourses,
        onLogout = onLogout,
        onOpenMyCourses = onOpenMyCourses
    )
}

@Composable
private fun MyCoursesRoute(
    auth: AuthService,
    teacherCourses: TeacherCourseRepository,
    onNewCourse: () -> Unit,
    onBack: () -> Unit
) {
    var courses by remember { mutableStateOf<List<TeacherCourse>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadKey) {
        loading = true
        error = null
        val uid = auth.currentUserId
        if (uid != null) {
            teacherCourses.loadMyCourses(uid)
                .onSuccess { courses = it }
                .onFailure { error = "Não foi possível carregar seus cursos. Verifique a conexão." }
        }
        loading = false
    }

    MyCoursesScreen(
        courses = courses,
        loading = loading,
        loadError = error,
        onNewCourse = onNewCourse,
        onRetry = { reloadKey++ },
        onBack = onBack
    )
}

/** Salva o curso do professor logado. Devolve null em caso de sucesso, ou a mensagem de erro. */
private suspend fun saveCourse(
    auth: AuthService,
    teacherCourses: TeacherCourseRepository,
    draft: CourseDraft
): String? {
    val uid = auth.currentUserId ?: return "Sua sessão expirou. Entre novamente."
    return teacherCourses.createCourse(uid, draft).exceptionOrNull()?.let {
        "Não foi possível salvar o curso. Verifique a conexão e tente novamente."
    }
}

@Composable
private fun CourseDetailRoute(
    courseId: Int,
    lastDone: Int,
    auth: AuthService,
    profiles: ProfileRepository,
    nav: NavHostController
) {
    var completed by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(courseId, reloadKey, lastDone) {
        loading = true
        error = null
        val uid = auth.currentUserId
        if (uid != null) {
            profiles.loadProgress(uid, courseId)
                .onSuccess { completed = it }
                .onFailure { error = "Não foi possível carregar seu progresso. Verifique a conexão." }
        }
        loading = false
    }

    CourseDetailScreen(
        course = CourseCatalog.findCourse(courseId),
        completed = completed,
        loading = loading,
        loadError = error,
        onLessonClick = { index -> nav.navigate(Routes.lesson(courseId, index)) { launchSingleTop = true } },
        onRetry = { reloadKey++ },
        onBack = { nav.popBackIfCurrent(Routes.COURSE_DETAIL) }
    )
}

@Composable
private fun LessonRoute(
    courseId: Int,
    lessonIndex: Int,
    auth: AuthService,
    profiles: ProfileRepository,
    nav: NavHostController
) {
    val course = CourseCatalog.findCourse(courseId)
    var completed by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(courseId) {
        val uid = auth.currentUserId
        if (uid != null) {
            profiles.loadProgress(uid, courseId).onSuccess { completed = it }
        }
    }

    if (course == null) {
        CourseDetailScreen(
            course = null,
            completed = emptySet(),
            loading = false,
            loadError = null,
            onLessonClick = {},
            onRetry = {},
            onBack = { nav.popBackIfCurrent(Routes.LESSON) }
        )
    } else {
        LessonScreen(
            course = course,
            lessonIndex = lessonIndex,
            alreadyCompleted = lessonIndex in completed,
            saving = saving,
            saveError = saveError,
            onComplete = {
                val uid = auth.currentUserId
                if (uid != null) {
                    saving = true
                    saveError = null
                    scope.launch {
                        profiles.markLessonCompleted(uid, courseId, lessonIndex)
                            .onSuccess {
                                nav.previousBackStackEntry?.savedStateHandle?.set(KEY_LESSON_DONE, lessonIndex)
                                nav.popBackIfCurrent(Routes.LESSON)
                            }
                            .onFailure {
                                saveError = "Não foi possível salvar. Verifique a conexão e tente novamente."
                            }
                        saving = false
                    }
                }
            },
            onBack = { nav.popBackIfCurrent(Routes.LESSON) }
        )
    }
}

/** Evita que toques repetidos em "voltar" removam mais de uma tela da pilha. */
private fun NavHostController.popBackIfCurrent(route: String) {
    if (currentDestination?.route == route) {
        popBackStack()
    }
}
