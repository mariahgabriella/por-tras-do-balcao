# Índice dos prompts de IA

A autoria de cada arquivo está detalhada em [AUTORIA.md](AUTORIA.md).

Cada prompt tem um par: o arquivo em `prompts/` e a saída correspondente em `outputs/`, com o mesmo número no nome.

**Registros 47 em diante:** seguem a regra do `CLAUDE.md` (seção 7): sem o nome da ferramenta de IA e sem links. A coluna "Data no Git" fica vazia até o grupo fazer os commits. Os registros 47 a 50 têm nomes fora do padrão e ficam como estão.

**Sobre estes registros:** foram reconstruídos a partir do relatório de prompts do grupo, e não copiados das conversas originais. A coluna "Data no Git" mostra quando o arquivo resultante entrou no repositório. A ferramenta é a informada pelo grupo, pois o histórico do Git não a registra.

| Nº | Destino | Quem fez (Git) | Ferramenta (relatório) | Data no Git | Prompt | Saída |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 01 | AGENTS.md | Pedro e Ian | Claude (Chat) | 2026-09-23 | [prompt](prompts/01-agents-md-prompt.md) | [saída](outputs/01-agents-md-output.md) |
| 02 | docs/CANVAS.md | Pedro | Claude (Chat) | 2026-09-16 | [prompt](prompts/02-canvas-prompt.md) | [saída](outputs/02-canvas-output.md) |
| 03 | docs/PRD.md | Pedro | Claude (Chat) | 2026-09-23 | [prompt](prompts/03-prd-prompt.md) | [saída](outputs/03-prd-output.md) |
| 04 | docs/GUIA_GITHUB.md | Pedro | Claude (Chat) | 2026-10-07 | [prompt](prompts/04-guia-github-prompt.md) | [saída](outputs/04-guia-github-output.md) |
| 05 | docs/RUBRICA.md | Pedro | Claude (Chat) | 2026-10-07 | [prompt](prompts/05-rubrica-prompt.md) | [saída](outputs/05-rubrica-output.md) |
| 06 | docs/loja/descricao.md | Pedro | Claude (Chat) | 2026-10-07 | [prompt](prompts/06-loja-descricao-prompt.md) | [saída](outputs/06-loja-descricao-output.md) |
| 07 | docs/loja/privacidade.md | Pedro | Claude (Chat) | 2026-10-07 | [prompt](prompts/07-loja-privacidade-prompt.md) | [saída](outputs/07-loja-privacidade-output.md) |
| 08 | docs/USO_DE_IA/USO_DE_IA.md | Pedro e Mariah | Claude (Chat) | 2026-10-21 | [prompt](prompts/08-uso-de-ia-prompt.md) | [saída](outputs/08-uso-de-ia-output.md) |
| 09 | docs/USO_DE_IA/prompts/ e outputs/ (.gitkeep) | Pedro | Claude (Chat) | a confirmar | [prompt](prompts/09-pastas-prompts-outputs-prompt.md) | [saída](outputs/09-pastas-prompts-outputs-output.md) |
| 10 | README.md | Mariah e Pedro | Claude (Chat) | 2026-09-09 | [prompt](prompts/10-readme-prompt.md) | [saída](outputs/10-readme-output.md) |
| 11 | model/Produto.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/11-produto-entidade-prompt.md) | [saída](outputs/11-produto-entidade-output.md) |
| 12 | model/Estoque.kt | Ian | Gemini (Agent Mode) | 2026-10-08 | [prompt](prompts/12-estoque-entidade-prompt.md) | [saída](outputs/12-estoque-entidade-output.md) |
| 13 | model/Fornecedor.kt | Pedro | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/13-fornecedor-entidade-prompt.md) | [saída](outputs/13-fornecedor-entidade-output.md) |
| 14 | model/Usuario.kt | Heitor | Gemini (Agent Mode) | 2026-10-06 | [prompt](prompts/14-usuario-entidade-prompt.md) | [saída](outputs/14-usuario-entidade-output.md) |
| 15 | model/ModelosUi.kt | Mariah | Gemini (Chat) | 2026-10-07 | [prompt](prompts/15-modelos-ui-prompt.md) | [saída](outputs/15-modelos-ui-output.md) |
| 16 | model/EstoqueDao.kt | Ian | Gemini (Agent Mode) | 2026-10-08 | [prompt](prompts/16-estoque-dao-prompt.md) | [saída](outputs/16-estoque-dao-output.md) |
| 17 | model/UsuarioDao.kt | Heitor | Gemini (Agent Mode) | 2026-10-06 | [prompt](prompts/17-usuario-dao-prompt.md) | [saída](outputs/17-usuario-dao-output.md) |
| 18 | data/ProdutoDao.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/18-produto-dao-prompt.md) | [saída](outputs/18-produto-dao-output.md) |
| 19 | data/AppDatabase.kt | Mariah | Gemini (Agent Mode) | 2026-10-06 | [prompt](prompts/19-app-database-prompt.md) | [saída](outputs/19-app-database-output.md) |
| 20 | data/repository/ProdutoRepository.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/20-produto-repository-prompt.md) | [saída](outputs/20-produto-repository-output.md) |
| 21 | data/repository/EstoqueRepository.kt | Ian | Gemini (Agent Mode) | 2026-10-08 | [prompt](prompts/21-estoque-repository-prompt.md) | [saída](outputs/21-estoque-repository-output.md) |
| 22 | data/repository/UsuarioRepository.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/22-usuario-repository-prompt.md) | [saída](outputs/22-usuario-repository-output.md) |
| 23 | data/seguranca/SenhaHasher.kt | Heitor | Gemini (Chat) + Explain Code | 2026-10-07 | [prompt](prompts/23-senha-hasher-prompt.md) | [saída](outputs/23-senha-hasher-output.md) |
| 24 | data/local/SessaoManager.kt | Heitor | Gemini (Agent Mode) | 2026-10-06 | [prompt](prompts/24-sessao-manager-prompt.md) | [saída](outputs/24-sessao-manager-output.md) |
| 25 | data/local/TemaPreferences.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/25-tema-preferences-prompt.md) | [saída](outputs/25-tema-preferences-output.md) |
| 26 | data/remote/placeholder | Pedro | Claude (Chat) | 2026-10-07 | [prompt](prompts/26-remote-placeholder-prompt.md) | [saída](outputs/26-remote-placeholder-output.md) |
| 27 | AppContainer.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/27-app-container-prompt.md) | [saída](outputs/27-app-container-output.md) |
| 28 | util/Utilitarios.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/28-utilitarios-prompt.md) | [saída](outputs/28-utilitarios-output.md) |
| 29 | ui/navigation/NavTarget.kt e NavGraph.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/29-navegacao-prompt.md) | [saída](outputs/29-navegacao-output.md) |
| 30 | ui/components/Componentes.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/30-componentes-prompt.md) | [saída](outputs/30-componentes-output.md) |
| 31 | ui/features/splash/SplashScreen.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/31-splash-prompt.md) | [saída](outputs/31-splash-output.md) |
| 32 | ui/features/login/LoginScreen.kt e LoginViewModel.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/32-login-prompt.md) | [saída](outputs/32-login-output.md) |
| 33 | ui/features/principal/PrincipalScreen.kt e ProdutoViewModel.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/33-principal-prompt.md) | [saída](outputs/33-principal-output.md) |
| 34 | ui/features/produto/ProdutoFormScreen.kt e ProdutoFormViewModel.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/34-produto-form-prompt.md) | [saída](outputs/34-produto-form-output.md) |
| 35 | ui/features/estoque/EstoqueScreen.kt e EstoqueViewModel.kt | Ian | Gemini (Agent Mode) | 2026-10-08 | [prompt](prompts/35-estoque-tela-prompt.md) | [saída](outputs/35-estoque-tela-output.md) |
| 36 | ui/features/relatorio/RelatorioScreen.kt e RelatorioViewModel.kt | Mariah | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/36-relatorio-prompt.md) | [saída](outputs/36-relatorio-output.md) |
| 37 | ui/features/perfil/PerfilScreen.kt e PerfilViewModel.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/37-perfil-prompt.md) | [saída](outputs/37-perfil-output.md) |
| 38 | ui/features/about/AboutScreen.kt | Pedro | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/38-sobre-prompt.md) | [saída](outputs/38-sobre-output.md) |
| 39 | ui/features/fornecedor/FornecedorScreen.kt | Pedro | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/39-fornecedor-tela-prompt.md) | [saída](outputs/39-fornecedor-tela-output.md) |
| 40 | MainActivity.kt | Heitor | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/40-main-activity-prompt.md) | [saída](outputs/40-main-activity-output.md) |
| 41 | ui/theme/Color.kt, Theme.kt e Type.kt | Mariah | Gemini (Chat) | 2026-10-07 | [prompt](prompts/41-tema-cores-prompt.md) | [saída](outputs/41-tema-cores-output.md) |
| 42 | res/drawable/ic_logo_balcao.xml | Mariah | Gemini (Chat) | 2026-10-07 | [prompt](prompts/42-logo-prompt.md) | [saída](outputs/42-logo-output.md) |
| 43 | res/drawable/ic_launcher_foreground.xml e ic_launcher_background.xml | Heitor | Gemini (Chat) | 2026-10-07 | [prompt](prompts/43-icone-launcher-prompt.md) | [saída](outputs/43-icone-launcher-output.md) |
| 44 | res/values/strings*.xml (7 arquivos) | Ian e Heitor e Mariah e Pedro | Gemini (Agent Mode) | 2026-10-07 | [prompt](prompts/44-strings-prompt.md) | [saída](outputs/44-strings-output.md) |
| 45 | app/build.gradle.kts e gradle/libs.versions.toml | Heitor | Gemini (Chat) | 2026-09-30 | [prompt](prompts/45-gradle-room-prompt.md) | [saída](outputs/45-gradle-room-output.md) |
| 46 | rules.keep e .gitignore (raiz e app/) | Heitor e Mariah | Claude (Chat) | 2026-09-09 | [prompt](prompts/46-gitignore-keep-prompt.md) | [saída](outputs/46-gitignore-keep-output.md) |
| 47 | (registro antigo, nome fora do padrão) | a confirmar |  |  |  |  |
| 48 | (registro antigo, nome fora do padrão) | a confirmar |  |  |  |  |
| 49 | (registro antigo, nome fora do padrão) | a confirmar |  |  |  |  |
| 50 | (registro antigo, nome fora do padrão) | a confirmar |  |  |  |  |
| 51 | ui/features/principal/PrincipalScreen.kt | Ian |  |  |  |  |
| 52 | ui/features/principal/PrincipalScreen.kt | Pedro |  |  |  |  |
| 53 | ui/features/estoque/EstoqueViewModel.kt | 1 |  |  |  |  |
| 54 | ui/features/estoque/EstoqueScreen.kt | Heitor |  |  |  |  |
| 55 | ui/features/relatorio/RelatorioViewModel.kt | Ian |  |  |  |  |
| 56 | ui/features/relatorio/RelatorioScreen.kt | Pedro |  |  |  |  |
| 57 | gradle/libs.versions.toml | Heitor |  |  |  |  |
| 58 | App.kt | Heitor |  |  |  |  |
| 59 | firestore.rules | Heitor |  |  |  |  |
| 60 | storage.rules | Heitor |  |  |  |  |
| 61 | firestore.indexes.json | Heitor |  |  |  |  |
| 62 | app/build.gradle.kts | Heitor |  |  |  |  |
| 63 | domain/Resultado.kt | Heitor |  |  |  |  |
| 64 | ui/UiState.kt | Pedro |  |  |  |  |
| 65 | app/build.gradle.kts e ExampleInstrumentedTest.kt | Heitor | Claude Code | 2026-11-25 |  |  |
| 66 | .gitignore | Heitor | Claude Code | 2026-11-25 |  |  |
| 67 | gradle/gradle-daemon-jvm.properties | Heitor | Claude Code | 2026-11-25 |  |  |
| 68 | data/prefs/PreferenciasRepository.kt | Pedro |  |  |  |  |
| 69 | AppContainer.kt | Heitor |  |  |  |  |
| 70 | util/Dinheiro.kt | Ian |  |  |  |  |
| 71 | util/Texto.kt | Pedro |  |  |  |  |
| 72 | MainActivity.kt | Heitor |  |  |  |  |
| 73 | MainActivity.kt | Pedro |  |  |  |  |
| 74 | data/auth/GoogleAuthRepository.kt | Pedro |  |  |  |  |
| 75 | data/firebase/SessaoRepository.kt | Heitor |  |  |  |  |
| 76 | data/firebase/SessaoRepository.kt | Mariah |  |  |  |  |
| 77 | ui/features/splash/SplashScreen.kt | Pedro |  |  |  |  |
| 78 | ui/features/login/LoginScreen.kt | Mariah |  |  |  |  |
| 79 | ui/features/semloja/SemLojaScreen.kt | Mariah |  |  |  |  |
| 80 | data/firebase/LojaRepository.kt | Pedro |  |  |  |  |
| 81 | data/firebase/EquipeRepository.kt | Mariah |  |  |  |  |
| 82 | ui/features/equipe/EquipeScreen.kt | Pedro |  |  |  |  |
| 83 | ui/features/perfil/PerfilScreen.kt | Pedro |  |  |  |  |
| 84 | data/auth/GoogleAuthRepository.kt | Mariah |  |  |  |  |
| 85 | data/local/SessaoManager.kt | Heitor |  |  |  |  |
| 86 | domain/Permissoes.kt | Heitor |  |  |  |  |
| 87 | data/legado/AppDatabase.kt | Heitor |  |  |  |  |
| 88 | data/legado/AppDatabase.kt | Heitor |  |  |  |  |
| 89 | data/legado/LegadoRoomRepository.kt | Heitor |  |  |  |  |
| 90 | domain/usecase/ImportarLegado.kt | Mariah |  |  |  |  |
| 91 | ui/features/importacao/ImportacaoViewModel.kt | Pedro |  |  |  |  |
| 92 | ui/features/semloja/SemLojaViewModel.kt | Pedro |  |  |  |  |
| 93 | domain/usecase/ImportarLegado.kt | Heitor |  |  |  |  |
| 94 | domain/model/Produto.kt | Ian |  |  |  |  |
| 95 | data/firebase/FirestoreProdutoRepository.kt | Ian |  |  |  |  |
| 96 | domain/usecase/FiltrarProdutos.kt | Pedro |  |  |  |  |
| 97 | domain/usecase/AplicarMovimento.kt | Mariah |  |  |  |  |
| 98 | ui/features/principal/PrincipalScreen.kt | Ian |  |  |  |  |
| 99 | domain/usecase/OrdenarProdutos.kt | Ian |  |  |  |  |
| 100 | ui/features/produto/ProdutoFormScreen.kt | Ian |  |  |  |  |
| 101 | domain/usecase/ValidarProduto.kt | Ian |  |  |  |  |
| 102 | data/firebase/EscritaDeCusto.kt | Ian |  |  |  |  |
| 103 | ui/features/categorias/CategoriasScreen.kt | Ian |  |  |  |  |
| 104 | ui/features/produto/EscolhaDeFoto.kt | Heitor |  |  |  |  |
| 105 | data/storage/UploadFotoWorker.kt | Ian |  |  |  |  |
| 106 | ui/components/FotoProduto.kt | Mariah |  |  |  |  |
| 107 | ui/components/LeitorDeCodigo.kt | Ian |  |  |  |  |
| 108 | domain/usecase/AgruparVariacoes.kt | Ian |  |  |  |  |
| 109 | data/repository/ProdutoRepository.kt | Heitor |  |  |  |  |
| 110 | domain/usecase/AplicarMovimento.kt | Heitor |  |  |  |  |
| 111 | ui/features/locais/LocaisScreen.kt | Ian |  |  |  |  |
| 112 | ui/features/estoque/EstoqueScreen.kt | Ian |  |  |  |  |
| 113 | ui/features/movimentar/FolhaMovimentar.kt | Pedro |  |  |  |  |
| 114 | ui/features/movimentar/FolhaMovimentar.kt | Heitor |  |  |  |  |
| 115 | ui/features/movimentacoes/MovimentacoesScreen.kt | Ian |  |  |  |  |
| 116 | ui/features/produto/ProdutoFormScreen.kt | Heitor |  |  |  |  |
| 117 | ui/features/inventario/ContagemScreen.kt | Ian |  |  |  |  |
| 118 | domain/usecase/ConcluirInventario.kt | Ian |  |  |  |  |
| 119 | ui/features/fornecedor/FornecedorScreen.kt | Pedro |  |  |  |  |
| 120 | ui/features/produto/SecaoFornecedores.kt | Pedro |  |  |  |  |
| 121 | ui/features/custo/HistoricoCustoScreen.kt | Pedro |  |  |  |  |
| 122 | ui/features/compras/PedidoScreen.kt | Pedro |  |  |  |  |
| 123 | domain/usecase/SugerirReposicao.kt | Pedro |  |  |  |  |
| 124 | domain/usecase/ReceberPedido.kt | Pedro |  |  |  |  |
| 125 | domain/usecase/CalcularRelatorios.kt | Mariah |  |  |  |  |
| 126 | ui/components/Margem.kt | Ian |  |  |  |  |
| 127 | ui/features/venda/VendaScreen.kt | Mariah |  |  |  |  |
| 128 | domain/usecase/FinalizarVenda.kt | Mariah |  |  |  |  |
| 129 | ui/features/venda/HistoricoVendasScreen.kt | Mariah |  |  |  |  |
| 130 | ui/features/relatorio/RelatorioScreen.kt | Mariah |  |  |  |  |
| 131 | ui/features/relatorio/SecaoCategorias.kt | Mariah |  |  |  |  |
| 132 | ui/components/GraficoColunas.kt | Mariah |  |  |  |  |
| 133 | ui/features/analise/CurvaAbcViewModel.kt | Mariah |  |  |  |  |
| 134 | ui/features/analise/GiroViewModel.kt | Mariah |  |  |  |  |
| 135 | ui/features/analise/ParadosViewModel.kt | Heitor |  |  |  |  |
| 136 | ui/features/perfil/PerfilViewModel.kt | Mariah |  |  |  |  |
| 137 | data/arquivos/CsvExportador.kt | Mariah |  |  |  |  |
| 138 | ui/features/exportar/ExportarScreen.kt | Mariah |  |  |  |  |
| 139 | app/src/main/res/xml/file_paths.xml | Ian |  |  |  |  |
| 140 | data/arquivos/CsvImportador.kt | Mariah |  |  |  |  |
| 141 | ui/features/importarcsv/ImportarCsvScreen.kt | Mariah |  |  |  |  |
| 142 | domain/usecase/ImportarCsv.kt | Mariah |  |  |  |  |
| 143 | data/arquivos/PdfRelatorio.kt | Heitor |  |  |  |  |
| 144 | ui/features/compras/PedidoViewModel.kt | Heitor |  |  |  |  |
| 145 | ui/components/CompartilharTexto.kt | Mariah |  |  |  |  |
| 146 | work/EstoqueBaixoWorker.kt | Pedro |  |  |  |  |
| 147 | domain/usecase/CalcularAviso.kt | Pedro |  |  |  |  |
| 148 | work/AvisoDeEstoque.kt | Pedro |  |  |  |  |
| 149 | ui/features/perfil/SecaoAvisos.kt | Pedro |  |  |  |  |
| 150 | widget/EstoqueBaixoWidget.kt | Pedro |  |  |  |  |
| 151 | app/src/main/res/xml/shortcuts.xml | Pedro |  |  |  |  |
| 152 | ui/components/Autenticacao.kt | Ian |  |  |  |  |
| 153 | ui/bloqueio/ControleDeBloqueio.kt | Ian |  |  |  |  |
| 154 | ui/bloqueio/TelaBloqueio.kt | Ian |  |  |  |  |
| 155 | ui/features/principal/PrincipalScreen.kt | Heitor |  |  |  |  |
| 156 | ui/navigation/BarraDeNavegacao.kt | Mariah |  |  |  |  |
| 157 | ui/components/MenuOpcoes.kt | Ian |  |  |  |  |
| 158 | app/src/main/res/values-en | Mariah |  |  |  |  |
| 159 | app/src/main/res/values-es | Mariah |  |  |  |  |
| 160 | app/src/main/res/xml/locales_config.xml | Pedro |  |  |  |  |
| 161 | ui/components/Componentes.kt | Heitor |  |  |  |  |
| 162 | ui/components/Componentes.kt | Ian |  |  |  |  |
| 163 | ui/features/principal/ItemProduto.kt | Ian |  |  |  |  |
| 164 | app/proguard-rules.pro | Heitor |  |  |  |  |
| 165 | app/build.gradle.kts | Heitor |  |  |  |  |
| 166 | app/src/main/res/xml/backup_rules.xml | Heitor |  |  |  |  |
| 167 | docs/PRD.md | Mariah |  |  |  |  |
| 168 | README.md | Heitor |  |  |  |  |
| 169 | docs/loja/privacidade.md | Pedro |  |  |  |  |
| 170 | docs/redesign/AUDITORIA.md | Ian |  |  |  |  |
| 171 | ui/theme/Tokens.kt | Pedro |  |  |  |  |
| 172 | res/values/strings_*.xml | Mariah |  |  |  |  |
| 173 | ui/components/CardProduto.kt | Ian |  |  |  |  |
| 174 | util/Dinheiro.kt e ui/components/CampoDinheiro.kt | Heitor |  |  |  |  |
| 175 | docs/redesign/PROXIMO_PASSO.md | Heitor |  |  |  |  |
| 176 | redesign/ (pasta na raiz do PTDB) | Heitor |  |  |  |  |
| 177 | ui/FluxoDaLoja.kt e os 7 ViewModels de sessão | Ian |  |  |  |  |
| 178 | ui/features/principal/ItemProduto.kt | Pedro |  |  |  |  |
| 179 | ui/components/FotoProduto.kt | Pedro |  |  |  |  |
| 180 | ui/features/venda/VendaScreen.kt e ui/navigation/NavGraph.kt | Ian |  |  |  |  |
| 181 | ui/features/principal/ProdutoViewModel.kt e ui/features/venda/VendaViewModel.kt | Pedro |  |  |  |  |
| 182 | data/firebase/SessaoRepository.kt | Heitor |  |  |  |  |
| 183 | ui/features/principal/FiltrosProdutos.kt | Pedro |  |  |  |  |
| 184 | ui/features/produto/ProdutoFormScreen.kt | Ian |  |  |  |  |
| 185 | ui/features/produto/ProdutoDetalheScreen.kt | Ian |  |  |  |  |
| 186 | ui/features/estoque/EstoqueScreen.kt | Pedro |  |  |  |  |
| 187 | ui/features/venda/VendaScreen.kt | Ian |  |  |  |  |
| 188 | ui/features/movimentacoes/MovimentacoesScreen.kt | Mariah |  |  |  |  |
| 189 | ui/features/relatorio/RelatorioScreen.kt | Pedro |  |  |  |  |
| 190 | ui/features/analise/AnaliseScreen.kt | Mariah |  |  |  |  |
| 191 | ui/features/perfil/PerfilScreen.kt | Heitor |  |  |  |  |
| 192 | ui/features/compras/PedidoScreen.kt | Pedro |  |  |  |  |
| 193 | ui/features/inventario/ContagemScreen.kt | Ian |  |  |  |  |
| 194 | ui/features/categorias/CategoriasScreen.kt | Mariah |  |  |  |  |
| 195 | ui/features/login/LoginScreen.kt | Heitor |  |  |  |  |
| 196 | ui/features/about/AboutScreen.kt | Mariah |  |  |  |  |
| 197 | docs/checklist-final.md | Ian |  |  |  |  |
| 198 | README.md | Heitor |  |  |  |  |
| 199 | ui/features/produto/ProdutoFormViewModel.kt | Heitor |  |  |  |  |
| 200 | data/arquivos/CsvImportador.kt | Heitor |  |  |  |  |
| 201 | firestore.rules | Heitor |  |  |  |  |
| 202 | data/firebase/EnvioLote.kt | Heitor |  |  |  |  |
| 203 | data/storage/UploadFotoWorker.kt | Heitor |  |  |  |  |
| 204 | ui/features/estoque/EstoqueViewModel.kt | Pedro |  |  |  |  |
| 205 | ui/features/principal/ProdutoViewModel.kt | Pedro |  |  |  |  |
| 206 | ui/features/venda/VendaScreen.kt | Pedro |  |  |  |  |
| 207 | data/auth/GoogleAuthRepository.kt | Heitor |  |  |  |  |
| 208 | ui/features/perfil/PerfilViewModel.kt | Pedro |  |  |  |  |
| 209 | ui/components/BotaoFlutuante.kt | Mariah |  |  |  |  |
| 210 | ui/features/principal/PrincipalScreen.kt | Mariah |  |  |  |  |
| 211 | ui/navigation/RotasDoGrafo.kt | Heitor |  |  |  |  |
| 212 | README.md | Ian |  |  |  |  |
| 213 | docs/USO_DE_IA/INDICE.md | Ian |  |  |  |  |
| 214 | docs/checklist-final.md | Ian |  |  |  |  |
