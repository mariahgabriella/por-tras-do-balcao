package com.example.portrasdobalcao.ui.navigation

import com.example.portrasdobalcao.ui.features.perfil.SecoesDoAparelho
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.portrasdobalcao.ui.features.estoque.FiltrosEstoque
import com.example.portrasdobalcao.ui.features.importarcsv.ImportarCsvScreen
import com.example.portrasdobalcao.ui.features.importarcsv.ImportarCsvViewModel
import com.example.portrasdobalcao.ui.features.exportar.ExportarScreen
import com.example.portrasdobalcao.ui.features.exportar.ExportarViewModel
import com.example.portrasdobalcao.ui.features.analise.RotaParados
import com.example.portrasdobalcao.ui.features.analise.RotaGiro
import com.example.portrasdobalcao.ui.features.analise.RotaCurvaAbc
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.ui.features.venda.HistoricoVendasScreen
import com.example.portrasdobalcao.ui.features.venda.HistoricoVendasViewModel
import androidx.compose.material.icons.outlined.PointOfSale
import com.example.portrasdobalcao.ui.features.venda.VendaScreen
import com.example.portrasdobalcao.ui.features.venda.VendaViewModel
import com.example.portrasdobalcao.ui.features.compras.RecebimentoScreen
import com.example.portrasdobalcao.ui.features.compras.RecebimentoViewModel
import com.example.portrasdobalcao.ui.features.compras.PedidoViewModel
import com.example.portrasdobalcao.ui.features.compras.ReposicaoScreen
import com.example.portrasdobalcao.ui.features.compras.ReposicaoViewModel
import com.example.portrasdobalcao.ui.features.compras.ComprasScreen
import com.example.portrasdobalcao.ui.features.compras.ComprasViewModel
import com.example.portrasdobalcao.ui.features.compras.PedidoScreen
import com.example.portrasdobalcao.ui.features.custo.HistoricoCustoScreen
import com.example.portrasdobalcao.ui.features.custo.HistoricoCustoViewModel
import com.example.portrasdobalcao.ui.features.fornecedor.ProdutosDoFornecedor
import com.example.portrasdobalcao.ui.features.fornecedor.FornecedorScreen
import com.example.portrasdobalcao.ui.features.fornecedor.FornecedorViewModel
import com.example.portrasdobalcao.ui.features.fornecedor.FolhaFornecedor
import com.example.portrasdobalcao.ui.features.inventario.ContagemScreen
import com.example.portrasdobalcao.ui.features.inventario.ContagemViewModel
import com.example.portrasdobalcao.ui.features.inventario.InventariosScreen
import com.example.portrasdobalcao.ui.features.inventario.InventariosViewModel
import androidx.compose.runtime.DisposableEffect
import com.example.portrasdobalcao.ui.features.movimentacoes.MovimentacoesScreen
import com.example.portrasdobalcao.ui.features.movimentacoes.MovimentacoesViewModel
import com.example.portrasdobalcao.ui.features.movimentar.MovimentarViewModel
import com.example.portrasdobalcao.ui.features.movimentar.FolhaMovimentar
import androidx.compose.material3.SnackbarHostState
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.LocalActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.ui.features.equipe.EquipeScreen
import com.example.portrasdobalcao.ui.features.equipe.EquipeViewModel
import com.example.portrasdobalcao.ui.features.semloja.SemLojaScreen
import com.example.portrasdobalcao.ui.features.semloja.SemLojaViewModel
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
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
import com.example.portrasdobalcao.ui.features.importacao.DialogoImportacaoLegado
import com.example.portrasdobalcao.ui.features.importacao.ImportacaoViewModel
import com.example.portrasdobalcao.ui.features.login.LoginScreen
import com.example.portrasdobalcao.ui.features.login.LoginViewModel
import com.example.portrasdobalcao.ui.features.perfil.PerfilScreen
import com.example.portrasdobalcao.ui.features.perfil.PerfilViewModel
import com.example.portrasdobalcao.ui.features.principal.PrincipalScreen
import com.example.portrasdobalcao.ui.features.principal.ProdutoViewModel
import com.example.portrasdobalcao.ui.features.produto.ConclusaoForm
import com.example.portrasdobalcao.ui.features.produto.ProdutoFormScreen
import com.example.portrasdobalcao.ui.features.produto.ProdutoFormViewModel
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
        EstadoSessao.Deslogado -> NavTarget.Login.route
        is EstadoSessao.SemLoja -> NavTarget.SemLoja.route
        is EstadoSessao.ComLoja -> if (atual in rotasDeEntrada) NavTarget.Principal.route else return
    }
    if (atual != destino) irLimpandoPilha(destino)
}

// Desenha a navegação do app e reage a entrar, sair e perder o acesso à loja.
@Composable
fun NavGraph(container: AppContainer, destino: String?, onDestinoUsado: () -> Unit) {
    val sessao by container.sessaoRepository.estado.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    // Barra inferior oculta antes de entrar na loja.
    val mostrarBarra = rotaAtual != null && rotaAtual !in rotasDeEntrada

    // A splash navega sozinha (respeita a animação); depois dela, qualquer mudança de sessão navega.
    LaunchedEffect(sessao, rotaAtual) {
        if (rotaAtual != NavTarget.Splash.route) navController.irParaSessao(sessao)
    }

    // Fica verdadeiro até a aba Estoque ligar o filtro.
    var filtrarEstoqueBaixo by rememberSaveable { mutableStateOf(false) }
    // Atende o pedido de fora uma única vez, quando a sessão já está na loja.
    LaunchedEffect(destino, sessao, rotaAtual) {
        val loja = sessao as? EstadoSessao.ComLoja ?: return@LaunchedEffect
        if (destino == null || rotaAtual == null || rotaAtual in rotasDeEntrada) return@LaunchedEffect
        when (destino) {
            NavTarget.EstoqueBaixo.route -> {
                filtrarEstoqueBaixo = true
                navController.irParaAba(NavTarget.Estoque.route)
            }
            NavTarget.Vender.route -> navController.irParaAba(destino)
            // Sem permissão, o atalho só abre o app.
            NavTarget.ProdutoNovo.criarRota() -> if (loja.papel.podeGerirCatalogo()) {
                navController.navigate(destino) { launchSingleTop = true }
            }
        }
        onDestinoUsado()
    }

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
                SplashScreen(
                    sessaoPronta = sessao != EstadoSessao.Carregando,
                    onPronto = { navController.irParaSessao(sessao) },
                )
            }

            // ---------- Login ----------
            composable(NavTarget.Login.route) {
                val vm: LoginViewModel = viewModel(
                    factory = fabrica { LoginViewModel(container.authRepository, container.sessaoRepository) }
                )
                val estado by vm.estado.collectAsState()
                val atividade = LocalActivity.current
                LoginScreen(estado = estado, onEntrar = { atividade?.let(vm::entrar) })
            }

            // ---------- Sem loja ----------
            composable(NavTarget.SemLoja.route) {
                val vm: SemLojaViewModel = viewModel(
                    factory = fabrica {
                        SemLojaViewModel(
                            container.authRepository,
                            container.lojaRepository,
                            container.equipeRepository,
                            container.legadoRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsState()
                SemLojaScreen(
                    estado = estado,
                    onModoChange = vm::onModoChange,
                    onNomeChange = vm::onNomeChange,
                    onCategoriaChange = vm::onCategoriaChange,
                    onCodigoChange = vm::onCodigoChange,
                    onCriar = vm::criar,
                    onEntrarPorConvite = vm::entrarPorConvite,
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

                // Oferece trazer os produtos da v1.0 quando a loja está vazia.
                val importacao = rememberImportacao(container)
                LaunchedEffect(Unit) { importacao.oferecerSeLojaVazia() }
                Importacao(importacao)

                PrincipalScreen(
                    estado = estado,
                    onBuscaChange = vm::onBuscaChange,
                    onNovoProduto = { navController.navigate(NavTarget.ProdutoNovo.route) },
                    onEditarProduto = { id -> navController.navigate(NavTarget.ProdutoEditar.criarRota(id)) },
                    onFiltrosChange = vm::onFiltrosChange,
                    onArquivar = vm::arquivar,
                    onRestaurar = vm::restaurar,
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
                        R.string.exportar_titulo to { navController.navigate(NavTarget.Exportar.route) },
                    ),
                    onTentarDeNovo = vm::tentarDeNovo,
                    onVoltouParaATela = vm::voltouParaATela,
                )
            }

            // ---------- Estoque ----------
            composable(NavTarget.Estoque.route) {
                val vm: EstoqueViewModel = viewModel(
                    factory = fabrica {
                        EstoqueViewModel(
                            container.sessaoRepository,
                            container.authRepository,
                            container.catalogoRepository,
                            container.localRepository,
                            container.aplicarMovimento,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                LaunchedEffect(filtrarEstoqueBaixo) {
                    if (filtrarEstoqueBaixo) {
                        vm.onFiltrosChange(FiltrosEstoque(soEstoqueBaixo = true))
                        filtrarEstoqueBaixo = false
                    }
                }
                val avisos = remember { SnackbarHostState() }
                val movimentar = rememberMovimentar(container)
                Movimentar(movimentar, avisos)
                EstoqueScreen(
                    estado = estado,
                    avisos = avisos,
                    onFiltrosChange = vm::onFiltrosChange,
                    onItemClick = { movimentar.abrir(it.produto.id) },
                    onUmaUnidade = { item, entrada -> vm.ajustarUmaUnidade(item.produto, entrada) },
                    onDesfazer = vm::desfazer,
                    onAvisoConsumido = vm::avisoConsumido,
                    onHistorico = { navController.navigate(NavTarget.Movimentacoes.criarRota()) },
                    onInventario = { navController.navigate(NavTarget.Inventarios.route) },
                    onCompras = { navController.navigate(NavTarget.Compras.route) },
                    onTentarDeNovo = vm::tentarDeNovo,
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
                            container.produtoRepository,
                            container.preferenciasRepository,
                            container.equipeRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsState()
                val atividade = LocalActivity.current
                val importacao = rememberImportacao(container)
                val estadoImportacao by importacao.estado.collectAsState()
                LaunchedEffect(Unit) { importacao.verificarDisponivel() }
                Importacao(importacao)
                // Cada cadastro só aparece para quem pode abrir a tela.
                val cadastros = buildList<Pair<Int, () -> Unit>> {
                    if (estado.papel.podeGerirCatalogo()) {
                        add(R.string.categorias_titulo to { navController.navigate(NavTarget.Categorias.route) })
                        add(R.string.locais_titulo to { navController.navigate(NavTarget.Locais.route) })
                        add(
                            R.string.fornecedores_titulo to { navController.navigate(NavTarget.Fornecedores.route) }
                        )
                    }
                }
                PerfilScreen(
                    cadastros = cadastros,
                    secoesDoAparelho = { SecoesDoAparelho(container) },
                    mostrarImportacao = estadoImportacao.disponivel,
                    onImportar = importacao::abrir,
                    estado = estado,
                    onTemaChange = vm::onTemaChange,
                    onAbrirEditarDados = vm::abrirEditarDados,
                    onAbrirEquipe = { navController.navigate(NavTarget.Equipe.route) },
                    onAbrirSobre = { navController.navigate(NavTarget.About.route) },
                    onPedirSair = vm::pedirSair,
                    onConfirmarSair = vm::confirmarSair,
                    onPedirSairDaLoja = vm::pedirSairDaLoja,
                    onConfirmarSairDaLoja = vm::confirmarSairDaLoja,
                    onPedirExcluirConta = vm::pedirExcluirConta,
                    onConfirmarExcluirConta = { atividade?.let(vm::confirmarExcluirConta) },
                    onFecharDialogo = vm::fecharDialogo,
                    onEditNomeLojaChange = vm::onEditNomeLojaChange,
                    onEditCategoriaChange = vm::onEditCategoriaChange,
                    onSalvarDados = vm::salvarDados,
                    onMensagemConsumida = vm::mensagemConsumida,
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

// Cria o ViewModel da importação para a tela atual.
@Composable
private fun rememberImportacao(container: AppContainer): ImportacaoViewModel = viewModel(
    factory = fabrica {
        ImportacaoViewModel(container.sessaoRepository, container.authRepository, container.importarLegado)
    }
)

// Desenha o diálogo da importação, quando houver um.
@Composable
private fun Importacao(vm: ImportacaoViewModel) {
    val estado by vm.estado.collectAsState()
    DialogoImportacaoLegado(estado.dialogo, onImportar = vm::importar, onFechar = vm::fechar)
}

@Composable
private fun rememberMovimentar(container: AppContainer): MovimentarViewModel = viewModel(
    factory = fabrica {
        MovimentarViewModel(
            container.sessaoRepository,
            container.authRepository,
            container.catalogoRepository,
            container.localRepository,
            container.aplicarMovimento,
        )
    }
)

// Desenha a folha "Movimentar" e avisa quando der certo.
@Composable
private fun Movimentar(vm: MovimentarViewModel, avisos: SnackbarHostState) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    LaunchedEffect(estado.mensagem) {
        val mensagem = estado.mensagem ?: return@LaunchedEffect
        vm.mensagemConsumida()
        avisos.showSnackbar(contexto.getString(mensagem))
    }
    FolhaMovimentar(estado, vm::onCamposChange, vm::confirmar, vm::fechar)
}

@Composable
private fun RotaFornecedores(container: AppContainer, navController: NavController) {
    val vm: FornecedorViewModel = viewModel(
        factory = fabrica {
            FornecedorViewModel(
                container.sessaoRepository,
                container.fornecedorRepository,
                container.catalogoRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    FornecedorScreen(
        estado = estado,
        onVoltar = { navController.popBackStack() },
        onAbrir = vm::abrir,
        onTentarDeNovo = vm::tentarDeNovo,
    )
    estado.edicao?.let { edicao ->
        FolhaFornecedor(edicao, vm::onChange, vm::salvar, vm::arquivar, vm::fechar) {
            ProdutosDoFornecedor(edicao.produtos) { id ->
                vm.fechar()
                navController.navigate(NavTarget.ProdutoEditar.criarRota(id))
            }
        }
    }
}

@Composable
private fun RotaCompras(container: AppContainer, navController: NavController) {
    val vm: ComprasViewModel = viewModel(
        factory = fabrica {
            ComprasViewModel(
                container.sessaoRepository,
                container.pedidoCompraRepository,
                container.fornecedorRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    ComprasScreen(
        estado = estado,
        onVoltar = { navController.popBackStack() },
        onReposicao = { navController.navigate(NavTarget.Reposicao.route) },
        onNovo = { navController.navigate(NavTarget.Pedido.novo(it)) },
        onAbrir = { navController.navigate(NavTarget.Pedido.abrir(it)) },
        onTentarDeNovo = vm::tentarDeNovo,
    )
}

@Composable
private fun RotaReposicao(container: AppContainer, navController: NavController) {
    val vm: ReposicaoViewModel = viewModel(
        factory = fabrica {
            ReposicaoViewModel(
                container.sessaoRepository,
                container.catalogoRepository,
                container.fornecedorRepository,
                container.pedidoCompraRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    ReposicaoScreen(
        estado = estado,
        onVoltar = { navController.popBackStack() },
        onQuantidadeChange = vm::onQuantidadeChange,
        onGerar = { grupo ->
            vm.gerarPedido(grupo)?.let { navController.navigate(NavTarget.Pedido.abrir(it)) }
        },
        onTentarDeNovo = vm::tentarDeNovo,
    )
}

@Composable
private fun RotaRecebimento(container: AppContainer, navController: NavController, pedidoId: String) {
    val vm: RecebimentoViewModel = viewModel(
        factory = fabrica {
            RecebimentoViewModel(
                container.sessaoRepository,
                container.authRepository,
                container.pedidoCompraRepository,
                container.catalogoRepository,
                container.localRepository,
                container.receberPedido,
                pedidoId,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    RecebimentoScreen(
        estado = estado,
        onVoltar = { navController.popBackStack() },
        onNotaChange = vm::onNotaChange,
        onLocalChange = vm::onLocalChange,
        onLinhaChange = vm::onLinhaChange,
        onConfirmar = vm::confirmar,
    )
}

@Composable
private fun RotaPedido(
    container: AppContainer,
    navController: NavController,
    pedidoId: String?,
    fornecedorId: String?,
) {
    val vm: PedidoViewModel = viewModel(
        factory = fabrica {
            PedidoViewModel(
                container.sessaoRepository,
                container.pedidoCompraRepository,
                container.fornecedorRepository,
                container.catalogoRepository,
                pedidoId,
                fornecedorId,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    PedidoScreen(
        estado = estado,
        onVoltar = { navController.popBackStack() },
        onAdicionar = vm::adicionar,
        onAlterar = vm::alterar,
        onRemover = vm::remover,
        onSalvar = { vm.salvar() },
        onMarcarEnviado = vm::marcarEnviado,
        onCancelar = vm::cancelar,
        onReceber = { navController.navigate(NavTarget.Recebimento.criarRota(it)) },
    )
}

@Composable
private fun RotaProdutoForm(
    container: AppContainer,
    navController: NavController,
    produtoId: Long?,
) {
    val vm: ProdutoFormViewModel = viewModel(
        key = "produto_form_$produtoId",
        factory = fabrica {
            ProdutoFormViewModel(
                container.sessaoRepository,
                container.authRepository,
                container.catalogoRepository,
                container.categoriaRepository,
                container.aplicarMovimento,
                container.fotoRepository,
                container.fornecedorRepository,
                produtoId,
                paiId,
            )
        },
    )
    val estado by vm.estado.collectAsState()

    val avisos = remember { SnackbarHostState() }
    val movimentar = rememberMovimentar(container)
    Movimentar(movimentar, avisos)

    ProdutoFormScreen(
        estado = estado,
        avisos = avisos,
        onCamposChange = vm::onCamposChange,
        onNovaCategoriaChange = vm::onNovaCategoriaChange,
        onConfirmarNovaCategoria = vm::confirmarNovaCategoria,
        onFotoEscolhida = vm::onFotoEscolhida,
        onSalvar = vm::salvar,
        onVoltar = { navController.popBackStack() },
        onMovimentar = { produtoId?.let(movimentar::abrir) },
        onHistorico = { navController.navigate(NavTarget.Movimentacoes.criarRota(produtoId)) },
        onHistoricoCusto = {
            produtoId?.let { navController.navigate(NavTarget.HistoricoCusto.criarRota(it)) }
        },
        onAbrirVariacao = { id -> navController.navigate(NavTarget.ProdutoEditar.criarRota(id)) },
        onAdicionarVariacao = { navController.navigate(NavTarget.ProdutoNovo.criarRota(produtoId)) },
        onConfirmarArquivarChange = vm::onConfirmarArquivarChange,
        onArquivar = vm::arquivar,
        onConcluido = {
            navController.previousBackStackEntry?.savedStateHandle
                ?.set(NavTarget.CHAVE_MENSAGEM, ProdutoViewModel.MSG_SALVO)
            navController.popBackStack()
        },
        onTentarCarregarDeNovo = vm::tentarCarregarDeNovo,
    )
}
