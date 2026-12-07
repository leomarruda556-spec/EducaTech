# SPEC-003 — Navegação entre a tela inicial e a tela principal

## 1. Contexto

O EducaTech Interativo é um aplicativo voltado ao aprendizado de computação e programação por meio de aulas, questionários e missões.

## 2. Tarefa

Implementar duas telas Android e permitir que o usuário navegue da tela inicial para a tela principal utilizando Navigation Compose.

## 3. Telas e fluxo

- **Origem:** tela inicial (`welcome`), que apresenta o nome do aplicativo, slogan e botão “Iniciar”.
- **Ação:** o usuário toca no botão “Iniciar”.
- **Destino:** tela principal (`home`), que apresenta uma mensagem de boas-vindas e as áreas Aulas, Questionários e Missões.
- **Retorno:** o botão voltar do Android retorna à tela anterior.

## 4. Requisitos funcionais

- **FR-01:** O aplicativo deve possuir uma tela inicial.
- **FR-02:** O aplicativo deve possuir uma segunda tela principal.
- **FR-03:** A tela inicial deve disponibilizar o botão “Iniciar”.
- **FR-04:** Ao tocar em “Iniciar”, o aplicativo deve navegar para a rota `home`.
- **FR-05:** A tela principal deve apresentar as áreas Aulas, Questionários e Missões.
- **FR-06:** O usuário deve conseguir retornar à tela anterior pelo comportamento de voltar do Android.
- **FR-07:** A interação de mostrar/ocultar informações da Sprint 02 deve continuar disponível na tela inicial.

## 5. Critérios de aceitação

- **AC-01:** `SPEC-003.md` existe.
- **AC-02:** Duas telas distintas estão implementadas.
- **AC-03:** O projeto utiliza `NavController` e `NavHost` do Navigation Compose.
- **AC-04:** O toque em “Iniciar” abre a tela principal.
- **AC-05:** A tela principal exibe o conteúdo previsto.
- **AC-06:** O botão voltar retorna à tela inicial.
- **AC-07:** A interação da Sprint 02 continua funcionando na tela inicial.
- **AC-08:** O aplicativo compila e executa sem encerrar inesperadamente.
- **AC-09:** Existem capturas das duas telas em `evidence/sprint-03/`.
- **AC-10:** A equipe consegue explicar as rotas e o fluxo de navegação.

## 6. Restrições

- Utilizar Kotlin, Jetpack Compose e Navigation Compose.
- Separar as telas em funções ou arquivos Composable.
- Manter a implementação simples e limitada ao fluxo definido.
- Não implementar funcionalidades que não fazem parte desta Sprint.

## 7. Procedimento de validação

1. Executar o aplicativo.
2. Conferir a tela inicial e a interação de mostrar/ocultar informações.
3. Tocar em “Iniciar”.
4. Conferir se a tela principal é exibida.
5. Pressionar o botão voltar do Android.
6. Conferir se a tela inicial reaparece.
7. Repetir o fluxo e verificar se não há falhas.
8. Salvar as capturas `screen-a.png` e `screen-b.png`.

## 8. Fora do escopo

- Login e cadastro reais.
- Recuperação de senha.
- Banco de dados.
- Aulas e vídeos funcionais.
- Questionários interativos.
- Sistema de XP e ranking.
- Comunidades e chat.
- Navegação para detalhes de cursos ou módulos.
