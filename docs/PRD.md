# 📄 PRD — Documento de Requisitos do Produto

| | |
| :---- | :---- |
| **App** | Por Trás do Balcão |
| **Grupo** | Kaigang |
| **Autores** | Mariah, Pedro, Ian, Heitor, Gabi |
| **Versão do documento** | 3.0 |
| **Última atualização** | 30/11/2026 |
| **Status** | ( ) Rascunho (X) Em revisão ( ) Aprovado |

> A visão do produto, o problema, o público-alvo, os objetivos de negócio e os riscos já estão descritos em [`CANVAS.md`](./CANVAS.md) — este documento não repete esse conteúdo, só detalha como ele vira requisito técnico.

---

## 1. Escopo desta versão (v2.0 do app)

O app controla o estoque de uma loja pequena. A v2.0 mantém esse propósito e acrescenta nuvem, equipe com papéis, compras, vendas e relatórios. O detalhamento está no plano técnico v2.

**Fora do escopo:** alerta de validade próxima (a validade só é gravada), previsão de ruptura, estoque máximo e ponto de pedido, testes automatizados, logs, analytics e relatório de falhas, onboarding, motivo da saída (e relatório de perdas) e leitura do XML da NF-e.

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
| RF08 | Loja e equipe | Como *dono*, quero convidar pessoas e definir o papel de cada uma. | Convite de 8 caracteres válido por 48 h; papéis Dono, Gerente e Funcionário. | Must |
| RF09 | Importar dados da v1.0 | Como *lojista antigo*, não quero perder o que cadastrei. | O app oferece importar o banco local; repetir não duplica. | Must |
| RF10 | Movimentar estoque | Como *membro*, quero registrar entrada, saída e transferência; o gestor também ajusta. | O saldo nunca fica negativo e cada mudança gera uma movimentação no histórico. | Must |
| RF11 | Locais e inventário | Como *gestor*, quero controlar mais de um local e conferir o estoque contado. | Saldo por local; o inventário mostra as divergências antes de concluir. | Should |
| RF12 | Fornecedores e compras | Como *gestor*, quero pedir reposição e receber a mercadoria. | Sugestão de reposição, pedido com até 100 itens, recebimento com número da nota. | Should |
| RF13 | Vender | Como *membro*, quero registrar uma venda. | Carrinho por busca ou código; a venda baixa o estoque do local e aparece no histórico. | Must |
| RF14 | Análises | Como *gestor*, quero saber o que gira e o que está parado. | Curva ABC, giro e produtos parados (dias configuráveis). | Could |
| RF15 | Exportar, importar e compartilhar | Como *gestor*, quero levar os dados para fora do app. | CSV e PDF de produtos, movimentos, vendas, relatório e pedido; importação de produtos por CSV com prévia. | Could |
| RF16 | Avisos e atalhos | Como *lojista*, quero ser lembrado do estoque baixo. | Notificação local, widget e atalhos para novo produto, vender e estoque baixo. | Could |
| RF17 | Proteger o app | Como *lojista*, quero que outra pessoa não abra o app no meu celular. | Bloqueio opcional por biometria ou senha do aparelho, após 0, 1, 5 ou 15 minutos. | Could |
| RF18 | Adaptação, idiomas e tema | Como *usuário*, quero usar no meu aparelho e idioma. | Celular e tablet, retrato e paisagem; pt-BR, inglês e espanhol; tema claro, escuro ou do sistema. | Should |

**Gestor** = Dono ou Gerente. O funcionário não vê custo, margem nem o relatório.

---

## 3. Requisitos não funcionais

| ID | Requisito | Como será verificado |
| :---- | :---- | :---- |
| RNF01 | O app não pode fechar sozinho durante o uso normal | 5 minutos de uso contínuo sem falha, em 2 celulares diferentes |
| RNF02 | Toda operação que pode falhar é tratada e vira `Resultado<T>` com `ErroApp`, sem engolir `CancellationException` | Revisão do código |
| RNF03 | Nenhuma falha mostra tela branca ou fecha o app: sempre há mensagem | Testes de falha da seção 6 |
| RNF04 | O app roda a partir do Android 7.0 (minSdk 24) | Instalação em dispositivo real |
| RNF05 | Textos visíveis ficam em `strings*.xml`, nos três idiomas | `lintDebug` sem `MissingTranslation` |
| RNF06 | Todo arquivo do pacote do app tem comentário de fronteira | Revisão do código |
| RNF07 | Depois do primeiro login, o uso diário funciona sem internet e sincroniza depois (criar loja, entrar por convite e enviar foto precisam de conexão) | Testar em modo avião |
| RNF08 | Acessibilidade: TalkBack, contraste de 4,5:1, fonte em 200% e toque de 48 dp | Accessibility Scanner e teste manual |
| RNF09 | O build `release` (com R8) se comporta como o `debug` | Repetir os portões com o release |
| RNF10 | Dinheiro é guardado em centavos | Revisão do código |

---

## 4. Telas e navegação

```
[Splash] → [Login] → [Criar loja / Entrar por convite] → abas

Produtos  → produto → movimentar, variações, histórico de custo
Estoque   → movimentar, movimentações, inventários, contagem
Vender    → carrinho, histórico de vendas
Relatório → curva ABC, giro, parados, exportar, importar CSV   (gestor)
Perfil    → equipe, categorias, locais, fornecedores, compras, reposição, sobre
```

| Tela | O que mostra | Ações disponíveis |
| :---- | :---- | :---- |
| Produtos | Lista ou grade, busca e filtros | Criar, editar, arquivar, restaurar |
| Produto | Dados do produto, variações e margem | Salvar, foto, escanear, arquivar |
| Estoque | Saldo por local, estoque baixo | Movimentar, definir mínimo |
| Vender | Carrinho e total | Adicionar, mudar preço (gestor), finalizar |
| Relatório | Totais, categorias e gráficos | Mudar período, abrir análises, exportar |
| Compras | Pedidos e reposição | Criar, enviar, receber, cancelar, PDF |
| Perfil | Conta, loja, aparência, avisos, segurança | Editar, importar v1.0, sair |

---

## 5. Dados

Os dados ficam no Cloud Firestore, com cópia local para uso offline. Fotos ficam no Cloud Storage. Cada usuário tem `usuarios/{uid}`; convites ficam em `convites/{codigo}`; o resto fica sob `lojas/{lojaId}`.

| Coleção | Conteúdo |
| :---- | :---- |
| `membros` | Papel, nome e e-mail de quem participa |
| `categorias`, `locais`, `fornecedores` | Cadastros da loja |
| `produtos` (e `historicoCusto`) | Dados, custo e preço em centavos, saldo total e por local, `ativo` |
| `movimentacoes` | Entrada, saída, ajuste, transferência e venda |
| `vendas` | Itens, total e custo no momento da venda |
| `pedidosCompra` | Fornecedor, itens, situação e número da nota |
| `inventarios` | Local, contagens e situação |

**Regras:** o saldo total é a soma dos saldos por local; toda mudança de quantidade gera uma movimentação; movimentações e vendas não são editadas; exclusão é lógica. As permissões são garantidas por `firestore.rules` e `storage.rules`.

O Room da v1.0 continua no app só para a importação.

---

## 6. Tratamento de erros

| Situação de falha | O que o app faz | Mensagem para o usuário |
| :---- | :---- | :---- |
| Campo obrigatório em branco | Impede o salvamento | "Um campo está vazio. Preencha todos para continuar." |
| Lista vazia | Mostra estado vazio explicando o próximo passo | "Nenhum produto cadastrado ainda. Toque em '+' para começar." |
| Sem conexão em ação que exige internet | Não grava e mantém a tela | "Sem conexão. Verifique a internet e tente de novo." |
| Papel sem permissão | A tela esconde a ação; o servidor recusa | "Você não tem permissão para isso." |
| Saída maior que o saldo | Não grava | "Não há estoque suficiente para essa saída" |
| Escrita recusada na sincronização | Avisa na tela | "Não foi possível sincronizar. Tente novamente." |
| Arquivo CSV inválido | Não importa e aponta o problema | Mensagem do arquivo ou da linha |

---

## 7. Arquitetura e tecnologias

| Item | Escolha |
| :---- | :---- |
| Linguagem e interface | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Arquitetura | MVVM em um sentido: UI → ViewModel → domínio → dados; injeção manual (`AppContainer`) |
| Login e dados | Firebase Auth (Google), Cloud Firestore, Cloud Storage, DataStore |
| Outras | WorkManager, Coil, Google code scanner, Vico, Glance, Biometric, Room (só importação) |
| `minSdk` / `targetSdk` | 24 / 35 |
| `applicationId` | `com.kaigang.balcao` (o código usa o pacote `com.example.portrasdobalcao`) |

```
app/src/main/java/com/example/portrasdobalcao/
├── domain/    # modelos, interfaces de repositório, casos de uso, permissões
├── data/      # firebase, auth, storage, prefs, legado, arquivos
├── ui/        # navigation, components, theme, bloqueio, features
├── work/      # tarefas em segundo plano
├── widget/    # widget de estoque baixo
└── util/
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
| T7 | Inglês, espanhol, fonte 200%, TalkBack e tablet | Nada em português sobrando nem cortado | |

**Testado em:** *(preencher com modelo e versão do Android, pelo menos 2 aparelhos)*

---

## 9. Histórico de versões deste documento

| Versão | Data | Autor | O que mudou |
| :---- | :---- | :---- | :---- |
| 1.0 | 22/09/2026 | Grupo Kaigang | Versão inicial, preenchida com base no Canvas aprovado |
| 2.0 | 06/10/2026 | Grupo Kaigang | Remove toda funcionalidade de margem de lucro/preço de venda; remove seções duplicadas do Canvas; troca "CRUD" por funções nomeadas (RF01–RF06) |
| 3.0 | 30/11/2026 | Grupo Kaigang | v2.0 do app: nuvem, equipe, compras, vendas, relatórios, avisos, idiomas; preço de venda e margem passam a fazer parte; targetSdk 35 |
