# SPRINT 06 — External or Device Integration

**Projeto:** EducaTech Interativo
**Equipe:** Team 10
**Integrantes:** Leonardo Miranda e Bruno Zequini

## 1. Integração escolhida

**Notificações do Android** — o app envia um **lembrete de estudo** quando o usuário toca em “Enviar lembrete agora” na tela principal.

## 2. Relevância para o produto

O problema definido na Sprint 01 é a dificuldade de manter uma rotina de estudos. O lembrete usa um recurso do próprio aparelho para trazer o estudante de volta ao aplicativo. O título da notificação usa o nome salvo na Sprint 05 (“Hora de estudar, {nome}!”).

## 3. Fluxo de dados/capacidade

1. `StudyReminderCard` (tela) recebe o toque no botão.
2. Verifica a permissão com `StudyReminderNotifier.hasPermission()`.
3. Sem permissão (Android 13+): abre o pedido do sistema com `rememberLauncherForActivityResult(RequestPermission())`.
4. Com permissão: `StudyReminderNotifier.showReminder()` confere se as notificações estão ativas, monta a notificação com `NotificationCompat` e a publica no canal `study_reminders`.
5. A função devolve um `ReminderStatus` (`Sent`, `PermissionDenied`, `NotificationsDisabled` ou `Failed`), e a tela mostra a mensagem correspondente.

O canal de notificação é criado em `MainActivity` ao abrir o app.

## 4. Comportamento assíncrono

O pedido de permissão é assíncrono: a resposta do usuário chega depois, no callback do launcher, que atualiza o estado `status` e faz a interface recompor. A publicação da notificação é local e imediata, por isso não há estado de carregamento.

## 5. Tratamento de falhas

| Situação | O que o app faz |
|---|---|
| Permissão negada | Mensagem vermelha explicando o motivo + botão “Abrir configurações” |
| Notificações do app/canal desligadas | Aviso amarelo + botão “Abrir configurações” |
| Sistema bloqueia o envio (`SecurityException`) | Mensagem de erro; o app continua aberto |
| Tela de configurações indisponível | Abre a tela de detalhes do app como alternativa |

## 6. Privacidade e segurança

Nenhum dado sai do aparelho e não há chaves de API, tokens ou senhas no código. A permissão só é pedida após ação do usuário.

## 7. Especificação

Consultar [`docs/specs/SPEC-006.md`](docs/specs/SPEC-006.md).

## 8. Arquivos da implementação

- `app/src/main/java/com/example/educatech/notifications/StudyReminderNotifier.kt`
- `app/src/main/java/com/example/educatech/screens/StudyReminderCard.kt`
- `app/src/main/AndroidManifest.xml` (permissão `POST_NOTIFICATIONS`)
- `app/src/main/res/drawable/ic_stat_educatech.xml` (ícone da notificação)

## 9. Evidências

**A preencher pela equipe após executar no emulador:**

- [ ] `evidence/sprint-06/integration-success.png` — notificação exibida e mensagem de sucesso.
- [ ] `evidence/sprint-06/integration-alternative-state.png` — permissão negada e mensagem exibida.

## 10. Uso de LLM

| Item | Resposta da equipe |
|---|---|
| LLM/ferramenta utilizada | Claude (Anthropic) |
| Tarefa apoiada pela ferramenta | Escolha da integração e implementação inicial do lembrete por notificação |
| Principal sugestão recebida | Usar notificações locais (sem servidor e sem chave de API), tratando permissão negada e notificações desativadas |
| O que a equipe mudou manualmente | A preencher após revisar o código |
| Como o resultado foi validado | A preencher após executar os dois cenários no Android Studio |

## 11. Validação

- [ ] SPEC-006 revisada.
- [ ] O botão dispara a integração.
- [ ] Notificação exibida com a permissão concedida.
- [ ] Estado de permissão negada exibido corretamente.
- [ ] Funcionalidades anteriores continuam funcionando.
- [ ] Aplicativo compila e executa.
- [ ] Evidências adicionadas.
- [ ] Integrantes conseguem explicar o fluxo.
