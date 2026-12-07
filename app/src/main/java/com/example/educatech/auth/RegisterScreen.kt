package com.example.educatech.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.data.Roles
import com.example.educatech.data.Validators
import com.example.educatech.screens.ScreenHeader
import com.example.educatech.ui.theme.EducaColors
import kotlinx.coroutines.launch

/** Dados preenchidos no cadastro (aluno ou professor). */
data class RegisterForm(
    val role: String,
    val name: String,
    val email: String,
    val password: String,
    val cpf: String = "",
    val graduationCourse: String = "",
    val institution: String = "",
    val references: String = "",
    val diplomaFileName: String = ""
)

/**
 * Cadastro de aluno ou professor.
 * - onRequestBiometric: pede a confirmação biométrica e chama o callback com o resultado.
 * - onSubmit: cria a conta e salva o perfil; devolve null em caso de sucesso, ou a mensagem de erro.
 * O professor só é cadastrado depois que todos os campos são válidos e a biometria é confirmada.
 */
@Composable
fun RegisterScreen(
    diplomaFileName: String?,
    onPickDiploma: () -> Unit,
    onRequestBiometric: (onResult: (Boolean, String?) -> Unit) -> Unit,
    onSubmit: suspend (RegisterForm) -> String?,
    onRegistered: () -> Unit,
    onBack: () -> Unit
) {
    var role by rememberSaveable { mutableStateOf(Roles.STUDENT) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var cpf by rememberSaveable { mutableStateOf("") }
    var graduationCourse by rememberSaveable { mutableStateOf("") }
    var institution by rememberSaveable { mutableStateOf("") }
    var references by rememberSaveable { mutableStateOf("") }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var formError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val isTeacher = role == Roles.TEACHER

    fun clear(key: String) {
        errors = errors - key
        formError = null
    }

    fun validate(): Map<String, String> {
        val result = mutableMapOf<String, String>()
        val nameErr = if (isTeacher) Validators.fullNameError(name) else Validators.nameError(name)
        nameErr?.let { result["name"] = it }
        Validators.emailError(email)?.let { result["email"] = it }
        Validators.newPasswordError(password)?.let { result["password"] = it }
        Validators.confirmPasswordError(password, confirm)?.let { result["confirm"] = it }
        if (isTeacher) {
            Validators.cpfError(cpf)?.let { result["cpf"] = it }
            Validators.requiredError(graduationCourse, "o curso de graduação")?.let { result["course"] = it }
            Validators.requiredError(institution, "a instituição")?.let { result["institution"] = it }
            Validators.referencesError(references)?.let { result["references"] = it }
            if (diplomaFileName.isNullOrBlank()) result["diploma"] = "Anexe o diploma ou certificado."
        }
        return result
    }

    fun buildForm() = RegisterForm(
        role = role,
        name = name.trim(),
        email = email.trim(),
        password = password,
        cpf = if (isTeacher) Validators.onlyDigits(cpf) else "",
        graduationCourse = if (isTeacher) graduationCourse.trim() else "",
        institution = if (isTeacher) institution.trim() else "",
        references = if (isTeacher) references.trim() else "",
        diplomaFileName = if (isTeacher) diplomaFileName.orEmpty() else ""
    )

    fun submit(form: RegisterForm) {
        loading = true
        scope.launch {
            val error = onSubmit(form)
            loading = false
            if (error == null) onRegistered() else formError = error
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
    ) {
        ScreenHeader(
            title = "Criar conta",
            subtitle = "Cadastre-se como aluno ou professor",
            backgroundColor = EducaColors.Blue,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            SectionTitle("Você é:")
            RoleOption("Sou aluno", role == Roles.STUDENT, "register_role_student") {
                role = Roles.STUDENT; errors = emptyMap(); formError = null
            }
            RoleOption("Sou professor", role == Roles.TEACHER, "register_role_teacher") {
                role = Roles.TEACHER; errors = emptyMap(); formError = null
            }

            Spacer(modifier = Modifier.height(12.dp))
            SectionTitle("Dados de acesso")
            FormField(
                value = name,
                onValueChange = { name = it; clear("name") },
                label = if (isTeacher) "Nome completo" else "Nome",
                error = errors["name"],
                tag = "register_name"
            )
            FormField(
                value = email,
                onValueChange = { email = it; clear("email") },
                label = "E-mail",
                error = errors["email"],
                tag = "register_email",
                keyboardType = KeyboardType.Email
            )
            PasswordField(
                value = password,
                onValueChange = { password = it; clear("password") },
                label = "Senha",
                error = errors["password"],
                tag = "register_password",
                supporting = "Mínimo de 8 caracteres, com letras e números"
            )
            PasswordField(
                value = confirm,
                onValueChange = { confirm = it; clear("confirm") },
                label = "Confirmar senha",
                error = errors["confirm"],
                tag = "register_confirm"
            )

            if (isTeacher) {
                Spacer(modifier = Modifier.height(12.dp))
                SectionTitle("Verificação do professor")
                Text(
                    text = "Seus dados ficam em análise. Depois de entrar, você cadastra quantos cursos quiser, na área que escolher. " +
                        "A biometria é verificada pelo próprio Android: o aplicativo não recebe sua digital.",
                    color = EducaColors.MutedText,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                FormField(
                    value = cpf,
                    onValueChange = { input -> cpf = Validators.onlyDigits(input).take(11); clear("cpf") },
                    label = "CPF (somente números)",
                    error = errors["cpf"],
                    tag = "register_cpf",
                    keyboardType = KeyboardType.Number
                )
                FormField(
                    value = graduationCourse,
                    onValueChange = { graduationCourse = it; clear("course") },
                    label = "Curso de graduação",
                    error = errors["course"],
                    tag = "register_course"
                )
                FormField(
                    value = institution,
                    onValueChange = { institution = it; clear("institution") },
                    label = "Instituição",
                    error = errors["institution"],
                    tag = "register_institution"
                )
                FormField(
                    value = references,
                    onValueChange = { references = it; clear("references") },
                    label = "Referências acadêmicas",
                    error = errors["references"],
                    tag = "register_references",
                    singleLine = false,
                    supporting = "Link do Lattes, ORCID ou título de artigo publicado"
                )
                OutlinedButton(
                    onClick = { onPickDiploma(); clear("diploma") },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("register_diploma"),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (diplomaFileName.isNullOrBlank()) "Anexar diploma ou certificado" else "Trocar anexo")
                }
                if (!diplomaFileName.isNullOrBlank()) {
                    Text(
                        text = "Anexado: $diplomaFileName",
                        color = EducaColors.SuccessText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp).testTag("register_diploma_name")
                    )
                }
                errors["diploma"]?.let { ErrorText(it, "register_diploma_error") }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    focusManager.clearFocus()
                    val found = validate()
                    errors = found
                    if (found.isNotEmpty()) {
                        formError = "Corrija os campos destacados."
                    } else if (isTeacher) {
                        val form = buildForm()
                        onRequestBiometric { ok, message ->
                            if (ok) submit(form) else formError = message ?: "Biometria não confirmada."
                        }
                    } else {
                        submit(buildForm())
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("register_submit"),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = when {
                        loading -> "Criando conta..."
                        isTeacher -> "Confirmar com biometria e cadastrar"
                        else -> "Criar conta"
                    },
                    fontSize = 15.sp
                )
            }
            formError?.let { MessageBox(it, isError = true, tag = "register_message") }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = EducaColors.Blue,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun ErrorText(text: String, tag: String) {
    Text(
        text = text,
        color = EducaColors.ErrorText,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 16.dp, top = 2.dp).testTag(tag)
    )
}

@Composable
private fun RoleOption(label: String, selected: Boolean, tag: String, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, color = EducaColors.TextColor, fontSize = 15.sp, modifier = Modifier.padding(start = 8.dp))
    }
}
