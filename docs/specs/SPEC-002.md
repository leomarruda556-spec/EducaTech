# SPEC-002 — Mostrar e ocultar informações na tela inicial

## 1. Contexto

O EducaTech Interativo é um aplicativo para apoiar o aprendizado de computação e programação por meio de aulas, questionários e missões.

## 2. Tarefa

Adicionar à tela inicial uma interação que permita ao usuário mostrar e ocultar uma explicação breve sobre o funcionamento do aplicativo.

## 3. Estado inicial

- A variável `mostrarInfo` inicia com o valor `false`.
- As informações adicionais começam ocultas.
- O botão apresenta o texto “Conhecer o EducaTech”.

## 4. Requisitos funcionais

- **FR-01:** A tela deve apresentar um botão para mostrar as informações do aplicativo.
- **FR-02:** Ao tocar no botão, o aplicativo deve alterar o estado responsável pela exibição das informações.
- **FR-03:** Quando o estado estiver ativo, a tela deve apresentar três etapas: aulas, questionários e missões.
- **FR-04:** Quando o usuário tocar novamente no botão, as informações devem ser ocultadas.
- **FR-05:** O texto do botão deve indicar a ação disponível: “Conhecer o EducaTech” ou “Ocultar informações”.

## 5. Critérios de aceitação

- **AC-01:** Ao iniciar o aplicativo, as informações adicionais não aparecem.
- **AC-02:** O botão “Conhecer o EducaTech” fica visível no estado inicial.
- **AC-03:** Ao tocar no botão, as três etapas aparecem na tela.
- **AC-04:** Após a interação, o texto do botão muda para “Ocultar informações”.
- **AC-05:** Ao tocar novamente, as informações desaparecem.
- **AC-06:** O texto do botão volta para “Conhecer o EducaTech”.
- **AC-07:** A interação pode ser repetida sem causar falhas.
- **AC-08:** A tela e os elementos da Sprint 01 continuam presentes.
- **AC-09:** O aplicativo compila e executa sem encerrar inesperadamente.

## 6. Restrições

- Utilizar Kotlin e Jetpack Compose.
- Utilizar estado observável com `remember` e `mutableStateOf`, ou abordagem equivalente explicada pela equipe.
- Manter a interação limitada à tela inicial.
- Não implementar navegação, autenticação ou persistência de dados nesta Sprint.

## 7. Procedimento de validação

1. Executar o aplicativo.
2. Capturar a tela no estado inicial.
3. Tocar em “Conhecer o EducaTech”.
4. Verificar se as três etapas aparecem e se o texto do botão muda.
5. Tocar em “Ocultar informações”.
6. Verificar se as informações desaparecem e se o texto original do botão retorna.
7. Repetir a interação e confirmar que o aplicativo continua funcionando.
8. Salvar as capturas de antes e depois em `evidence/sprint-02/`.

## 8. Fora do escopo

- Login e cadastro.
- Navegação para outras telas.
- Banco de dados.
- Aulas e vídeos funcionais.
- Questionários com correção de respostas.
- Pontuação XP e ranking.
- Comunidades e chat.
