# SPRINT 04 — User Input, Forms & Validation

## Equipe
- **Time:** team-10
- **Integrantes:** Leonardo Miranda e Bruno Zequini
- **Produto:** EducaTech Interativo

## 1. Interação escolhida

Na tela principal, o usuário poderá informar seu nome para personalizar a saudação exibida pelo EducaTech.

O formulário possui um campo obrigatório para o nome e um botão **“Salvar nome”**.

## 2. Regras de validação

- O nome não pode ficar vazio.
- O nome deve possuir pelo menos 3 caracteres após remover espaços no início e no fim.
- Quando o valor for inválido, uma mensagem de orientação deve aparecer.
- Quando o valor for válido, o aplicativo aceita o nome e apresenta uma saudação personalizada.

## 3. Implementação

O valor digitado é controlado por estado do Compose (`remember` e `mutableStateOf`). A validação acontece quando o usuário toca no botão. A interface apresenta o erro ou a saudação conforme o resultado.

## 4. Escopo

Esta Sprint adiciona um formulário simples de nome na tela principal. Não inclui cadastro de conta, autenticação, armazenamento permanente ou banco de dados.

## 5. Especificação

Consultar [`docs/specs/SPEC-004.md`](docs/specs/SPEC-004.md).

## 6. Evidências

Após executar o aplicativo, adicionar:
- `evidence/sprint-04/valid-input.png`: nome válido e saudação apresentada.
- `evidence/sprint-04/invalid-input.png`: campo vazio ou nome com menos de 3 caracteres e mensagem de erro.

## 7. Uso de ferramenta de IA

| Item | Resposta |
|---|---|
| Ferramenta utilizada | ChatGPT |
| Tarefa apoiada pela ferramenta | Apoio na definição das regras de validação e elaboração inicial do formulário |
| Principal sugestão recebida | Validar o nome após o toque no botão e exibir feedback visível |
| O que a equipe mudou manualmente | Preencher após revisar e ajustar o código |
| Como o resultado foi validado | Preencher após executar os cenários válido e inválido no Android Studio |

## 8. Validação

- [ ] `SPEC-004.md` revisado.
- [ ] Campo de nome está visível na tela principal.
- [ ] Valor digitado é controlado por estado.
- [ ] Campo vazio apresenta mensagem de erro.
- [ ] Nome com menos de 3 caracteres apresenta mensagem de erro.
- [ ] Nome válido é aceito.
- [ ] Saudação personalizada é apresentada.
- [ ] Navegação das Sprints anteriores continua funcionando.
- [ ] Aplicativo compila e executa sem falhas.
- [ ] Capturas de entrada válida e inválida adicionadas.
- [ ] Integrantes conseguem explicar a validação.
- [ ] Commits e Pull Request realizados conforme as instruções.
