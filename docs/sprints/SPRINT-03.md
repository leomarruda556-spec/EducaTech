# SPRINT 03 — Navigation & Multiple Screens

## Equipe
- **Time:** team-10
- **Integrantes:** Leonardo Miranda e Bruno Zequini
- **Produto:** EducaTech Interativo

## 1. Objetivo

Evoluir o EducaTech de uma tela única para um aplicativo com duas telas conectadas por navegação.

## 2. Fluxo escolhido

**Tela inicial (Welcome) → Tela principal (Home).**

Na tela inicial, o usuário toca em **“Iniciar”** e é direcionado à tela principal. A tela principal apresenta uma mensagem de boas-vindas e as três áreas previstas para o produto: aulas, questionários e missões.

O botão voltar do Android deve retornar à tela inicial.

## 3. Organização da implementação

- `MainActivity.kt`: ponto de entrada da aplicação.
- `navigation/AppNavigation.kt`: configuração do `NavController`, `NavHost` e rotas.
- `screens/WelcomeScreen.kt`: tela inicial e interação de mostrar/ocultar informações da Sprint 02.
- `screens/HomeScreen.kt`: segunda tela do aplicativo.

## 4. Escopo

Esta Sprint implementa duas telas e a navegação entre elas. A tela principal é apenas uma apresentação das áreas do aplicativo. Aulas, questionários, missões, autenticação e banco de dados funcionais continuam fora do escopo.

## 5. Especificação

Consultar [`docs/specs/SPEC-003.md`](docs/specs/SPEC-003.md).

## 6. Evidências

Após executar o aplicativo, adicionar:
- `evidence/sprint-03/screen-a.png`: tela inicial.
- `evidence/sprint-03/screen-b.png`: tela principal após tocar em “Iniciar”.

## 7. Uso de ferramenta de IA

| Item | Resposta |
|---|---|
| Ferramenta utilizada | ChatGPT |
| Tarefa apoiada pela ferramenta | Apoio na organização da navegação, documentação e exemplo de implementação |
| Principal sugestão recebida | Criar o fluxo Welcome → Home com Navigation Compose |
| O que a equipe mudou manualmente | Preencher após revisar e ajustar a implementação |
| Como o resultado foi validado | Preencher após executar o fluxo no Android Studio |

## 8. Validação

- [ ] `SPEC-003.md` revisado.
- [ ] Existem pelo menos duas telas significativas.
- [ ] Navigation Compose está configurado.
- [ ] O botão “Iniciar” navega para Home.
- [ ] A tela Home apresenta seu conteúdo.
- [ ] O botão voltar retorna à tela anterior.
- [ ] A interação da Sprint 02 continua funcionando na tela inicial.
- [ ] Aplicativo compila e executa sem falhas.
- [ ] Capturas das duas telas adicionadas.
- [ ] Integrantes conseguem explicar o grafo de navegação.
- [ ] Commits e Pull Request realizados conforme as instruções.
