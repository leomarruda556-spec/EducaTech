# SPRINT 02 — State & User Interaction

## Equipe
- **Time:** team-10
- **Integrantes:** Leonardo Miranda e Bruno Zequini
- **Produto:** EducaTech Interativo

## 1. Interação escolhida

Nesta Sprint, a tela inicial do EducaTech terá um botão para mostrar ou ocultar uma breve apresentação de como o aplicativo funciona.

Ao tocar em **“Conhecer o EducaTech”**, o usuário verá três etapas da experiência: aulas, questionários e missões. Ao tocar novamente em **“Ocultar informações”**, esse conteúdo será escondido.

## 2. Estado e evento

- **Estado inicial:** `mostrarInfo = false`.
- **Evento:** toque no botão principal.
- **Mudança de estado:** o valor de `mostrarInfo` é alternado entre `true` e `false`.
- **Resultado visual:** o conteúdo explicativo aparece ou desaparece, e o texto do botão acompanha o estado.

O estado será controlado com `remember` e `mutableStateOf`, e a ação será tratada por `onClick`.

## 3. Escopo

Esta Sprint adiciona somente a interação de mostrar/ocultar informações na tela inicial. Não inclui navegação para login, autenticação, banco de dados ou implementação das aulas, questionários e missões.

## 4. Especificação

A especificação desta interação está em [`docs/specs/SPEC-002.md`](docs/specs/SPEC-002.md).

## 5. Evidências

Adicionar:
- `evidence/sprint-02/before-interaction.png`: tela antes de tocar no botão.
- `evidence/sprint-02/after-interaction.png`: tela depois de tocar no botão.

As capturas devem ser feitas após executar e validar o aplicativo no emulador ou dispositivo físico.

## 6. Uso de ferramenta de IA

| Item | Resposta |
|---|---|
| Ferramenta utilizada | ChatGPT |
| Tarefa apoiada pela ferramenta | Apoio na escolha da interação e elaboração inicial da especificação e do código |
| Principal sugestão recebida | Usar um estado Boolean para controlar a exibição das informações |
| O que a equipe mudou manualmente | Preencher após revisar e ajustar o código |
| Como o resultado foi validado | Preencher após executar os testes no Android Studio |

## 7. Validação

- [ ] `SPEC-002.md` revisado.
- [ ] Existe pelo menos um estado na interface.
- [ ] O toque no botão altera o estado.
- [ ] A interface reage visualmente à alteração.
- [ ] O conteúdo aparece no primeiro toque.
- [ ] O conteúdo desaparece no toque seguinte.
- [ ] A tela da Sprint 01 continua funcionando.
- [ ] Aplicativo compila e executa sem falhas.
- [ ] Capturas antes/depois adicionadas.
- [ ] Integrantes conseguem explicar o fluxo de estado.
- [ ] Commits e Pull Request realizados conforme as instruções.
