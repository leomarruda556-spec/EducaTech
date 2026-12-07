package com.example.educatech.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.data.Course
import com.example.educatech.data.CourseCatalog
import com.example.educatech.data.CourseModule
import com.example.educatech.data.ProgressRules
import com.example.educatech.ui.theme.EducaColors

/**
 * Detalhe do curso: módulos e aulas com liberação progressiva.
 * completed = índices das aulas já concluídas pelo usuário.
 */
@Composable
fun CourseDetailScreen(
    course: Course?,
    completed: Set<Int>,
    loading: Boolean,
    loadError: String?,
    onLessonClick: (lessonIndex: Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    if (course == null) {
        CourseNotFound(onBack = onBack)
    } else {
        CourseDetailContent(course, completed, loading, loadError, onLessonClick, onRetry, onBack)
    }
}

@Composable
private fun CourseDetailContent(
    course: Course,
    completed: Set<Int>,
    loading: Boolean,
    loadError: String?,
    onLessonClick: (lessonIndex: Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    var expandedModule by rememberSaveable { mutableIntStateOf(-1) }
    val context = LocalContext.current
    val totalLessons = CourseCatalog.modules.size * ProgressRules.LESSONS_PER_MODULE
    // Abre o módulo atual (o último liberado) na primeira exibição.
    val currentModule = CourseCatalog.modules.lastOrNull {
        ProgressRules.isModuleUnlocked(completed, it.number)
    }?.number ?: 1
    val openModule = if (expandedModule == -1) currentModule else expandedModule

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
    ) {
        ScreenHeader(
            title = course.title,
            subtitle = "${completed.size} de $totalLessons aulas concluídas",
            backgroundColor = Color(course.colorHex),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                loading -> Text("Carregando seu progresso...", color = EducaColors.MutedText)
                loadError != null -> {
                    Text(loadError, color = EducaColors.ErrorText, modifier = Modifier.testTag("course_error"))
                    Button(onClick = onRetry) { Text("Tentar novamente") }
                }
                else -> CourseCatalog.modules.forEach { module ->
                    val unlocked = ProgressRules.isModuleUnlocked(completed, module.number)
                    ModuleCard(
                        course = course,
                        module = module,
                        unlocked = unlocked,
                        completed = completed,
                        expanded = unlocked && openModule == module.number,
                        onToggle = {
                            if (unlocked) {
                                expandedModule = if (openModule == module.number) 0 else module.number
                            } else {
                                Toast.makeText(
                                    context,
                                    "Conclua todas as aulas do módulo anterior para liberar este.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onLessonClick = onLessonClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(
    course: Course,
    module: CourseModule,
    unlocked: Boolean,
    completed: Set<Int>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onLessonClick: (Int) -> Unit
) {
    val courseColor = Color(course.colorHex)
    val done = ProgressRules.completedInModule(completed, module.number)

    Card(
        modifier = Modifier.fillMaxWidth().testTag("module_${module.number}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, EducaColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onToggle)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) courseColor else Color(0xFFE5E7EB)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = module.number.toString(),
                    color = if (unlocked) Color.White else EducaColors.MutedText,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Módulo ${module.number} · $done/${ProgressRules.LESSONS_PER_MODULE} aulas",
                    color = EducaColors.MutedText,
                    fontSize = 12.sp
                )
                Text(
                    text = module.title,
                    color = if (unlocked) EducaColors.TextColor else EducaColors.MutedText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (unlocked) {
                Text(text = if (expanded) "▲" else "▼", color = EducaColors.MutedText, fontSize = 14.sp)
            } else {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Módulo ${module.number} bloqueado",
                    tint = EducaColors.MutedText
                )
            }
        }

        if (expanded) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                (1..ProgressRules.LESSONS_PER_MODULE).forEach { lesson ->
                    val index = ProgressRules.lessonIndex(module.number, lesson)
                    LessonRow(
                        index = index,
                        lessonNumber = lesson,
                        title = CourseCatalog.lessonTitle(index),
                        isDone = index in completed,
                        available = ProgressRules.isLessonUnlocked(completed, index),
                        color = courseColor,
                        onClick = { onLessonClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonRow(
    index: Int,
    lessonNumber: Int,
    title: String,
    isDone: Boolean,
    available: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val rowModifier = if (available) Modifier.clickable(onClick = onClick) else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_$index")
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(rowModifier)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Aula $lessonNumber — $title",
                color = if (available) EducaColors.TextColor else EducaColors.MutedText,
                fontSize = 14.sp,
                fontWeight = if (available) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = when {
                    isDone -> "Concluída"
                    available -> "Disponível"
                    else -> "Conclua a aula anterior"
                },
                color = EducaColors.MutedText,
                fontSize = 12.sp
            )
        }
        Icon(
            imageVector = when {
                isDone -> Icons.Filled.CheckCircle
                available -> Icons.Filled.PlayArrow
                else -> Icons.Filled.Lock
            },
            contentDescription = when {
                isDone -> "Aula concluída"
                available -> "Abrir aula"
                else -> "Aula bloqueada"
            },
            tint = when {
                isDone -> EducaColors.SuccessText
                available -> color
                else -> EducaColors.MutedText
            }
        )
    }
}

@Composable
private fun CourseNotFound(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Curso não encontrado",
            color = EducaColors.TextColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Não foi possível abrir este curso. Volte e escolha outro.",
            color = EducaColors.MutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack) { Text("Voltar") }
    }
}
