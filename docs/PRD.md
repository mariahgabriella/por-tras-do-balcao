# 📄 PRD — Documento de Requisitos do Produto

| | |
| :---- | :---- |
| **App** | Atrás do Balcão |
| **Grupo** | Kaigang |
| **Autores** | Mariah, Pedro, Ian, Heitor, Gabi |
| **Versão do documento** | 2.0 |
| **Última atualização** | 06/10/2026 |
| **Status** | ( ) Rascunho (X) Em revisão ( ) Aprovado |

> A visão do produto, o problema, o público-alvo, os objetivos de negócio e os riscos já estão descritos em [`CANVAS.md`](./CANVAS.md) — este documento não repete esse conteúdo, só detalha como ele vira requisito técnico.

---

## 1. Escopo desta versão (v1.0)

Com base no Canvas, esta versão cobre o controle de estoque dos produtos. **Não há cálculo de margem de lucro, preço de venda ou qualquer funcionalidade financeira de lucro** — o app registra o que foi investido (custo) e a quantidade em estoque, nada além disso.

**Fora do escopo** (além do que já está no Canvas): cálculo de margem de lucro, preço de venda, relatório financeiro de lucro.

---

## 2. Requisitos funcionais

| ID | Função | História de usuário | Critério de aceite | Prioridade |
| :---- | :---- | :---- | :---- | :---- |
| RF01 | Listar produtos | Como *lojista*, quero ver meus produtos para acompanhar o estoque. | A lista mostra foto, nome, categoria, quantidade com unidade e o selo de estoque baixo; vazia, explica como começar. | Must |
| RF02 | Cadastrar produto | Como *gestor*, quero registrar um produto. | Nome, categoria, unidade, SKU, código de barras, custo, preço de venda, quantidade inicial, mínimo, foto, fornecedores e variações; SKU e código não se repetem. | Must |
| RF03 | Editar produto | Como *gestor*, quero corrigir um produto. | As mudanças aparecem na lista; mudança de custo entra no histórico de custo. | Must |
| RF04 | Arquivar produto | Como *gestor*, quero tirar de circulação o que não vendo mais. | O produto sai das listas, o histórico fica e dá para restaurar. | Must |
| RF05 | Relatório | Como *gestor*, quero ver investimento, receita, custo, lucro e margem. | Totais por período e por categoria, com gráficos e resumo em texto. | Should |
| RF06 | Buscar e filtrar | Como *lojista*, quero achar um produto rápido. | Busca por nome, SKU ou código, sem diferenciar acento; ordenação e filtros. | Should |
| RF07 | Entrar com Google | Como *usuário*, quero entrar sem criar senha. | O botão abre a escolha de conta; a sessão continua ao reabrir o app. | Must |
| RF08 | Loja e equipe | Como *dono*, quero convidar pessoas e definir o papel de cada uma. | Convite de 8 caracteres, válido por 48 h e de uso único; papéis Dono, Gerente e Funcionário. | Must |
| RF09 | Importar dados da v1.0 | Como *lojista antigo*, não quero perder o que cadastrei. | O app oferece importar o banco local; repetir não duplica. | Must |
| RF10 | Movimentar estoque | Como *membro*, quero registrar entrada, saída e transferência; o gestor também ajusta. | O saldo nunca fica negativo e cada mudança gera uma movimentação no histórico. | Must |
| RF11 | Locais e inventário | Como *gestor*, quero controlar mais de um local e conferir o estoque contado. | Saldo por local; o inventário mostra as divergências antes de concluir. | Should |
| RF12 | Fornecedores e compras | Como *gestor*, quero pedir reposição e receber a mercadoria. | Sugestão de reposição, pedido com até 100 itens, recebimento com número da nota. | Should |
| RF13 | Vender | Como *membro*, quero registrar uma venda. | Carrinho por busca ou código; a venda baixa o estoque do local e aparece no histórico. | Must |
| RF14 | Análises | Como *gestor*, quero saber o que gira e o que está parado. | Curva ABC, giro e produtos parados (dias configuráveis). | Could |
| RF15 | Exportar, importar e compartilhar | Como *gestor*, quero levar os dados para fora do app. | CSV e PDF de produtos, movimentos, vendas, relatório e pedido; importação de produtos por CSV com prévia. | Could |
| RF16 | Avisos e atalhos | Como *lojista*, quero ser lembrado do estoque baixo. | Notificação local, widget e atalhos para novo produto, vender e estoque baixo. | Could |
| RF17 | Proteger o app | Como *lojista*, quero que outra pessoa não abra o app no meu celular. | Bloqueio opcional por biometria ou senha do aparelho, após 0, 1, 5 ou 15 minutos. | Could |
| RF18 | Adaptação, idiomas e tema | Como *usuário*, quero usar no meu aparelho e idioma. | Celular e tablet, retrato e paisagem; somente pt-BR; tema claro, escuro ou do sistema. | Should |

**Gestor** = Dono ou Gerente. O funcionário não vê custo, margem nem o relatório.

---

## 3. Requisitos não funcionais

| ID | Requisito | Como será verificado |
| :---- | :---- | :---- |
| RNF01 | O app não pode fechar sozinho durante o uso normal | 5 minutos de uso contínuo sem crash, em 2 celulares diferentes |
| RNF02 | Toda operação que pode falhar está dentro de `try/catch` | Revisão do código: banco e entradas do usuário |
| RNF03 | Nenhuma falha mostra tela branca ou fecha o app — sempre há mensagem ao usuário | Testes de falha da seção 6 |
| RNF04 | O app roda a partir do Android 7.0 (minSdk 24) | Instalação em dispositivo real |
| RNF05 | Textos visíveis ficam em `strings*.xml`, em português do Brasil | `lintDebug` sem `MissingTranslation` |
| RNF06 | Todo arquivo do pacote do app tem comentário de fronteira | Revisão do código |
| RNF07 | Depois do primeiro login, o uso diário funciona sem internet e sincroniza depois (criar loja, entrar por convite e enviar foto precisam de conexão) | Testar em modo avião |
| RNF08 | Acessibilidade: TalkBack, contraste de 4,5:1, fonte em 200% e toque de 48 dp | Accessibility Scanner e teste manual |
| RNF09 | O build `release` (com R8) se comporta como o `debug` | Repetir os portões com o release |
| RNF10 | Dinheiro é guardado em centavos | Revisão do código |

---

## 4. Telas e navegação

**Mapa de navegação:**

```
[Tela Principal — lista de produtos]
      │
      ├── toca no "+"      → [Tela de Cadastro de Produto]
      ├── toca em um item  → [Tela de Detalhe/Edição]
      ├── toca em "Relatório" → [Tela de Relatório de Estoque]
      └── (estado vazio)   → mensagem "Nenhum produto cadastrado ainda."
```

| Tela | O que mostra | Ações disponíveis |
| :---- | :---- | :---- |
| Principal | Lista de produtos (nome, categoria, quantidade) + busca | Adicionar produto, tocar em um item para editar, excluir, abrir relatório |
| Detalhe/Cadastro | Nome, categoria, quantidade, preço de custo | Salvar, excluir, cancelar |
| Relatório de estoque | Total investido (soma de custo × quantidade) | Voltar |

**Rascunhos das telas:** `docs/telas/01-principal.png`, `docs/telas/02-cadastro.png`, `docs/telas/03-relatorio.png`

---

## 5. Dados

**Entidade principal:** `Produto`

| Campo | Tipo | Obrigatório | Observação |
| :---- | :---- | :---- | :---- |
| `id` | Long | sim | chave primária, autogerada |
| `nome` | String | sim | nome do produto |
| `categoria` | String | sim | categoria do produto |
| `quantidadeEstoque` | Int | sim | quantidade em estoque |
| `precoCusto` | Double | sim | usado no relatório de total investido |
| `ativo` | Boolean | sim | controla se o produto ainda está em uso (padrão: true) |

> ⚠️ **Atenção, grupo:** o `model/Produto.kt` já implementado por enquanto ainda tem os campos `precoVenda` e `margemLucro` — como ficou definido que não vamos ter nada de cálculo de lucro, isso precisa ser removido do código (e das telas que já usam esses campos) numa próxima branch, pra bater com este PRD.

**Operações necessárias:** inserir, listar, atualizar, excluir, somar total investido

---

## 6. Tratamento de erros

| Situação de falha | O que o app faz | Mensagem para o usuário |
| :---- | :---- | :---- |
| Campo obrigatório em branco | Impede o salvamento e destaca o campo vazio | "Um campo está vazio. Preencha todos para continuar." |
| Lista vazia (nenhum produto ainda) | Mostra estado vazio com botão para cadastrar o primeiro produto | "Nenhum produto cadastrado ainda. Toque em '+' para começar." |
| Erro ao salvar no banco | Mantém os dados digitados na tela e mostra aviso | "Não foi possível salvar. Tente novamente." |
| Erro ao excluir | Mantém o item na lista e mostra aviso | "Não foi possível excluir. Tente novamente." |

---

## 7. Arquitetura e tecnologias

| Item | Escolha |
| :---- | :---- |
| Linguagem | Kotlin |
| Interface | Jetpack Compose |
| Persistência | Room |
| `minSdk` / `targetSdk` | 24 / 34 |
| Pacote | `com.example.portrasdobalcao` *(confirmado no código já implementado — diverge do `br.edu.ifpe.atrasdobalcao` do Canvas; grupo precisa alinhar qual é o correto)* |

**Organização de pastas do projeto:**

```
app/src/main/java/com/example/portrasdobalcao/
├── ui/        # telas (Compose)
├── data/      # SessaoManager e afins
├── model/     # entidades e DAOs (Room)
└── MainActivity.kt
```

---

## 8. Plano de testes

Testes manuais, com dois aparelhos, nos três papéis, online e em modo avião. A lista completa são os portões de cada fase no plano técnico.

| # | O que testar | Resultado esperado | OK? |
| :---- | :---- | :---- | :---- |
| T1 | Entrar com Google e criar a loja | Abre a lista vazia, com a loja criada | |
| T2 | Cadastrar, editar, arquivar e restaurar produto | A lista acompanha cada passo | |
| T3 | Convidar um funcionário | Ele entra, vende e não vê custo | |
| T4 | Vender em modo avião | O saldo muda na hora e sincroniza depois | |
| T5 | Conferir o relatório | Totais batem com a conta manual | |
| T6 | Importar os dados da v1.0 | Produtos aparecem uma única vez | |
| T7 | Fonte 200%, TalkBack e tablet | Nada cortado nem sem descrição | |

**Testado em:** *(preencher com modelo e versão do Android — pelo menos 2 aparelhos)*

---

## 9. Histórico de versões deste documento

| Versão | Data | Autor | O que mudou |
| :---- | :---- | :---- | :---- |
| 1.0 | 22/09/2026 | Grupo Kaigang | Versão inicial, preenchida com base no Canvas aprovado |
| 2.0 | 06/10/2026 | Grupo Kaigang | Remove toda funcionalidade de margem de lucro/preço de venda; remove seções duplicadas do Canvas; troca "CRUD" por funções nomeadas (RF01–RF06) |