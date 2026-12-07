package com.example.educatech.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.data.Course
import com.example.educatech.data.CourseCatalog
import com.example.educatech.data.ProgressRules
import com.example.educatech.ui.theme.EducaColors

/**
 * Tela da aula. No protótipo, o conteúdo é de demonstração; na proposta do EducaTech,
 * cada aula é produzida pelo professor responsável pelo curso (texto e vídeo).
 */
@Composable
fun LessonScreen(
    course: Course,
    lessonIndex: Int,
    alreadyCompleted: Boolean,
    saving: Boolean,
    saveError: String?,
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    val module = ProgressRules.moduleOf(lessonIndex)
    val lessonNumber = ProgressRules.lessonInModuleOf(lessonIndex)
    val moduleTitle = CourseCatalog.modules.getOrNull(module - 1)?.title.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
    ) {
        ScreenHeader(
            title = "Aula $lessonNumber — ${CourseCatalog.lessonTitle(lessonIndex)}",
            subtitle = "${course.title} · Módulo $module: $moduleTitle",
            backgroundColor = Color(course.colorHex),
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, EducaColors.Border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Conteúdo da aula",
                        color = EducaColors.Blue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Esta é uma aula de demonstração. No EducaTech, cada aula é preparada " +
                            "pelo professor responsável pelo curso, com texto explicativo e videoaula, " +
                            "e o módulo termina com uma avaliação: prova de até 10 perguntas ou mini game.",
                        color = EducaColors.TextColor,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onComplete,
                enabled = !alreadyCompleted && !saving,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("lesson_complete"),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = when {
                        alreadyCompleted -> "Aula concluída"
                        saving -> "Salvando..."
                        else -> "Concluir aula"
                    },
                    fontSize = 16.sp
                )
            }
            if (saveError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(saveError, color = EducaColors.ErrorText, modifier = Modifier.testTag("lesson_error"))
            }
        }
    }
}
