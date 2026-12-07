package com.example.educatech.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.auth.FormField
import com.example.educatech.auth.MessageBox
import com.example.educatech.data.CourseDraft
import com.example.educatech.data.CourseDraftRules
import com.example.educatech.data.LessonDraft
import com.example.educatech.data.ModuleDraft
import com.example.educatech.ui.theme.EducaColors
import kotlinx.coroutines.launch

/**
 * Cadastro de curso pelo professor: título, descrição, nível e módulos (mínimo de 5),
 * cada um com suas aulas (título e texto).
 * - onSave: salva o curso; devolve null em caso de sucesso, ou a mensagem de erro.
 */
@Composable
fun CreateCourseScreen(
    onSave: suspend (CourseDraft) -> String?,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf(CourseDraft()) }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun clear(key: String) {
        errors = errors - key
        formError = null
    }

    fun changeStructure(update: (CourseDraft) -> CourseDraft) {
        draft = update(draft)
        errors = emptyMap()
        formError = null
    }

    fun updateModule(index: Int, update: (ModuleDraft) -> ModuleDraft) {
        draft = draft.copy(modules = draft.modules.mapIndexed { i, m -> if (i == index) update(m) else m })
    }

    fun updateLesson(module: Int, lesson: Int, update: (LessonDraft) -> LessonDraft) {
        updateModule(module) { m ->
            m.copy(lessons = m.lessons.mapIndexed { j, l -> if (j == lesson) update(l) else l })
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
    ) {
        ScreenHeader(
            title = "Novo curso",
            subtitle = "Pelo menos ${CourseDraftRules.MIN_MODULES} módulos, cada um com suas aulas",
            backgroundColor = EducaColors.Blue,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            SectionTitle("Sobre o curso")
            FormField(
                value = draft.title,
                onValueChange = { draft = draft.copy(title = it); clear("title") },
                label = "Título do curso",
                error = errors["title"],
                tag = "course_title"
            )
            FormField(
                value = draft.description,
                onValueChange = { draft = draft.copy(description = it); clear("description") },
                label = "Descrição",
                error = errors["description"],
                tag = "course_description",
                singleLine = false
            )
            Text("Nível", color = EducaColors.TextColor, fontSize = 14.sp)
            CourseDraftRules.levels.forEachIndexed { i, level ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .selectable(
                            selected = draft.level == level,
                            onClick = { draft = draft.copy(level = level); clear("level") },
                            role = Role.RadioButton
                        )
                        .testTag("course_level_$i"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = draft.level == level, onClick = null)
                    Text(level, color = EducaColors.TextColor, fontSize = 15.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
            errors["level"]?.let { ErrorLine(it, "course_level_error") }

            Spacer(modifier = Modifier.height(16.dp))
            SectionTitle("Módulos e aulas")
            draft.modules.forEachIndexed { m, module ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, EducaColors.Border)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Módulo ${m + 1}",
                                modifier = Modifier.weight(1f),
                                color = EducaColors.Blue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            if (draft.modules.size > CourseDraftRules.MIN_MODULES) {
                                TextButton(
                                    onClick = {
                                        changeStructure { d -> d.copy(modules = d.modules.filterIndexed { i, _ -> i != m }) }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("remove_module_$m")
                                ) { Text("Remover módulo") }
                            }
                        }
                        FormField(
                            value = module.title,
                            onValueChange = { v -> updateModule(m) { it.copy(title = v) }; clear(CourseDraftRules.moduleKey(m)) },
                            label = "Nome do módulo",
                            error = errors[CourseDraftRules.moduleKey(m)],
                            tag = "module_title_$m"
                        )
                        module.lessons.forEachIndexed { l, lesson ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Aula ${l + 1}",
                                    modifier = Modifier.weight(1f),
                                    color = EducaColors.TextColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                if (module.lessons.size > 1) {
                                    TextButton(
                                        onClick = {
                                            changeStructure { d ->
                                                d.copy(modules = d.modules.mapIndexed { i, mod ->
                                                    if (i == m) mod.copy(lessons = mod.lessons.filterIndexed { j, _ -> j != l }) else mod
                                                })
                                            }
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("remove_lesson_${m}_$l")
                                    ) { Text("Remover aula") }
                                }
                            }
                            FormField(
                                value = lesson.title,
                                onValueChange = { v ->
                                    updateLesson(m, l) { it.copy(title = v) }
                                    clear(CourseDraftRules.lessonTitleKey(m, l))
                                },
                                label = "Título da aula",
                                error = errors[CourseDraftRules.lessonTitleKey(m, l)],
                                tag = "lesson_title_${m}_$l"
                            )
                            FormField(
                                value = lesson.content,
                                onValueChange = { v ->
                                    updateLesson(m, l) { it.copy(content = v) }
                                    clear(CourseDraftRules.lessonContentKey(m, l))
                                },
                                label = "Conteúdo da aula",
                                error = errors[CourseDraftRules.lessonContentKey(m, l)],
                                tag = "lesson_content_${m}_$l",
                                singleLine = false
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                changeStructure { d ->
                                    d.copy(modules = d.modules.mapIndexed { i, mod ->
                                        if (i == m) mod.copy(lessons = mod.lessons + LessonDraft()) else mod
                                    })
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_lesson_$m"),
                            shape = RoundedCornerShape(50)
                        ) { Text("Adicionar aula") }
                    }
                }
            }
            errors["modules"]?.let { ErrorLine(it, "course_modules_error") }
            OutlinedButton(
                onClick = { changeStructure { d -> d.copy(modules = d.modules + ModuleDraft()) } },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_module"),
                shape = RoundedCornerShape(50)
            ) { Text("Adicionar módulo") }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    focusManager.clearFocus()
                    val found = CourseDraftRules.errors(draft)
                    errors = found
                    if (found.isNotEmpty()) {
                        formError = "Corrija os campos destacados (${found.size})."
                    } else {
                        saving = true
                        scope.launch {
                            val error = onSave(draft)
                            saving = false
                            if (error == null) onSaved() else formError = error
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("course_save"),
                shape = RoundedCornerShape(50)
            ) {
                Text(if (saving) "Salvando..." else "Salvar curso", fontSize = 15.sp)
            }
            formError?.let { MessageBox(it, isError = true, tag = "course_message") }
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
private fun ErrorLine(text: String, tag: String) {
    Text(
        text = text,
        color = EducaColors.ErrorText,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 8.dp).testTag(tag)
    )
}
