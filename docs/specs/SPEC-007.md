# SPEC-007 — Qualidade final do EducaTech Interativo

## 1. Contexto

Esta especificação não adiciona uma funcionalidade nova importante. Ela define os requisitos de qualidade para a entrega final, integrando o que foi construído nas SPEC-001 a SPEC-006.

## 2. Fluxo de uso a ser validado

**Abertura → Tela inicial (Welcome) → Tela principal (Home) → Cursos → Detalhe do curso → voltar até a tela inicial.**

Na tela principal: formulário de nome (validação + DataStore) e lembrete de estudo (notificação).

## 3. Requisitos finais

### Abertura e navegação
- **FR-01:** O app abre na tela inicial sem encerrar inesperadamente.
- **FR-02:** “Iniciar” leva à tela principal; o cartão “Aulas” leva à lista de cursos; cada curso abre seu detalhe.
- **FR-03:** O botão voltar do Android e a seta de voltar do cabeçalho retornam sempre à tela anterior, sem pular telas (correção de toques repetidos).

### Estado e interação
- **FR-04:** “Conhecer o EducaTech” mostra/oculta as informações (SPEC-002), mantendo o estado ao girar a tela.
- **FR-05:** No detalhe do curso, o Módulo 1 abre/fecha; módulos bloqueados mostram aviso ao serem tocados.

### Entrada de dados
- **FR-06:** O formulário de nome mantém as regras da SPEC-004 (vazio e menos de 3 caracteres são rejeitados com mensagem).
- **FR-07:** Durante o salvamento, o botão mostra “Salvando...” e fica desabilitado; o teclado é fechado.

### Persistência
- **FR-08:** O nome válido é salvo e restaurado ao reabrir o app (SPEC-005).
- **FR-09:** Se o DataStore não puder ser lido ou gravado, o app mostra mensagem e não encerra.

### Integração
- **FR-10:** O lembrete funciona com permissão concedida e trata permissão negada e notificações desativadas (SPEC-006).

### Consistência visual e feedback
- **FR-11:** Todas as telas usam a mesma paleta de cores (definida em `ui/theme/Theme.kt`).
- **FR-12:** O conteúdo não fica sob a barra de status, a barra de navegação ou o teclado.
- **FR-13:** As telas com muito conteúdo rolam verticalmente.
- **FR-14:** Funcionalidades ainda não disponíveis (Questionários, Missões, videoaulas) são indicadas como “Em breve” ou com mensagem, nunca com botão sem resposta.
- **FR-15:** Um curso inexistente mostra o estado “Curso não encontrado” com opção de voltar.

## 4. Cenários de aceitação (regressão a partir de abertura limpa)

| # | Cenário | Resultado esperado |
|---|---|---|
| 1 | Abrir o app | Tela inicial exibida |
| 2 | Usar a tela inicial | Nome, frase, ilustração e botões visíveis |
| 3 | Navegar Welcome → Home → Cursos → Curso | Cada tela abre corretamente |
| 4 | Tocar em “Conhecer o EducaTech” duas vezes | Informações aparecem e somem |
| 5 | Salvar nome vazio, curto e válido | Erro, erro e saudação, respectivamente |
| 6 | Fechar completamente e reabrir | Nome restaurado na tela principal |
| 7 | Enviar lembrete (permitir / negar) | Notificação exibida / mensagem de permissão negada |
| 8 | Voltar de Curso → Cursos → Home → Welcome | Retorno tela a tela |
| 9 | Percorrer todo o fluxo | Nenhum encerramento inesperado |

## 5. Critérios de aceitação

- **AC-01:** SPEC-007 existe.
- **AC-02:** Todas as SPECs anteriores foram revisadas (tabela em `SPRINT-07.md`).
- **AC-03 a AC-09:** Os cenários 1 a 9 acima foram executados e registrados em `evidence/sprint-07/final-validation.md`.
- **AC-10:** Evidências finais completas (`final-home.png`, `final-feature.png`, `final-validation.md`).
- **AC-11:** README da equipe completo.
- **AC-12:** Sem segredos e sem pastas geradas (`build/`, `.gradle/`, `.idea/`, `local.properties`).
- **AC-13:** Requisitos rastreáveis até o código e as evidências.
- **AC-14:** Todos os integrantes conseguem explicar o projeto.

## 6. Fora do escopo

Questionários com correção, missões/mini game, sistema de XP, login, videoaulas, comunidades e chat.
