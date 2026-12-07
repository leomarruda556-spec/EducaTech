package com.example.educatech.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatech.ui.theme.EducaColors

/**
 * Tela principal, exibida depois do login.
 * Mostra a saudação, as áreas do aplicativo, a situação do cadastro (para professores)
 * e o lembrete de estudo.
 */
@Composable
fun HomeScreen(
    name: String,
    isTeacher: Boolean,
    onOpenCourses: () -> Unit,
    onLogout: () -> Unit,
    onOpenMyCourses: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EducaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (name.isBlank()) "Olá!" else "Olá, ${name.substringBefore(' ')}!",
                modifier = Modifier.weight(1f).testTag("home_greeting"),
                color = EducaColors.Blue,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onLogout, modifier = Modifier.heightIn(min = 48.dp).testTag("home_logout")) {
                Text("Sair")
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isTeacher) "Conta de professor" else "Sua jornada de aprendizagem começa aqui.",
            color = EducaColors.TextColor,
            fontSize = 16.sp
        )

        if (isTeacher) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().testTag("home_teacher_status"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EducaColors.WarningBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Cadastro de professor em análise",
                        color = EducaColors.WarningText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Seus dados foram recebidos. Você já pode cadastrar cursos; eles " +
                            "aparecem para os alunos depois da análise da equipe EducaTech.",
                        color = EducaColors.WarningText,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        if (isTeacher) {
            HomeFeature(
                title = "Meus cursos",
                description = "Cadastre seus cursos, com módulos e aulas, e acompanhe a análise.",
                actionLabel = "Gerenciar meus cursos ›",
                tag = "home_my_courses",
                onClick = onOpenMyCourses
            )
        }
        HomeFeature(
            title = "Cursos",
            description = "Escolha um curso e avance pelos módulos e aulas.",
            actionLabel = "Ver cursos ›",
            tag = "home_courses",
            onClick = onOpenCourses
        )
        HomeFeature(
            title = "Avaliações dos módulos",
            description = "Prova de até 10 perguntas ou mini game ao final de cada módulo.",
            badge = "Em breve",
            tag = "home_quizzes"
        )
        HomeFeature(
            title = "Conquistas",
            description = "XP, progresso e certificados de conclusão.",
            badge = "Em breve",
            tag = "home_achievements"
        )

        Spacer(modifier = Modifier.height(14.dp))
        StudyReminderCard(studentName = name.substringBefore(' '))
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun HomeFeature(
    title: String,
    description: String,
    tag: String,
    badge: String? = null,
    actionLabel: String? = null,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(shape)
            .then(clickModifier)
            .testTag(tag),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, EducaColors.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    color = EducaColors.Blue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (badge != null) {
                    Text(
                        text = badge,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(EducaColors.LightBlue)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        color = EducaColors.DarkBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = description, color = EducaColors.TextColor, fontSize = 14.sp)
            if (actionLabel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = actionLabel,
                    color = EducaColors.Blue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
