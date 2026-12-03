# AGENTS.md

Este arquivo define o contexto e as regras que qualquer IA (Copilot, Claude, Gemini, Cursor etc.)
deve seguir ao gerar ou alterar código neste repositório.

## Visão geral
App Android de controle de produtos e estoque, desenvolvido em equipe.

## Tecnologias (use somente estas)
- Linguagem: Kotlin. NÃO gerar código em Java.
- Interface: Jetpack Compose com Material 3. NÃO usar layouts XML, Views, Fragments nem ViewBinding.
- Banco de dados: Room (SQLite) com KSP.
- Assincronia: Coroutines e Flow. NÃO usar LiveData.
- Arquitetura: MVVM (Entity -> DAO -> Repository -> ViewModel -> Screen).
- Build: Gradle Kotlin DSL (build.gradle.kts).

## Estrutura de pastas
Dentro de `app/src/main/java/com/example/portrasdobalcao/`:
- `model/`              -> entidades (@Entity), DAOs e modelos de UI
- `data/`               -> AppDatabase, DAOs, `repository/`, `local/` e `seguranca/`
- `ui/features/<tela>/` -> cada tela (@Composable) com o seu ViewModel
- `ui/components/`      -> componentes reutilizáveis
- `ui/navigation/`      -> NavGraph e NavTarget
- `ui/theme/`           -> Color, Theme e Type
- `util/`               -> utilitários

## Convenções
- Nomes de domínio em português; termos da plataforma em inglês (`ViewModel`, `Repository`, `Worker`). Uma classe principal por arquivo.
- Arquivo novo começa com o comentário de fronteira: "O que faz", "Por que existe", "O que quebra se sumir".
- Cada função tem um comentário simples. Cabeçalho de seção: `// ════ ◆ SEÇÃO — frase ════`.
- Falhas viram `Resultado<T>` e `ErroApp`. Nunca engolir `CancellationException`.
- Imports de `com.google.firebase` só em `data/` e no `AppContainer`. Composable não chama repositório.
- Estado de tela em `StateFlow`, coletado com `collectAsStateWithLifecycle()`; ViewModels pela fábrica `fabrica { ... }`.
- Textos em `strings*.xml`, só em português do Brasil (`values/`). Não criar `values-en/` nem `values-es/`. Contagem usa `plurals`.
- Permissões de papel só por `Permissoes.kt`.
- Sem `Log`, Analytics, Crashlytics nem testes novos.

## Regras de dados
- Dinheiro em `Long` (centavos).
- `quantidadeTotal` é a soma de `estoquePorLocal`; toda mudança gera uma movimentação no mesmo `WriteBatch`.
- Movimentações e vendas são imutáveis. Exclusão é lógica (`ativo = false`).
- Nenhuma quantidade negativa.

## Armadilhas
1. `await()` em escrita trava offline. Escritas não esperam; `get()` pode.
2. Nunca ler e regravar quantidade: usar `FieldValue.increment`. Transações não funcionam offline.
3. `WriteBatch` aceita 500 escritas; fatiar antes (venda, pedido e recebimento: 100 itens).
4. `serverTimestamp` chega nulo no primeiro snapshot: ler com `ServerTimestampBehavior.ESTIMATE`.
5. Regras não enxergam o que o mesmo lote cria (`exists`/`get`); usar `existsAfter`/`getAfter` ou separar os lotes.
6. Room legado intocado: não mudar entidade, versão nem ligar `fallbackToDestructiveMigration()`.
7. Listener sem `awaitClose { remove() }` vaza leitura.
8. Login Google usa o cliente **Web**; os SHA de debug, release e Play precisam estar no Firebase.
9. Sair da conta: `signOut()` e `clearCredentialState()`.
10. O R8 renomeia campos: mapeamento manual, nunca `toObject()`. Regras em `app/proguard-rules.pro`.
11. A UI esconde o custo do funcionário, mas as regras não impedem a leitura do campo. Mover o custo é decisão do grupo.
12. ID de local não pode ter ponto (entra em `estoquePorLocal.<id>`).
13. O convite é de uso único: o lote de entrada apaga o convite e a regra de `delete` aceita quem acabou de virar membro (`existsAfter`/`getAfter`). Publicar as regras junto com o app.
14. Consulta nova com `orderBy` ou vários filtros pode exigir índice: acrescentar em `firestore.indexes.json`.

## O que a IA NÃO deve fazer
- Alterar arquivos fora do escopo da tarefa pedida.
- Renomear ou apagar entidades, tabelas ou colunas existentes sem pedido explícito.
- Usar APIs depreciadas (ex.: kapt no lugar de KSP).
- Inventar nomes de classes ou campos: sempre conferir o código existente antes.

## Fluxo Git
- Branches no formato `feature/nome-da-funcionalidade`.
- Nunca commitar direto na `main`.
- Todo Pull Request deve estar vinculado a uma Issue (`Closes #N` na descrição).
- Commits curtos e no imperativo (ex.: "Adiciona entidade Estoque").
- Não commitar `build/`, `.idea/` nem `local.properties`.

## Instruções adicionais por pasta
Pastas específicas podem ter seu próprio `AGENTS.md`. Em caso de conflito, vale o arquivo mais próximo do código.
---

## 1. Regras gerais

1. A IA **não pode tomar decisões** (de arquitetura, bibliotecas, nome de variáveis importantes, fluxo de telas, etc.) **sem aprovação do grupo**.
2. Todos os integrantes devem **compreender o código utilizado** — ninguém deve ter no projeto um trecho que não sabe explicar.
3. A IA **não deve adicionar ao código nada que não tenha sido pedido** (sem funcionalidades extras, sem "melhorias" não solicitadas, sem bibliotecas novas por conta própria).

---

## 2. Combinados do grupo

- Ninguém clica em "Accept" no Agent Mode sem ler a mudança inteira antes.
- Quem aceitou o código é quem escreve o comentário de fronteira daquele arquivo.
- Antes de cada marco do cronograma, o grupo revisa junto: alguém não entende alguma parte do que foi feito?
- **Nenhuma chave de API ou senha** deve ser colada em um prompt de IA.
- O grupo faz revisões semanais, com um relatório curto de cada integrante descrevendo o que fez.

---

## 3. Recursos de IA permitidos neste projeto

- Chat
- Agent Mode
- Explain Code

Uso de outros recursos (Ask Gemini no Logcat, Generate Unit Tests, Transform UI) deve ser combinado com o grupo antes.

---

## 4. Divisão do perímetro explicável

Cada integrante é responsável por saber explicar a própria parte na apresentação final:

| Parte do código | Responsável |
| :---- | :---- |
| Telas (`ui/`) | Ian |
| Dados (`data/`) | Heitor |
| Identidade visual e recursos | Gabi |
| Build e artefatos de loja | Pedro |

---

