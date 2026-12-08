# Redesenho da interface — auditoria e plano

Data: 2026-12-01. Base: cópia de trabalho com F1 a F10 aplicadas, sem commit.
Nenhum código foi alterado nesta etapa. O plano espera o OK do grupo.

## 1. Resumo

- **Cards de Produtos (ícone sobre o número e cor pêssego):** uma causa só. A cor do card é transparente e o fundo do gesto de arquivar aparece por trás.
- **Foto não aparece:** a lista ignora a foto salva no aparelho e o envio falha sem avisar.
- **Perfil carregando para sempre:** o ViewModel lê a sessão uma única vez e desiste. O mesmo erro existe em outras 6 telas.
- **Textos em inglês:** o app tem `values-en/`; um aparelho em inglês mostra inglês.
- **Gasto com estoque:** o número é o valor do estoque atual a preço de custo, não o que foi gasto.

## 2. Stack e base

| Item | Valor |
| :---- | :---- |
| Linguagem e UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Arquitetura | MVVM, injeção manual (`AppContainer`) |
| Dados | Firestore com cache offline, Storage, Auth Google, DataStore; Room só para importar a v1.0 |
| Imagens, gráficos, scanner | Coil 3, Vico 2.0.2, leitor do Google Play Services |
| SDK | minSdk 24, targetSdk 35 |
| Tema | `ui/theme/` (`Color.kt`, `Theme.kt`, `Type.kt`) |
| Textos | `res/values/strings_*.xml`, com cópias em `values-en/` e `values-es/` |
| Componentes | `ui/components/` |
| Dinheiro | `Long` em centavos; `util/Dinheiro.kt` formata em pt-BR |

Verificação de base, em uma cópia do projeto:

- `assembleDebug`: passou.
- `lintDebug`: com o daemon em JDK 25 falha (`> 25.0.3`). Na cópia, sem `gradle-daemon-jvm.properties` e com JDK 21, passou: 0 erros. Os avisos são na maioria versões de dependência.
- Execução em aparelho: não feita. Não há aparelho conectado nem imagem de emulador (`~/Android/Sdk/system-images` não existe).

**Como ler a evidência:** "código" quer dizer que a causa foi lida no código. "Suspeita" precisa de execução para confirmar. Nada aqui foi reproduzido em aparelho.

## 3. Inventário

| Nº | Tela ou superfície | Estados e partes |
| :---- | :---- | :---- |
| T01 | Splash | animação, espera da sessão |
| T02 | Login | botão Google, entrando, erro |
| T03 | Sem loja | abas Criar e Convite, enviando, erro |
| T04 | Bloqueio | pedido de biometria do Android, Desbloquear, Sair |
| T05 | Barra de navegação | barra ou trilho; 4 abas para funcionário |
| T06 | Produtos | busca, escanear, filtros, menu de ordem, grupos de variações, deslize para arquivar, avisos Salvo e Desfazer, vazio |
| T07 | Cadastro e edição de produto | campos, menus, foto (câmera e galeria), fornecedores, variações, diálogos Nova categoria e Arquivar |
| T08 | Detalhe do produto (funcionário) | mesmo formulário, só leitura |
| T09 | Folha Movimentar | entrada, saída, transferência, ajuste, lote, validade, calendário, quantidade mínima |
| T10 | Estoque | filtro de local, só baixo, chip de código |
| T11 | Movimentações | filtros, calendário, carregar mais, erro |
| T12 | Histórico de custo | lista |
| T13 | Vender | local, busca, carrinho, total, aviso |
| T14 | Histórico de vendas | cartões que abrem, carregar mais |
| T15 | Relatório | período, 7 cartões, 4 botões, 2 gráficos, 2 listas |
| T16 | Curva ABC | período, lista |
| T17 | Giro | período, lista |
| T18 | Produtos parados | lista |
| T19 | Exportar | período, 6 botões, diálogo Arquivo pronto, seletor do Android, toast |
| T20 | Compras | reposição, novo pedido, lista |
| T21 | Reposição sugerida | grupos por fornecedor, compartilhar |
| T22 | Pedido de compra | itens, salvar, enviar, receber, compartilhar, PDF, cancelar |
| T23 | Receber pedido | nota, local, itens |
| T24 | Inventários | local, iniciar, lista |
| T25 | Contagem | busca, escanear, diálogo de revisão |
| T26 | Perfil | cabeçalho, resumo, conta, cadastros, tema, avisos, segurança, app, diálogos Editar e Sair |
| T27 | Categorias | lista, diálogo |
| T28 | Locais | lista, diálogo |
| T29 | Fornecedores | lista, folha de cadastro |
| T30 | Equipe | convite, membros, diálogo Remover |
| T31 | Importar CSV | modelo, arquivo, prévia, resultado |
| T32 | Importação da v1.0 | diálogo: pergunta, importando, fim, erro |
| T33 | Sobre | texto e integrantes |
| T34 | Leitor de código | tela do Google Play Services |
| T35 | Notificação de estoque baixo | canal e aviso |
| T36 | Widget | sem dados, com dados |
| T37 | Atalhos do ícone | Novo produto, Vender, Estoque baixo |
| T38 | Erro de sincronização | snackbar global |

## 4. Bugs

Gravidade: **A** impede ou corrompe uma tarefa; **M** atrapalha; **B** detalhe.
Caminhos relativos a `app/src/main/java/com/example/portrasdobalcao/`.

| ID | Grav. | Telas | Sintoma | Causa e evidência | Correção mínima |
| :---- | :---- | :---- | :---- | :---- | :---- |
| B01 | A | T26, T07, T13, T11, T22, T23, T30 | Carregando para sempre, formulário que não salva ou tela vazia | A sessão é lida uma vez; se ainda está `Carregando`, há um `return` e nada tenta de novo. Acontece quando o Android mata o processo e restaura a aba. `PerfilViewModel.kt:88`, `ProdutoFormViewModel.kt:47`, `VendaViewModel.kt:53`, `MovimentacoesViewModel.kt:74`, `PedidoViewModel.kt:89`, `RecebimentoViewModel.kt:82`, `EquipeViewModel.kt:37`. Produtos e Estoque usam `observarDaLoja` e não sofrem disso. Código; o caminho precisa ser reproduzido | Observar a sessão com `observarDaLoja`; prazo de 10 s; erro com "Tentar de novo" |
| B02 | A | T06 | Ícone de caixa sobre o número; cards com cor pêssego | `BalcaoLightSurface` é amarelo com 14% de opacidade (`Color.kt:12`). O `backgroundContent` do deslize (`ItemProduto.kt:79-95`) é rosa, com o ícone Arquivar no centro à direita, e aparece através do card. Pai e ocultos não têm deslize, por isso outra cor. Código | Superfície opaca; ocultar como ação visível |
| B03 | A | T06 | Foto escolhida não aparece | A lista usa só `fotoUrl` (`ItemProduto.kt:116`) e ignora `arquivoPendente`. Código | Uma função única para a origem da foto: pendente, depois link |
| B04 | A | T07 | Falha da foto some sem aviso | O resultado de `guardarEEnviar` é ignorado (`ProdutoFormViewModel.kt:215`); o envio desiste em erro de permissão ou após 5 tentativas (`UploadFotoWorker.kt:47`) e nada mostra. Suspeita: o Storage pede o plano Blaze (`tutorial-firebase.md`, seção 6) e pode não estar ativo | Avisar a falha, permitir reenviar; confirmar o Storage no console |
| B05 | A | T06 | Com todos os produtos arquivados não há como restaurar | Os arquivados só são lidos com o filtro ligado; sem ativos a tela vira Vazio e os filtros somem (`ProdutoViewModel.kt:142`). Código | Filtros sempre visíveis |
| B06 | A | T13 | Produto arquivado no carrinho ainda pode ser vendido | Se sai do catálogo, a linha antiga é mantida com `ativo = true` (`VendaViewModel.kt:64`). Código | Marcar a linha como indisponível e bloquear |
| B07 | M | T13, T09 | "Venda registrada" e o aviso de movimentação somem na hora | A mensagem é consumida antes de `showSnackbar`; a chave do efeito muda e cancela o aviso (`VendaScreen.kt:61`, `NavGraph.kt:662`). Código | Consumir depois de mostrar |
| B08 | M | T07 | Ao arquivar, aparece "Produto salvo" e não há Desfazer | `arquivar` marca `concluido` (`ProdutoFormViewModel.kt:227`) e a navegação sempre envia `MSG_SALVO` (`NavGraph.kt:966`). Código | Resultado distinto, com Desfazer |
| B09 | M | T03 | Quem entrou com a conta errada não consegue sair | Não há botão Sair em `SemLojaScreen`. Código | Botão "Sair da conta" |
| B10 | M | T03 | Erro de leitura pode mandar quem já tem loja para "Criar loja" | `SessaoRepository.kt:61` e `:71` transformam qualquer falha em `SemLoja`. Suspeita: primeiro acesso sem internet | Estado de erro próprio, com Tentar de novo |
| B11 | M | T01 | Splash sem fim | Sai só quando a sessão deixa de ser `Carregando`; não há prazo. Suspeita | Prazo e erro |
| B12 | M | T22, T23 | Pedido não encontrado ou erro fica girando | A tela só olha `pedido == null` (`PedidoScreen.kt:61`) e nunca mostra `erro`. Código | Usar os 4 estados |
| B13 | M | T07 | Sair com alterações perde tudo sem aviso | Não há tratamento de voltar. Código | Diálogo "Descartar alterações?" |
| B14 | M | T07, T09, T13 | "1.000" é recusado como preço | `Dinheiro.kt:27` lê o último ponto como decimal. Código | Máscara de R$ que só recebe dígitos |
| B15 | M | todas | Diálogos, menus e folhas fora da paleta (tom lilás do padrão) | O tema não define `surfaceContainer*` nem cores de erro (`Theme.kt:37`). Código | Completar o esquema |
| B16 | M | todas | Contornos quase invisíveis | Borda com 1,41:1 no claro e 1,92:1 no escuro; o mínimo é 3:1. Amarelo sobre creme 1,45:1. Texto passa (6,27:1 ou mais) | Novo token de borda |
| B17 | M | T15 | Eixo com valores quebrados, sem toque; lista de dias cheia de zeros | `GraficoColunas.kt:53` sem formatador; `Graficos.kt:25`. Código | Eixo em R$, marcador, lista recolhida |
| B18 | M | T15 | Loja sem produtos mostra zeros em vez de vazio | `Vazio` só é usado para quem não vê custo. Código | Vazio explicativo |
| B19 | B | T15, T16, T17, T18 | "Hoje" não vira à meia-noite com a tela aberta | O intervalo é calculado uma vez (`RelatorioViewModel.kt:72`, `ParadosViewModel.kt:53`). Código | Recalcular ao voltar à tela |
| B20 | B | T33 | Mostra "Integrante 1, 2, 3" | `strings_sobre.xml` nunca recebeu os nomes. Código | Nomes do grupo |
| B21 | B | T15, T17, T18 | Leituras sem limite | Vendas e movimentações do período vêm inteiras. Com muito volume fica lento. Código | Fora deste redesenho se exigir mudar dados |
| B22 | B | T27, T28, T29, T22, T30 | Excluir, arquivar, cancelar ou apagar convite sem confirmar | Botões chamam a ação direto. Código | Diálogo com verbo |

### Suspeita do estoque (R$ 2, R$ 4, R$ 8, 1 venda)

- A venda **baixa** o estoque: `FinalizarVenda` grava a venda e o `increment` negativo no mesmo lote.
- "Total investido" é `custo × quantidade atual` (`Produto.kt:35`). 4 unidades × R$ 2 = R$ 8.
- Os números são coerentes se havia 5 unidades antes da venda, ou se houve ajuste. Pelo print não dá para saber. O histórico do produto responde.
- O rótulo "Gasto com estoque" estaria errado. Nome fiel à função: **"Valor do estoque (preço de custo)"**.

### Contas

- Lucro = vendas − custo do que vendi, e margem = lucro ÷ vendas: corretos (`CalcularRelatorios.kt`).
- Perfil e Relatório somam o estoque do mesmo jeito.
- O gráfico por dia usa o fuso do aparelho. Em America/Sao_Paulo está certo; em outro fuso segue o aparelho.

### Itens do pedido que não batem com o app

| Pedido | Situação |
| :---- | :---- |
| Ponto sobre a aba Resumo | Não há `Badge` no código. Preciso do print ampliado para saber o que é |
| E-mail, senha, recuperar senha | Não existe: o login é só Google. Não vou criar |
| Sincronização e ajuda no Perfil | Não existem. Não vou criar |
| Permissão de câmera no scanner | O leitor do Google não pede permissão. Faltam instrução, aviso de falha e digitar o código |
| Lista de compras (ícone carrinho) | A função é **pedidos de compra** a fornecedores. Proposta: "Compras" |
| Ícone de lista com checks | É contagem: **Conferir estoque** |
| Ícone de relógio | No Estoque: **Histórico**. Em Vender: **Vendas feitas** |
| Desfazer venda | Vendas são imutáveis (plano v2 e `firestore.rules`). Ver decisão D2 |
| Gráfico de rosca | O Vico 2.0.2 não é usado para isso; desenho com `Canvas`, sem dependência nova |

## 5. Auditoria por tela

Colunas: **Dest** um destaque claro; **Comp** só componentes do sistema (hoje o sistema está incompleto); **Ling** linguagem simples em pt-BR; **Rót** ícones com rótulo e sem gesto escondido; **Foto**; **4E** carregando, vazio, erro e sucesso; **Volt** voltar previsível.
`s` passa, `n` não passa, `–` não se aplica, avaliado só pela leitura do código.
Fonte 200%, 320dp, TalkBack, rotação e toque de 48dp: **não verificados em nenhuma tela**.

| Tela | Dest | Comp | Ling | Rót | Foto | 4E | Volt | Principais problemas | Plano | Risco |
| :---- | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :---- | :---- | :---- |
| T01 | s | n | s | – | – | n | – | B11 | prazo e erro | baixo |
| T02 | s | n | s | s | – | s | s | erro genérico; sem frase do que o app faz | frase e erros claros | baixo |
| T03 | n | n | s | s | – | n | n | B09, B10; um erro para dois campos | erro por campo, Sair | médio: sessão |
| T04 | s | n | s | s | – | n | – | falha da biometria sem texto | mensagem | baixo |
| T05 | – | n | n | s | – | – | s | "Relatório" vira "Resumo" | renomear | baixo |
| T06 | n | n | n | n | n | n | – | B02, B03, B05; gráfico duplicado; margem no card; chips cortados; deslize | card novo, 3 chips, botão "Cadastrar primeiro produto" | médio |
| T07 | n | n | n | s | s | n | s | B04, B08, B13, B14; sem grupos; Salvar no fim; SKU | Básico, Preços, Estoque, "Mais opções"; Salvar fixo | alto: tela grande |
| T08 | n | n | n | s | s | n | s | formulário desabilitado | tela de leitura com Editar, Registrar entrada, Ocultar | médio: rota nova |
| T09 | n | n | n | s | n | n | s | 4 tipos juntos; "Transf."; lote e validade sempre à vista | entrada e saída primeiro, resto recolhido | médio |
| T10 | n | n | n | n | n | s | – | 4 ícones sem rótulo; sem +/−; ordem por nome; sem status Zerado | linha com foto, selo, +/−; 2 ações e "Mais" | médio: D5 |
| T11 | n | n | n | s | n | n | s | 3 menus no topo; sem grupos por dia; erro em outro padrão | grupos por dia, chips, frases | médio: paginação |
| T12 | n | n | s | s | n | s | s | variação sem explicação | frase "Subiu R$ x" | baixo |
| T13 | n | n | n | n | n | n | – | B06, B07; "+ nome" em texto; total rola junto; erro duplicado; botão sem motivo | Mais vendidos, resultados com foto, barra fixa | alto |
| T14 | n | n | s | n | n | n | s | sem grupos por dia; vazio duplicado; custo solto | grupos por dia | baixo |
| T15 | n | n | n | s | n | n | – | 7 cartões iguais; B17, B18, B19; listas repetidas | hierarquia pedida | alto: gráficos |
| T16 | n | n | n | s | n | s | s | "Curva ABC", "Classe A" | "Produtos que mais vendem" | baixo |
| T17 | n | n | n | s | n | s | s | "Giro 0,75" sem sentido | "Vendeu x de y" | baixo |
| T18 | n | n | n | s | n | s | s | frase longa | frase pronta | baixo |
| T19 | n | n | n | s | – | n | s | 6 botões "(CSV)" "(PDF)" | "Compartilhar" com descrição | baixo |
| T20 | n | n | n | s | – | s | s | novo pedido escondido em menu; vazio duplicado | botão "Novo pedido" | médio |
| T21 | n | n | n | s | n | s | s | "Saldo · mínimo" | frase no topo, foto | baixo |
| T22 | n | n | n | s | n | n | s | B12; 6 botões; cancelar direto | 1 principal, resto em "Mais" | médio |
| T23 | n | n | s | s | n | n | s | B01; sem frase no topo | frase, foto, estados | médio |
| T24 | n | n | n | s | – | n | s | "Inventário"; vazio é o próprio título | "Conferir estoque" | baixo |
| T25 | s | n | n | s | n | n | s | sem foto; vazio vira "não encontrado" | frase, foto, progresso | baixo |
| T26 | n | n | n | s | – | n | – | B01; muitas seções | agrupar, estados | médio |
| T27 | s | n | s | n | – | s | s | ícones sem rótulo; B22; botão desativado sem motivo visível | rótulo e confirmação | baixo |
| T28 | s | n | s | n | – | s | s | igual T27 | igual | baixo |
| T29 | s | n | s | n | n | s | s | arquivar direto; "Telefone" vazio | confirmação com Desfazer | baixo |
| T30 | n | n | s | s | – | n | s | erro sem Tentar de novo; troca de papel sem aviso | estados e confirmação | baixo |
| T31 | n | n | n | s | – | s | s | "CSV", "UTF-8" | "Trazer produtos de uma planilha" | baixo |
| T32 | s | n | s | s | – | s | s | "OK" | verbo no botão | baixo |
| T33 | s | n | n | s | – | – | s | B20; "total investido" | nomes e texto | baixo |
| T34 | – | – | s | – | – | n | s | falha silenciosa; botão some sem Play Services | aviso e digitar código | baixo |
| T35 | s | – | n | – | – | – | s | "estoque baixo" | "acabando" | baixo |
| T36 | s | n | n | – | – | n | – | cores próprias; termo | tokens e texto | baixo |
| T37 | – | – | n | s | – | – | s | termo | texto | baixo |
| T38 | – | n | n | – | – | – | – | "sincronizar"; posição fixa a 80dp | texto e posição | baixo |

## 6. Sistema de design proposto

- **Cores:** marca mantida. Superfícies opacas. Novos nomes por significado: normal, atenção, perigo, sucesso, borda (3:1).
- **Texto:** 5 tamanhos (28, 22, 18, 16, 14 sp).
- **Espaço:** 8, 16, 24, 32 dp (4 só dentro de selos). Raios 8 e 16 dp. Elevação 0 e 2 dp.
- **Componentes:** `BarraTopo`, `CardProduto`, `FotoProduto`, `Chip`, `BotaoPrimario`, `BotaoSecundario`, `BotaoTexto`, `Campo`, `CampoDinheiro`, `EstadoTela` (com ação no vazio), `Aviso` com Desfazer, `DialogoConfirmacao`, `SeloStatus`.
- Sem dependência nova.

## 7. Plano, commits e divisão

Um commit por ID, entregue como patch em `patches-r*/`, na ordem abaixo. Nada é commitado.

| ID | Entrega | Bugs | Membro |
| :---- | :---- | :---- | :---- |
| R0-1 | Auditoria e plano | – | Ian |
| R1-1 | Tokens e tema | B15, B16 | Pedro |
| R1-2 | Componentes do sistema | – | Ian |
| R1-3 | Textos em pt-BR e termos simples | – | Mariah |
| R1-4 | Campo e formatador de dinheiro | B14 | Heitor |
| R2-1 | Sessão observada nas 7 telas | B01 | Ian |
| R2-2 | Card de produto opaco e coluna de quantidade | B02 | Pedro |
| R2-3 | Foto de ponta a ponta | B03, B04 | Pedro |
| R2-4 | Avisos de venda, movimentação e arquivar | B07, B08 | Ian |
| R2-5 | Ocultos sempre acessíveis; carrinho sem ocultos | B05, B06 | Pedro |
| R2-6 | Splash, sessão e Sem loja | B09, B10, B11 | Heitor |
| R3-1 | Produtos | – | Pedro |
| R3-2 | Cadastro e edição | B13 | Ian |
| R3-3 | Detalhe do produto | – | Ian |
| R3-4 | Estoque e folha Ajustar quantidade | – | Pedro |
| R3-5 | Vender | – | Ian |
| R3-6 | Históricos (T11, T12, T14) | – | Mariah |
| R3-7 | Resumo | B17, B18, B19 | Pedro |
| R3-8 | Análises e Compartilhar (T16 a T19) | – | Mariah |
| R3-9 | Perfil | – | Heitor |
| R3-10 | Compras (T20 a T23) | B12 | Pedro |
| R3-11 | Conferir estoque (T24, T25) e leitor | – | Ian |
| R3-12 | Cadastros (T27 a T30) | B22 | Mariah |
| R3-13 | Entrada e importação (T01 a T04, T31, T32) | – | Heitor |
| R3-14 | Notificação, widget, atalhos e Sobre | B20 | Mariah |
| R4-1 | Verificação em aparelho e checklist final | – | Ian |
| R4-2 | README e AGENTS | – | Heitor |

| Membro | IDs neste redesenho | Já registrados (F1 a F10) | Soma |
| :---- | :-: | :-: | :-: |
| Pedro | 8 | 27 | 35 |
| Ian | 9 | 25 | 34 |
| Mariah | 5 | 28 | 33 |
| Heitor | 5 | 27 | 32 |

B21 fica anotado e fora do plano.

Riscos gerais: os patches R dependem dos patches F ainda não commitados; a ordem importa. Mudar textos toca quase todos os arquivos de tela. Sem aparelho, nada de layout pode ser confirmado.

## 8. Decisões do grupo

| Nº | Pergunta | Sugestão |
| :---- | :---- | :---- |
| D1 | Só português? Isso remove `values-en/` e `values-es/` e muda o plano v2 e o `AGENTS.md` | Sim, só pt-BR |
| D2 | Desfazer venda: criar um registro de estorno (muda modelo e regras) ou só confirmar antes de finalizar? | Confirmar antes; estorno em outra rodada |
| D3 | O Storage está ativo (Blaze)? Sem ele a foto fica só no aparelho | Mostrar a foto local de todo jeito |
| D4 | Trocar "Total investido" por "Valor do estoque (preço de custo)"? | Sim |
| D5 | +/− no Estoque grava 1 unidade na hora, com Desfazer por movimento contrário, no local filtrado ou no padrão. Pode? | Sim |
| D6 | Variações, locais, lote, validade e código interno (SKU) continuam? | Sim, recolhidos em "Mais opções" |
| D7 | Categorias saem da fileira de chips para dentro de um quarto controle, ou do menu Ordenar? | Menu "Ordenar" com a categoria junto |
| D8 | Remover do Resumo as listas "por valor investido" e "por categoria" em texto? | Sim, os gráficos substituem |
| D9 | Cores novas de atenção, perigo e sucesso, fora das 3 da marca? | Sim, só para status |
| D10 | Detalhe do produto vira tela separada para todos os papéis? | Sim |
| D11 | Como testar: celular por USB ou baixar uma imagem de emulador? Com qual conta e projeto Firebase? | Emulador API 35 e conta de teste |
| D12 | Os IDs `R0-1` a `R4-2` e a divisão acima estão certos? | – |

## 9. O que foi e o que não foi verificado

**Feito:** leitura do código de tema, componentes, navegação, telas, ViewModels, casos de uso, dados principais, regras e textos; cálculo de contraste; `assembleDebug` e `lintDebug` em cópia.

**Não feito:** nenhuma execução do app; fonte 200%, 320dp, claro e escuro, rotação, offline, rede lenta, 1.000 produtos, nomes longos, valores grandes e todos os fluxos; console do Firebase. Os arquivos de exportação (CSV e PDF) e a importação da v1.0 não foram revisados linha a linha.
