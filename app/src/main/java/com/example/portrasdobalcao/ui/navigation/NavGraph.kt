package com.example.portrasdobalcao.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.portrasdobalcao.ui.features.perfil.SecoesDoAparelho
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.portrasdobalcao.ui.features.estoque.FiltrosEstoque
import com.example.portrasdobalcao.ui.features.analise.RotaParados
import com.example.portrasdobalcao.ui.features.analise.RotaGiro
import com.example.portrasdobalcao.ui.features.analise.RotaCurvaAbc
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.ui.features.venda.HistoricoVendasScreen
import com.example.portrasdobalcao.ui.features.venda.HistoricoVendasViewModel
import com.example.portrasdobalcao.ui.features.custo.HistoricoCustoScreen
import com.example.portrasdobalcao.ui.features.custo.HistoricoCustoViewModel
import com.example.portrasdobalcao.ui.features.inventario.InventariosScreen
import com.example.portrasdobalcao.ui.features.inventario.InventariosViewModel
import com.example.portrasdobalcao.ui.features.movimentacoes.MovimentacoesScreen
import com.example.portrasdobalcao.ui.features.movimentacoes.MovimentacoesViewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.portrasdobalcao.AppContainer
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.features.estoque.EstoqueScreen
import com.example.portrasdobalcao.ui.features.estoque.EstoqueViewModel
import com.example.portrasdobalcao.ui.features.login.LoginScreen
import com.example.portrasdobalcao.ui.features.login.LoginViewModel
import com.example.portrasdobalcao.ui.features.perfil.PerfilScreen
import com.example.portrasdobalcao.ui.features.perfil.PerfilViewModel
import com.example.portrasdobalcao.ui.features.principal.PrincipalScreen
import com.example.portrasdobalcao.ui.features.principal.ProdutoViewModel
import com.example.portrasdobalcao.ui.features.relatorio.RelatorioScreen
import com.example.portrasdobalcao.ui.features.relatorio.RelatorioViewModel
import com.example.portrasdobalcao.ui.features.about.AboutScreen
import com.example.portrasdobalcao.ui.features.splash.SplashScreen
import com.example.portrasdobalcao.util.fabrica

private data class ItemBarra(val rota: String, val rotulo: Int, val icone: ImageVector)

private val itensBarra = listOf(
    ItemBarra(NavTarget.Principal.route, R.string.nav_produtos, Icons.Outlined.Inventory2),
    ItemBarra(NavTarget.Estoque.route, R.string.nav_estoque, Icons.Outlined.Category),
    ItemBarra(NavTarget.Relatorio.route, R.string.nav_relatorio, Icons.Outlined.BarChart),
    ItemBarra(NavTarget.Perfil.route, R.string.nav_perfil, Icons.Outlined.Person),
)

/** Vai para uma aba da barra inferior sem empilhar telas repetidas. */
private fun NavController.irParaAba(rota: String) {
    navigate(rota) {
        popUpTo(NavTarget.Principal.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Abre uma rota limpando toda a pilha (Splash/Login -> Principal, Sair -> Login). */
private fun NavController.irLimpandoPilha(rota: String) {
    navigate(rota) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

// Rotas de antes de entrar na loja.
private val rotasDeEntrada = setOf(NavTarget.Splash.route, NavTarget.Login.route, NavTarget.SemLoja.route)

// Leva à tela que combina com a sessão, sem repetir a navegação se já estiver nela.
private fun NavController.irParaSessao(sessao: EstadoSessao) {
    val atual = currentDestination?.route ?: return
    val destino = when (sessao) {
        EstadoSessao.Carregando -> return
        // Erro de leitura: antes de entrar na loja, a Splash mostra o erro com "Tentar de novo".
        is EstadoSessao.Erro -> if (atual in rotasDeEntrada) NavTarget.Splash.route else return
        EstadoSessao.Deslogado -> NavTarget.Login.route
        is EstadoSessao.SemLoja -> NavTarget.SemLoja.route
        is EstadoSessao.ComLoja -> if (atual in rotasDeEntrada) NavTarget.Principal.route else return
    }
    if (atual != destino) irLimpandoPilha(destino)
}

// Desenha a navegação do app e reage a entrar, sair e perder o acesso à loja.
@Composable
fun NavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    // Barra inferior oculta em splash e login.
    val mostrarBarra = rotaAtual != null && rotaAtual != NavTarget.Splash.route && rotaAtual != NavTarget.Login.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    itensBarra.forEach { item ->
                        NavigationBarItem(
                            selected = rotaAtual == item.rota,
                            onClick = { navController.irParaAba(item.rota) },
                            icon = { Icon(item.icone, contentDescription = null) },
                            label = { Text(stringResource(item.rotulo)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        val modificador = if (mostrarBarra) Modifier.padding(padding).consumeWindowInsets(padding) else Modifier

        NavHost(
            navController = navController,
            startDestination = NavTarget.Splash.route,
            modifier = modificador,
        ) {
            // ---------- Splash ----------
            composable(NavTarget.Splash.route) {
                val logado = remember { container.sessaoManager.estaLogado() }
                SplashScreen(
                    sessaoPronta = sessao != EstadoSessao.Carregando && sessao !is EstadoSessao.Erro,
                    sessaoComErro = sessao is EstadoSessao.Erro,
                    onTentarDeNovo = container.sessaoRepository::tentarDeNovo,
                    onPronto = { navController.irParaSessao(sessao) },
                )
            }

            // ---------- Login ----------
            composable(NavTarget.Login.route) {
                val vm: LoginViewModel = viewModel(factory = fabrica { LoginViewModel(container.usuarioRepository, container.sessaoManager) })
                val estado by vm.estado.collectAsState()
                LoginScreen(
                    estado = estado,
                    onNomeLojaChange = vm::onNomeLojaChange,
                    onNomeGestorChange = vm::onNomeGestorChange,
                    onCategoriaChange = vm::onCategoriaChange,
                    onCodigoChange = vm::onCodigoChange,
                    onCriar = vm::criar,
                    onEntrarPorConvite = vm::entrarPorConvite,
                    onSair = vm::sair,
                )
            }

            // ---------- Equipe ----------
            composable(NavTarget.Equipe.route) {
                val vm: EquipeViewModel = viewModel(
                    factory = fabrica { EquipeViewModel(container.sessaoRepository, container.equipeRepository) }
                )
                val estado by vm.estado.collectAsState()
                EquipeScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onMudarPapel = vm::mudarPapel,
                    onPedirRemocao = vm::pedirRemocao,
                    onConfirmarRemocao = vm::confirmarRemocao,
                    onCancelarRemocao = vm::cancelarRemocao,
                    onPapelDoConviteChange = vm::onPapelDoConviteChange,
                    onGerarConvite = vm::gerarConvite,
                    onApagarConvite = vm::apagarConvite,
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            // ---------- Categorias ----------
            composable(NavTarget.Categorias.route) {
                val vm: CategoriasViewModel = viewModel(
                    factory = fabrica {
                        CategoriasViewModel(
                            container.sessaoRepository,
                            container.categoriaRepository,
                            container.catalogoRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                CategoriasScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onAbrirEdicao = vm::abrirEdicao,
                    onNomeChange = vm::onNomeChange,
                    onSalvar = vm::salvar,
                    onFechar = vm::fecharEdicao,
                    onRemover = vm::remover,
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            // ---------- Locais ----------
            composable(NavTarget.Locais.route) {
                val vm: LocaisViewModel = viewModel(
                    factory = fabrica {
                        LocaisViewModel(
                            container.sessaoRepository,
                            container.localRepository,
                            container.catalogoRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                LocaisScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onAbrirEdicao = vm::abrirEdicao,
                    onNomeChange = vm::onNomeChange,
                    onSalvar = vm::salvar,
                    onFechar = vm::fecharEdicao,
                    onRemover = vm::remover,
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            // ---------- Histórico ----------
            composable(
                route = NavTarget.Movimentacoes.route,
                arguments = listOf(
                    navArgument(NavTarget.Movimentacoes.ARG_PRODUTO) {
                        type = NavType.StringType
                        nullable = true
                    }
                ),
            ) { entrada ->
                val produtoId = entrada.arguments?.getString(NavTarget.Movimentacoes.ARG_PRODUTO)
                val vm: MovimentacoesViewModel = viewModel(
                    factory = fabrica {
                        MovimentacoesViewModel(
                            container.sessaoRepository,
                            container.movimentoRepository,
                            container.catalogoRepository,
                            container.localRepository,
                            container.pedidoCompraRepository,
                            produtoId,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                MovimentacoesScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onFiltrosChange = vm::onFiltrosChange,
                    onCarregarMais = vm::carregarMais,
                )
            }

            // ---------- Inventário ----------
            composable(NavTarget.Inventarios.route) {
                val vm: InventariosViewModel = viewModel(
                    factory = fabrica {
                        InventariosViewModel(
                            container.sessaoRepository,
                            container.inventarioRepository,
                            container.localRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                InventariosScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onIniciar = { localId ->
                        vm.iniciar(localId)?.let { navController.navigate(NavTarget.Contagem.criarRota(it)) }
                    },
                    onAbrir = { navController.navigate(NavTarget.Contagem.criarRota(it)) },
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }
            composable(NavTarget.Contagem.route) { entrada ->
                val id = entrada.arguments?.getString(NavTarget.Contagem.ARG_ID).orEmpty()
                RotaContagem(container, navController, id)
            }

            // ---------- Fornecedores ----------
            composable(NavTarget.Fornecedores.route) {
                RotaFornecedores(container, navController)
            }

            // ---------- Histórico de custo ----------
            composable(NavTarget.HistoricoCusto.route) { entrada ->
                val id = entrada.arguments?.getString(NavTarget.HistoricoCusto.ARG_ID).orEmpty()
                val vm: HistoricoCustoViewModel = viewModel(
                    factory = fabrica {
                        HistoricoCustoViewModel(
                            container.sessaoRepository,
                            container.catalogoRepository,
                            container.equipeRepository,
                            id,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                HistoricoCustoScreen(estado, { navController.popBackStack() }, vm::tentarDeNovo)
            }

            // ---------- Compras ----------
            composable(NavTarget.Compras.route) {
                RotaCompras(container, navController)
            }
            composable(NavTarget.Recebimento.route) { entrada ->
                val id = entrada.arguments?.getString(NavTarget.Recebimento.ARG_ID).orEmpty()
                RotaRecebimento(container, navController, id)
            }
            composable(NavTarget.Reposicao.route) {
                RotaReposicao(container, navController)
            }
            composable(
                route = NavTarget.Pedido.route,
                arguments = listOf(NavTarget.Pedido.ARG_ID, NavTarget.Pedido.ARG_FORNECEDOR).map {
                    navArgument(it) {
                        type = NavType.StringType
                        nullable = true
                    }
                },
            ) { entrada ->
                RotaPedido(
                    container,
                    navController,
                    entrada.arguments?.getString(NavTarget.Pedido.ARG_ID),
                    entrada.arguments?.getString(NavTarget.Pedido.ARG_FORNECEDOR),
                )
            }

            // ---------- Principal ----------
            composable(NavTarget.Principal.route) { entrada ->
                val vm: ProdutoViewModel = viewModel(factory = fabrica { ProdutoViewModel(container.produtoRepository) })
                val estado by vm.estado.collectAsState()

                // Mensagem enviada pela tela de cadastro/edição ao voltar.
                val mensagem by entrada.savedStateHandle
                    .getStateFlow<String?>(NavTarget.CHAVE_MENSAGEM, null)
                    .collectAsState()
                LaunchedEffect(mensagem) {
                    mensagem?.let {
                        vm.mostrarMensagemDoFormulario(it)
                        entrada.savedStateHandle[NavTarget.CHAVE_MENSAGEM] = null
                    }
                }

                PrincipalScreen(
                    estado = estado,
                    onBuscaChange = vm::onBuscaChange,
                    onNovoProduto = { navController.navigate(NavTarget.ProdutoNovo.route) },
                    onEditarProduto = { id -> navController.navigate(NavTarget.ProdutoEditar.criarRota(id)) },
                    onAbrirRelatorio = { navController.irParaAba(NavTarget.Relatorio.route) },
                    onSolicitarExclusao = vm::solicitarExclusao,
                    onConfirmarExclusao = vm::confirmarExclusao,
                    onCancelarExclusao = vm::cancelarExclusao,
                    onDesfazerExclusao = vm::desfazerExclusao,
                    onSnackbarConsumida = vm::snackbarConsumida,
                    onTentarDeNovo = vm::carregar,
                )
            }

            // ---------- Cadastro / edição de produto ----------
            composable(NavTarget.ProdutoNovo.route) {
                RotaProdutoForm(container, navController, produtoId = null)
            }
            composable(
                route = NavTarget.ProdutoEditar.route,
                arguments = listOf(navArgument(NavTarget.ProdutoEditar.ARG_ID) { type = NavType.LongType }),
            ) { entrada ->
                RotaProdutoForm(container, navController, produtoId = entrada.arguments?.getLong(NavTarget.ProdutoEditar.ARG_ID))
            }

            // ---------- Relatório ----------
            composable(NavTarget.Relatorio.route) {
                val vm: RelatorioViewModel = viewModel(factory = fabrica { RelatorioViewModel(container.produtoRepository) })
                val estado by vm.estado.collectAsState()
                RelatorioScreen(
                    estado = estado,
                    onPeriodoChange = vm::onPeriodoChange,
                    analises = listOf(
                        R.string.abc_titulo to { navController.navigate(NavTarget.CurvaAbc.route) },
                        R.string.giro_titulo to { navController.navigate(NavTarget.Giro.route) },
                        R.string.parados_titulo to { navController.navigate(NavTarget.Parados.route) },
                    ),
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            composable(NavTarget.CurvaAbc.route) {
                RotaCurvaAbc(container) { navController.popBackStack() }
            }

            composable(NavTarget.Giro.route) {
                RotaGiro(container) { navController.popBackStack() }
            }

            composable(NavTarget.Parados.route) {
                RotaParados(container) { navController.popBackStack() }
            }

            // ---------- Estoque ----------
            composable(NavTarget.Estoque.route) {
                val vm: EstoqueViewModel = viewModel(factory = fabrica { EstoqueViewModel(container.produtoRepository) })
                val estado by vm.estado.collectAsState()
                EstoqueScreen(
                    estado = estado,
                    onFiltroBaixoChange = vm::onFiltroBaixoChange,
                    onItemClick = vm::abrirMovimentacao,
                    onFecharMovimentacao = vm::fecharMovimentacao,
                    onTipoChange = vm::onTipoChange,
                    onQuantidadeChange = vm::onQuantidadeChange,
                    onConfirmar = vm::confirmar,
                    onResultadoConsumido = vm::resultadoConsumido,
                    onTentarDeNovo = vm::carregar,
                )
            }

            // ---------- Perfil ----------
            composable(NavTarget.Perfil.route) {
                val vm: PerfilViewModel = viewModel(
                    factory = fabrica {
                        PerfilViewModel(
                            container.sessaoRepository,
                            container.authRepository,
                            container.lojaRepository,
                            container.catalogoRepository,
                            container.preferenciasRepository,
                            container.sessaoManager,
                        )
                    }
                )
                val estado by vm.estado.collectAsState()
                PerfilScreen(
                    estado = estado,
                    onFotoEscolhida = vm::onFotoEscolhida,
                    onTemaChange = vm::onTemaChange,
                    onAbrirEditarDados = vm::abrirEditarDados,
                    onAbrirAlterarSenha = vm::abrirAlterarSenha,
                    onAbrirSobre = { navController.navigate(NavTarget.About.route) },
                    onPedirSair = vm::pedirSair,
                    onConfirmarSair = vm::confirmarSair,
                    onFecharDialogo = vm::fecharDialogo,
                    onEditNomeLojaChange = vm::onEditNomeLojaChange,
                    onEditGestorChange = vm::onEditGestorChange,
                    onEditCategoriaChange = vm::onEditCategoriaChange,
                    onSalvarDados = vm::salvarDados,
                    onSenhaAtualChange = vm::onSenhaAtualChange,
                    onSenhaNovaChange = vm::onSenhaNovaChange,
                    onSenhaConfirmarChange = vm::onSenhaConfirmarChange,
                    onSalvarSenha = vm::salvarSenha,
                    onMensagemConsumida = vm::mensagemConsumida,
                    onIrParaLogin = { navController.irLimpandoPilha(NavTarget.Login.route) },
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            // ---------- Sobre ----------
            composable(NavTarget.About.route) {
                val contexto = LocalContext.current
                val versao = remember {
                    runCatching { contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName }
                        .getOrNull().orEmpty()
                }
                AboutScreen(
                    versao = versao,
                    integrantes = stringArrayResource(R.array.sobre_integrantes).toList(),
                    onVoltar = { navController.popBackStack() },
                )
            }
        }
    }
}
