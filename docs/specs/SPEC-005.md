# SPEC-005 — Persistência local do nome do estudante

## 1. Contexto
Na Sprint 04, o estudante informa seu nome na tela inicial do EducaTech. Até então, esse dado existia apenas no estado temporário da interface e era perdido ao encerrar o aplicativo.

## 2. Objetivo
Permitir que o nome informado seja salvo localmente e recuperado nas próximas aberturas do aplicativo.

## 3. Dado persistido
| Campo | Tipo | Regra |
|---|---|---|
| student_name | String | Nome informado pelo estudante, após remoção de espaços no início e no fim; mínimo de 3 caracteres |

Não serão armazenados e-mail, senha, dados acadêmicos ou outros dados pessoais nesta Sprint.

## 4. Mecanismo escolhido
**Preferences DataStore**. O aplicativo precisa persistir apenas um valor simples (nome de exibição), sem consultas relacionais ou coleção de registros. Por isso, DataStore é mais adequado e simples que Room para este escopo.

## 5. Comportamento
- **Criar/atualizar:** após validar o nome e tocar em “Salvar nome”, o aplicativo grava `student_name` no DataStore.
- **Ler:** ao abrir a tela inicial, a interface observa o fluxo do DataStore e recupera o nome salvo.
- **Exibir:** quando existir nome salvo, a tela apresenta uma saudação personalizada.
- **Dado ausente:** se ainda não houver nome salvo, o campo permanece disponível para preenchimento.
- **Atualização:** salvar outro nome substitui o valor anterior.

## 6. Restrições
- Persistência somente local no dispositivo.
- Não há autenticação, sincronização em nuvem ou compartilhamento entre dispositivos.
- A validação de nome da Sprint 04 deve ser preservada.
- A navegação e as demais funcionalidades das Sprints anteriores devem continuar operacionais.

## 7. Critérios de aceitação
- **AC-01:** SPEC-005 está documentada.
- **AC-02:** DataStore foi escolhido e sua adequação está justificada.
- **AC-03:** existe um modelo/chave para o nome persistido.
- **AC-04:** um nome válido pode ser salvo e atualizado.
- **AC-05:** o nome salvo é lido e exibido na tela.
- **AC-06:** o nome permanece disponível após encerrar e reabrir o aplicativo.
- **AC-07:** a validação de nome e as funcionalidades anteriores permanecem operacionais.
- **AC-08:** o aplicativo compila e executa no ambiente Android do projeto.
- **AC-09:** existem evidências de criação e recuperação do dado.
- **AC-10:** os integrantes conseguem explicar o fluxo entre interface, repositório e DataStore.

## 8. Procedimento de validação
1. Instalar/executar o aplicativo em um dispositivo ou emulador.
2. Na tela inicial, informar um nome válido e tocar em “Salvar nome”.
3. Confirmar a saudação e salvar uma captura em `evidence/sprint-05/data-created.png`.
4. Encerrar completamente o aplicativo e abri-lo novamente.
5. Confirmar que o nome continua exibido sem novo preenchimento.
6. Salvar a captura em `evidence/sprint-05/data-restored.png`.
7. Testar campo vazio e nome com menos de três caracteres.
8. Confirmar que a navegação e as telas anteriores continuam funcionando.

## 9. Fora do escopo
Room, cadastro de conta, senha, autenticação, sincronização remota, múltiplos perfis e edição de outros dados do estudante.
