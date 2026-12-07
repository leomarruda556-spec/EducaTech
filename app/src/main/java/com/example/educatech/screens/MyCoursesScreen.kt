package com.example.educatech.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.data.TeacherCourse
import com.example.educatech.ui.theme.EducaColors

/**
 * Área exclusiva do professor: lista os cursos que ele cadastrou e permite cadastrar novos.
 * Os cursos ficam "em análise" e só aparecem para os alunos depois da aprovação.
 */
@Composable
fun MyCoursesScreen(
    courses: List<TeacherCourse>,
    loading: Boolean,
    loadError: String?,
    onNewCourse: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
    ) {
        ScreenHeader(
            title = "Meus cursos",
            subtitle = "Cadastre quantos cursos quiser, na área que escolher",
            backgroundColor = EducaColors.Blue,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Button(
                onClick = onNewCourse,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("my_courses_new"),
                shape = RoundedCornerShape(50)
            ) {
                Text("Cadastrar novo curso", fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Cada curso tem pelo menos 5 módulos. Depois de salvo, ele fica em análise " +
                    "e só aparece para os alunos após a aprovação da equipe EducaTech.",
                color = EducaColors.MutedText,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            when {
                loading -> Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.testTag("my_courses_loading"))
                }
                loadError != null -> {
                    Text(loadError, color = EducaColors.ErrorText, modifier = Modifier.testTag("my_courses_error"))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onRetry, modifier = Modifier.height(48.dp)) { Text("Tentar novamente") }
                }
                courses.isEmpty() -> Text(
                    text = "Você ainda não cadastrou cursos.",
                    color = EducaColors.TextColor,
                    fontSize = 15.sp,
                    modifier = Modifier.testTag("my_courses_empty")
                )
                else -> courses.forEach { course -> TeacherCourseCard(course) }
            }
        }
    }
}

@Composable
private fun TeacherCourseCard(course: TeacherCourse) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .testTag("my_course_${course.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, EducaColors.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = course.title,
                    modifier = Modifier.weight(1f),
                    color = EducaColors.Blue,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                val underReview = course.status == TeacherCourse.STATUS_UNDER_REVIEW
                Text(
                    text = if (underReview) "Em análise" else "Publicado",
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (underReview) EducaColors.WarningBg else EducaColors.SuccessBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    color = if (underReview) EducaColors.WarningText else EducaColors.SuccessText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = course.description, color = EducaColors.TextColor, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${course.level} · ${course.modules.size} módulos · ${course.lessonCount} aulas",
                color = EducaColors.MutedText,
                fontSize = 13.sp
            )
        }
    }
}
