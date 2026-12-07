# SPEC-004 — Formulário de nome e validação

## 1. Contexto

O EducaTech Interativo é um aplicativo voltado ao aprendizado de computação e programação. Na tela principal, o usuário poderá informar seu nome para personalizar a saudação.

## 2. Tarefa

Criar um formulário simples na tela principal para receber o nome do usuário, validar o valor informado e apresentar um resultado visível.

## 3. Campos

| Campo | Obrigatório | Regra |
|---|---|---|
| Nome | Sim | Não pode estar vazio e deve conter pelo menos 3 caracteres após remover espaços nas extremidades |

## 4. Requisitos funcionais

- **FR-01:** A tela principal deve apresentar um campo de texto para o nome.
- **FR-02:** O valor digitado deve ser armazenado em estado da interface.
- **FR-03:** Deve existir um botão para enviar o nome.
- **FR-04:** O aplicativo deve rejeitar valores vazios ou com menos de 3 caracteres.
- **FR-05:** Quando o valor for inválido, o aplicativo deve apresentar uma mensagem de erro visível.
- **FR-06:** Quando o valor for válido, o aplicativo deve aceitar o nome e apresentar uma saudação personalizada.

## 5. Critérios de aceitação

- **AC-01:** `SPEC-004.md` existe.
- **AC-02:** O formulário de nome aparece na tela principal.
- **AC-03:** O campo utiliza estado do Jetpack Compose.
- **AC-04:** Enviar o campo vazio apresenta uma mensagem solicitando o nome.
- **AC-05:** Enviar um nome com 1 ou 2 caracteres apresenta uma mensagem informando o mínimo de 3 caracteres.
- **AC-06:** Enviar um nome com 3 ou mais caracteres, desconsiderando espaços nas extremidades, é aceito.
- **AC-07:** Após a entrada válida, uma saudação com o nome informado aparece.
- **AC-08:** As telas e navegação das Sprints anteriores continuam funcionando.
- **AC-09:** O aplicativo compila e executa sem encerrar inesperadamente.
- **AC-10:** Existem evidências dos cenários válido e inválido.

## 6. Restrições

- Utilizar Kotlin e Jetpack Compose.
- Utilizar estado da interface para controlar o texto digitado e o resultado da validação.
- Não implementar armazenamento permanente ou autenticação nesta Sprint.
- A validação deve seguir as regras definidas neste documento.

## 7. Procedimento de validação

1. Abrir o aplicativo e navegar até a tela principal.
2. Deixar o campo vazio e tocar em “Salvar nome”.
3. Verificar se aparece a mensagem de erro.
4. Digitar um nome com menos de 3 caracteres e repetir o envio.
5. Verificar se a mensagem de tamanho mínimo aparece.
6. Digitar um nome com pelo menos 3 caracteres e tocar em “Salvar nome”.
7. Verificar se a saudação personalizada aparece.
8. Salvar capturas dos cenários inválido e válido em `evidence/sprint-04/`.

## 8. Fora do escopo

- Criação de conta e login.
- Validação de e-mail ou senha.
- Armazenamento permanente do nome.
- Banco de dados ou servidor.
- Edição de perfil.
- Outras funcionalidades de cursos, questionários, XP ou comunidades.
