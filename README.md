# EducaTech Interativo

Aplicativo Android de **cursos online gamificados com professores verificados**, começando pela Computação, da Informática Básica à programação avançada. Os cursos são publicados por **professores com identidade e formação verificadas** e liberados aos alunos após curadoria.

Projeto nativo em **Kotlin + Jetpack Compose**, com autenticação e dados em nuvem pelo **Firebase**.

<p align="center">
  <img src="docs/screenshots/01-login.png" width="190" alt="Tela de login">
  <img src="docs/screenshots/02-curso-liberacao.png" width="190" alt="Curso com módulos e aulas bloqueados">
  <img src="docs/screenshots/03-cadastro-professor.png" width="190" alt="Cadastro de professor">
  <img src="docs/screenshots/04-meus-cursos.png" width="190" alt="Meus cursos, área do professor">
</p>

## Por que o EducaTech?

Cursos online oferecem pouca garantia sobre a qualificação de quem ensina. Nas plataformas abertas, qualquer pessoa publica um curso; nas de conteúdo próprio, a empresa escolhe quem ensina. O EducaTech propõe um meio-termo: **o professor publica os próprios cursos, mas só depois de ter identidade e formação verificadas**. A Computação é o primeiro domínio, e o modelo se estende a outras áreas.

## Funcionalidades

**Para o aluno**
- Cadastro, login e recuperação de senha por e-mail.
- Catálogo de cursos, do básico ao avançado, com 5 módulos de 5 aulas cada.
- **Liberação progressiva:** cada aula abre ao concluir a anterior, e cada módulo, ao concluir o módulo anterior. O progresso fica na nuvem e acompanha o aluno entre aparelhos.
- Lembrete de estudo por notificação.

**Para o professor**
- Cadastro de verificação: CPF (validado pelos dígitos verificadores), formação, diploma ou certificado, referência acadêmica (Lattes, ORCID ou artigo) e confirmação pela **biometria do aparelho**. O cadastro fica "em análise".
- Área exclusiva **"Meus cursos"**: o professor cadastra quantos cursos quiser, na área que escolher, com título, descrição, nível e pelo menos 5 módulos com aulas. Os cursos ficam "em análise" até a curadoria.

**Privacidade (LGPD)**
- A biometria é verificada pelo próprio Android: o app recebe só "sucesso" ou "falha" e nunca tem acesso à digital.
- O diploma fica apenas no aparelho; a nuvem recebe só o nome do arquivo.
- As regras do banco ([`firestore.rules`](firestore.rules)) deixam cada usuário ler e alterar apenas os próprios dados, e só perfis de professor podem criar cursos.

## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem e interface | Kotlin 2.0.21, Jetpack Compose (Material 3), Navigation Compose |
| Backend | Firebase Authentication e Cloud Firestore |
| Recursos do aparelho | BiometricPrompt (biometria), notificações, seletor de arquivos |
| Testes | JUnit 4, Compose UI Testing, JaCoCo (cobertura) |
| Build | Android Gradle Plugin 8.7.3, Gradle 8.11.1, minSdk 26, targetSdk 35 |

## Como executar

1. Instale o **Android Studio** (Ladybug 2024.2 ou mais recente) e abra esta pasta (**File > Open**).
2. Se o Android Studio pedir, escolha o **Gradle JDK 21**.
3. **Ligue o app a um projeto Firebase seu** (o arquivo de configuração não está no repositório):
   1. Crie um projeto no [console do Firebase](https://console.firebase.google.com/).
   2. Adicione um app Android com o pacote `com.example.educatech` e baixe o `google-services.json` para a pasta `app/`.
   3. Em **Authentication**, ative o provedor **E-mail/senha**.
   4. Em **Firestore Database**, crie o banco e cole as regras de [`firestore.rules`](firestore.rules) na aba **Regras**.
4. Crie um emulador (Android 13 ou superior) e clique em **Run ▶** com a configuração **app**.

> Para testar o cadastro de professor no emulador, cadastre uma digital em **Extended Controls > Fingerprint** e tenha um arquivo (PDF ou imagem) no aparelho para anexar como diploma.

## Testes

O projeto tem **58 testes de unidade** e **27 testes de interface**:

| Tipo | Classes | O que cobrem |
|---|---|---|
| Unidade (`app/src/test`) | `ValidatorsTest`, `ProgressRulesTest`, `CourseDraftRulesTest` | Validação de campos e CPF, regras de liberação, regras do cadastro de cursos |
| Interface (`app/src/androidTest`) | `LoginAndPasswordTest`, `RegisterScreenTest`, `CourseAndAccessibilityTest`, `TeacherCoursesTest` | Login e recuperação de senha, cadastro, liberação de aulas, acessibilidade (áreas de toque de 48 dp e descrições para leitores de tela), área do professor |

```bash
./gradlew testDebugUnitTest          # testes de unidade + relatório de cobertura (app/build/reports/coverage)
./gradlew connectedDebugAndroidTest  # testes de interface (com um emulador aberto)
```

Os testes de interface simulam o Firebase e a biometria, então não precisam de conta nem de digital cadastrada.

## Estrutura

```text
app/src/main/java/com/example/educatech/
├── MainActivity.kt
├── auth/            # login, cadastro, recuperação de senha, biometria e diploma
├── data/            # validações, regras de liberação, catálogo, cursos dos professores, Firebase
├── navigation/      # rotas do app
├── notifications/   # lembrete de estudo
├── screens/         # telas (início, cursos, aula, meus cursos, novo curso)
└── ui/theme/        # cores e tema
docs/
├── screenshots/     # capturas de tela
├── specs/           # especificações e critérios de aceitação de cada sprint
└── sprints/         # planejamento das 7 sprints
firestore.rules      # regras de segurança do Cloud Firestore
```

## Limitações e próximos passos

- A verificação de professores é uma **prova de conceito**: o dígito verificador confirma só o formato do CPF, e o diploma e as referências são exigidos, mas não conferidos. O roteiro prevê login pelo gov.br, validação do diploma digital, consulta ao Lattes/ORCID, curadoria humana e uma chave no Android Keystore vinculada à biometria.
- Ainda não há painel de curadoria, então os cursos cadastrados pelos professores não chegam aos alunos, que veem cursos de demonstração.
- Testes de fim de módulo (até 10 questões) e minijogos ainda serão implementados.

## Origem do projeto

O EducaTech nasceu como protótipo no Figma e foi desenvolvido como app nativo em sete sprints, com especificações e critérios de aceitação (em [`docs/`](docs/)). É também tema de um artigo científico no formato da SBC.

## Autores

- **Leonardo Miranda** ([@leomarruda556-spec](https://github.com/leomarruda556-spec))
- **Bruno Zequini**

Os dois desenvolveram juntos as sprints do aplicativo.

## Licença

Distribuído sob a licença MIT. Veja [`LICENSE`](LICENSE).
