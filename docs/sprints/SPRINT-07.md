# SPRINT 07 — Final Integration, Quality & Delivery

**Projeto:** EducaTech Interativo
**Equipe:** Team 10
**Integrantes:** Leonardo Miranda e Bruno Zequini

## 1. Objetivo

Integrar o produto acumulado (Sprints 01–06), corrigir defeitos, validar o aplicativo completo e preparar a entrega final.

## 2. Especificação

Consultar [`docs/specs/SPEC-007.md`](docs/specs/SPEC-007.md).

## 3. Revisão das especificações anteriores

> Preencher a coluna **Status** com PASS ou FAIL somente após executar o app.

| Especificação | Funcionalidade principal | Status | Evidência |
| --- | --- | --- | --- |
| SPEC-001 | Primeira tela (nome, frase, botão) | PASS/FAIL | `evidence/sprint-07/final-home.png` |
| SPEC-002 | Mostrar/ocultar “Como funciona?” | PASS/FAIL | `evidence/sprint-07/final-validation.md` (cenário 4) |
| SPEC-003 | Navegação Welcome → Home (+ Cursos) | PASS/FAIL | `final-validation.md` (cenários 3 e 8) |
| SPEC-004 | Formulário de nome com validação | PASS/FAIL | `final-validation.md` (cenário 5) |
| SPEC-005 | Nome persistido com DataStore | PASS/FAIL | `final-validation.md` (cenário 6) |
| SPEC-006 | Lembrete de estudo por notificação | PASS/FAIL | `evidence/sprint-07/final-feature.png` |
| SPEC-007 | Qualidade final | PASS/FAIL | `evidence/sprint-07/final-validation.md` |

Um FAIL encontrado deve ser corrigido ou registrado em **Limitações conhecidas**.

## 4. Correções e melhorias desta Sprint

| Tipo | Descrição | Arquivo |
|---|---|---|
| Correção | Toques repetidos na seta de voltar podiam remover mais de uma tela da pilha; agora só volta se a tela atual for a esperada | `navigation/AppNavigation.kt` |
| Correção | Falha de leitura do DataStore podia encerrar o app; agora o app usa valor vazio | `data/StudentPreferencesRepository.kt` |
| Correção | Falha ao gravar o nome agora mostra mensagem em vez de encerrar | `screens/HomeScreen.kt` |
| Usabilidade | Botão mostra “Salvando...” e fica desabilitado durante o salvamento; teclado é fechado | `screens/HomeScreen.kt` |
| Usabilidade | Telas inicial, principal e de curso com rolagem (conteúdo não fica cortado) | `screens/*.kt` |
| Usabilidade | Conteúdo respeita barra de status, barra de navegação e teclado | `MainActivity.kt` |
| Usabilidade | Estado de “Como funciona?” mantido ao girar a tela | `screens/WelcomeScreen.kt` |
| Consistência | Paleta de cores única para todas as telas | `ui/theme/Theme.kt` |
| Consistência | “Iniciar” como botão principal; “Conhecer o EducaTech” como secundário | `screens/WelcomeScreen.kt` |
| Feedback | Questionários e Missões marcados como “Em breve”; aulas bloqueadas/indisponíveis exibem mensagem | `screens/HomeScreen.kt`, `screens/CourseDetailScreen.kt` |
| Integração | Telas “Cursos” e “Detalhe do curso” baseadas no protótipo do Figma | `screens/CoursesScreen.kt`, `screens/CourseDetailScreen.kt`, `data/CourseCatalog.kt` |
| Repositório | `.gitignore` para não enviar `build/`, `.gradle/`, `.idea/`, `local.properties` | `.gitignore` |

## 5. Teste de regressão

Executado a partir de uma abertura limpa. Resultados registrados em [`evidence/sprint-07/final-validation.md`](evidence/sprint-07/final-validation.md).

## 6. Limitações conhecidas

- Questionários, missões (mini game) e o sistema de XP ainda não estão implementados; aparecem como “Em breve”.
- As videoaulas ainda não existem; tocar na aula disponível mostra um aviso.
- O conteúdo dos cursos (títulos de módulos e aulas) é fixo no código.
- O lembrete é enviado na hora; ainda não há agendamento por horário.
- Não há login nem cadastro; o único dado salvo é o nome de exibição.

## 7. Rastreabilidade (requisito → código)

| Requisito | Onde está no código |
|---|---|
| SPEC-001 / SPEC-002 | `screens/WelcomeScreen.kt` (`mostrarInfo`) |
| SPEC-003 | `navigation/AppNavigation.kt` (`Routes`, `NavHost`) |
| SPEC-004 | `screens/HomeScreen.kt` (validação no `onClick` de “Salvar nome”) |
| SPEC-005 | `data/StudentPreferencesRepository.kt` + `HomeScreen.kt` (`collectAsState`, `saveStudentName`) |
| SPEC-006 | `notifications/StudyReminderNotifier.kt` + `screens/StudyReminderCard.kt` |
| SPEC-007 | `ui/theme/Theme.kt`, `MainActivity.kt`, correções listadas na seção 4 |

## 8. Demonstração final

Cada integrante apresenta ao menos uma parte seguindo: Problema → Objetivo do produto → SPEC → Implementação → Validação → Evidência.

| Integrante | Parte apresentada |
|---|---|
| Leonardo Miranda | A definir |
| Bruno Zequini | A definir |

## 9. Uso de LLM

| Item | Resposta da equipe |
|---|---|
| LLM/ferramenta utilizada | Claude (Anthropic) |
| Tarefa apoiada pela ferramenta | Integração final do projeto, correção de defeitos, telas de cursos a partir do Figma e documentação |
| Principal sugestão recebida | Proteger a navegação de toques repetidos, tratar erros do DataStore e unificar a paleta de cores |
| O que a equipe mudou manualmente | A preencher após revisar o código |
| Como o resultado foi validado | A preencher após executar os cenários de regressão no Android Studio |

## 10. Definition of Done

- [ ] SPEC-007 completa.
- [ ] Teste de regressão executado.
- [ ] Problemas críticos corrigidos ou documentados.
- [ ] README completo.
- [ ] Evidências finais reais e completas.
- [ ] Repositório limpo.
- [ ] Uso de IA documentado.
- [ ] PR final enviado até 23/11/2026.

## 11. Submissão

- **Branch:** `team-10/sprint-07`
- **Título do PR:** `[Sprint 07] Team 10 — Final Integration, Quality & Delivery`
- **Base repository:** `brenofeliix/mobile-development-2026-2` — **base branch:** `main`
