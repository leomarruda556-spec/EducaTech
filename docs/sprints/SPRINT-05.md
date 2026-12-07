# SPRINT 05 — Local Persistence & Data

**Projeto:** EducaTech Interativo  
**Equipe:** Team 10  
**Integrantes:** Leonardo Miranda e Bruno Zequini

## Objetivo
Persistir localmente o nome informado pelo estudante na Sprint 04, permitindo recuperá-lo quando o aplicativo for aberto novamente.

## Mecanismo selecionado
Foi selecionado o **Preferences DataStore**. O dado desta Sprint é um único valor simples, usado como nome de exibição. Não há necessidade de consultas, relacionamentos ou gerenciamento de uma coleção de registros; portanto, Room seria uma solução desnecessariamente complexa para este requisito.

## Modelo de dados
- Chave: `student_name`
- Tipo: `String`
- Conteúdo: nome validado e sem espaços excedentes no início ou no fim.
- Atualização: um novo nome substitui o anterior.

## Fluxo de gravação
1. O estudante digita o nome na tela inicial.
2. A interface remove espaços excedentes e valida o conteúdo.
3. Se o nome for válido, a interface chama o repositório.
4. O repositório grava o valor no Preferences DataStore.

## Fluxo de leitura
1. A tela observa o fluxo `studentName` exposto pelo repositório.
2. O DataStore fornece o valor salvo.
3. A interface atualiza o campo e a saudação com o nome recuperado.

## Separação de responsabilidades
A tela Compose mantém a apresentação, os campos e os eventos do usuário. `StudentPreferencesRepository` concentra as operações de leitura e gravação. O armazenamento é fornecido pelo DataStore, evitando colocar a lógica de persistência diretamente no evento do botão.

## Validação e evidências
**A preencher pela equipe após executar no Android Studio:**
- [ ] Aplicativo compilou e executou.
- [ ] Nome válido foi salvo.
- [ ] Nome persistiu após encerrar e reabrir o aplicativo.
- [ ] Campo vazio e nome curto continuam sendo rejeitados.
- [ ] Funcionalidades das Sprints anteriores foram verificadas.
- [ ] `data-created.png` foi adicionada.
- [ ] `data-restored.png` foi adicionada.

Não marcar os itens acima como concluídos antes de realizar os testes no aplicativo real.

## Uso de LLM
| Item | Resposta da equipe |
|---|---|
| LLM/ferramenta utilizada | ChatGPT |
| Tarefa apoiada | Comparar DataStore e Room para o requisito e elaborar uma implementação inicial |
| Principal sugestão recebida | Usar Preferences DataStore para persistir o nome simples do estudante |
| Alterações manuais da equipe | A preencher após revisar e integrar o código |
| Como o resultado foi validado | A preencher após executar os testes no Android Studio |

A equipe deve revisar o código, compreender o fluxo de dados e registrar apenas validações que realmente realizou.

## Submissão
- **Branch:** `team-10/sprint-05`
- **Título do PR:** `[Sprint 05] Team 10 — Local Persistence & Data`
- **Base repository:** `brenofeliix/mobile-development-2026-2`
- **Base branch:** `main`
- **Compare branch:** `team-10/sprint-05`

Não realizar merge do próprio PR. A revisão e o merge são responsabilidade do professor.
