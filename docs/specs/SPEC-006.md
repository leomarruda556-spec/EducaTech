# SPEC-006 — Lembrete de estudo por notificação

## 1. Contexto

Na Sprint 01, o problema definido para o EducaTech Interativo foi a dificuldade de manter uma rotina de estudos e praticar os conteúdos. Um lembrete no próprio aparelho ajuda o estudante a voltar ao aplicativo.

## 2. Integração escolhida

**Recurso do dispositivo: notificações do Android** (`NotificationManager`/`NotificationCompat`), com a permissão `POST_NOTIFICATIONS` exigida a partir do Android 13 (API 33).

Não há serviço externo, chave de API ou dado enviado para fora do aparelho.

## 3. Fronteira da integração

| Item | Descrição |
|---|---|
| Recurso usado | Sistema de notificações do Android |
| Por que o produto precisa | Lembrar o estudante de continuar os estudos (rotina) |
| O que o app solicita/envia | Permissão de notificação (Android 13+) e uma notificação com título e texto |
| O que o app recebe | Resposta do usuário ao pedido de permissão (concedida/negada) e o estado das notificações do app |
| O que pode falhar | Permissão negada; notificações do app ou do canal desativadas nas configurações; bloqueio pelo sistema |

## 4. Comportamento

- **Gatilho:** na tela principal, o usuário toca em **“Enviar lembrete agora”** no cartão “Lembrete de estudo”.
- **Permissão:** se a permissão ainda não foi concedida (Android 13+), o app abre o pedido do sistema.
- **Sucesso:** a notificação “Hora de estudar, {nome}!” aparece na barra de notificações (o nome vem do DataStore da Sprint 05; sem nome, o título é “Hora de estudar!”). O cartão mostra “Lembrete enviado! Confira a barra de notificações.” Tocar na notificação abre o aplicativo.
- **Permissão negada:** o cartão mostra uma mensagem explicando que sem a permissão não é possível enviar lembretes e oferece o botão **“Abrir configurações”**.
- **Notificações desativadas:** se o usuário desligou as notificações do app ou do canal, o cartão mostra um aviso e o botão **“Abrir configurações”**.
- **Falha do sistema:** se o envio for bloqueado, o cartão mostra uma mensagem de erro; o app não encerra.
- **Estado de carregamento:** não se aplica — a operação é local e imediata.

## 5. Requisitos funcionais

- **FR-01:** A tela principal deve apresentar o cartão “Lembrete de estudo” com o botão “Enviar lembrete agora”.
- **FR-02:** No Android 13+, o app deve solicitar a permissão de notificação antes do primeiro envio.
- **FR-03:** Com a permissão concedida, o app deve exibir uma notificação de lembrete.
- **FR-04:** O app deve exibir na tela o resultado da tentativa (enviado, permissão negada ou notificações desativadas).
- **FR-05:** Nos estados de permissão negada e notificações desativadas, o app deve oferecer acesso às configurações.
- **FR-06:** As funcionalidades das Sprints anteriores devem continuar funcionando.

## 6. Critérios de aceitação

- **AC-01:** SPEC-006 existe.
- **AC-02:** A integração é relevante ao objetivo do produto (rotina de estudos).
- **AC-03:** O toque em “Enviar lembrete agora” dispara a integração.
- **AC-04:** Com permissão concedida, a notificação aparece e a mensagem de sucesso é exibida.
- **AC-05:** Ao negar a permissão, a mensagem de permissão negada e o botão “Abrir configurações” são exibidos, sem falhas.
- **AC-06:** Nenhum segredo (chave, token, senha) está no código.
- **AC-07:** Navegação, formulário de nome e persistência continuam funcionando.
- **AC-08:** O aplicativo compila e executa.
- **AC-09:** Existem as evidências `integration-success.png` e `integration-alternative-state.png`.
- **AC-10:** A equipe consegue explicar o fluxo da integração.

## 7. Procedimento de validação

1. Instalar o app em um emulador com Android 13 ou superior.
2. Na tela principal, tocar em “Enviar lembrete agora”.
3. Tocar em **Permitir** no pedido do sistema.
4. Conferir a notificação e a mensagem de sucesso → capturar `integration-success.png`.
5. Desinstalar o app (ou remover a permissão em Configurações > Apps > EducaTech > Notificações) e repetir o passo 2.
6. Tocar em **Não permitir** → conferir a mensagem de permissão negada → capturar `integration-alternative-state.png`.

## 8. Privacidade e segurança

- O único dado usado é o nome de exibição já salvo localmente (Sprint 05).
- Nada é enviado à internet; não há chaves de API.
- A permissão é pedida apenas quando o usuário toca no botão, com o motivo visível no cartão.

## 9. Fora do escopo

Lembretes agendados (horário fixo/repetição), notificações push por servidor, configurações de horário e histórico de lembretes.
