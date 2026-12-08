package com.example.portrasdobalcao.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.portrasdobalcao.data.legado.Estoque
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.usecase.ImportarCsv
import com.example.portrasdobalcao.domain.usecase.Recebimento
import com.example.portrasdobalcao.ui.features.about.AboutScreen
import com.example.portrasdobalcao.ui.features.analise.RotaCurvaAbc
import com.example.portrasdobalcao.ui.features.analise.RotaGiro
import com.example.portrasdobalcao.ui.features.analise.RotaParados
import com.example.portrasdobalcao.ui.features.categorias.CategoriasScreen
import com.example.portrasdobalcao.ui.features.categorias.CategoriasViewModel
import com.example.portrasdobalcao.ui.features.custo.HistoricoCustoScreen
import com.example.portrasdobalcao.ui.features.custo.HistoricoCustoViewModel
import com.example.portrasdobalcao.ui.features.equipe.EquipeScreen
import com.example.portrasdobalcao.ui.features.equipe.EquipeViewModel
import com.example.portrasdobalcao.ui.features.estoque.EstoqueScreen
import com.example.portrasdobalcao.ui.features.estoque.EstoqueViewModel
import com.example.portrasdobalcao.ui.features.estoque.FiltrosEstoque
import com.example.portrasdobalcao.ui.features.inventario.Contagem
import com.example.portrasdobalcao.ui.features.inventario.InventariosScreen
import com.example.portrasdobalcao.ui.features.inventario.InventariosViewModel
import com.example.portrasdobalcao.ui.features.locais.LocaisScreen
import com.example.portrasdobalcao.ui.features.locais.LocaisViewModel
import com.example.portrasdobalcao.ui.features.login.LoginScreen
import com.example.portrasdobalcao.ui.features.login.LoginViewModel
import com.example.portrasdobalcao.ui.features.movimentacoes.MovimentacoesScreen
import com.example.portrasdobalcao.ui.features.movimentacoes.MovimentacoesViewModel
import com.example.portrasdobalcao.ui.features.perfil.PerfilScreen
import com.example.portrasdobalcao.ui.features.perfil.PerfilViewModel
import com.example.portrasdobalcao.ui.features.perfil.SecoesDoAparelho
import com.example.portrasdobalcao.ui.features.principal.PrincipalScreen
import com.example.portrasdobalcao.ui.features.principal.ProdutoViewModel
import com.example.portrasdobalcao.ui.features.relatorio.Relatorio
import com.example.portrasdobalcao.ui.features.relatorio.RelatorioScreen
import com.example.portrasdobalcao.ui.features.relatorio.RelatorioViewModel
import com.example.portrasdobalcao.ui.features.semloja.SemLojaScreen
import com.example.portrasdobalcao.ui.features.semloja.SemLojaViewModel
import com.example.portrasdobalcao.ui.features.splash.SplashScreen
import com.example.portrasdobalcao.ui.features.venda.HistoricoVendasScreen
import com.example.portrasdobalcao.ui.features.venda.HistoricoVendasViewModel
import com.example.portrasdobalcao.util.fabrica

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
fun NavGraph(container: AppContainer, destino: String?, onDestinoUsado: () -> Unit) {
    val sessao by container.sessaoRepository.estado.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    // Barra de abas oculta antes de entrar na loja.
    val mostrarBarra = rotaAtual != null && rotaAtual !in rotasDeEntrada

    // A splash navega sozinha (respeita a animação); depois dela, qualquer mudança de sessão navega.
    LaunchedEffect(sessao, rotaAtual) {
        if (rotaAtual != NavTarget.Splash.route) navController.irParaSessao(sessao)
    }

    // Fica verdadeiro até a aba Estoque ligar o filtro.
    var filtrarEstoqueBaixo by rememberSaveable { mutableStateOf(false) }
    // Atende o pedido de fora (aviso, widget, atalho) uma única vez, já dentro da loja.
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

    BarraDeNavegacao(
        visivel = mostrarBarra,
        verRelatorio = (sessao as? EstadoSessao.ComLoja)?.papel?.podeVerCusto() == true,
        rotaAtual = rotaAtual,
        onAbrirAba = { navController.irParaAba(it) },
    ) {
        NavHost(
            navController = navController,
            startDestination = NavTarget.Splash.route,
        ) {
            // ---------- Splash ----------
            composable(NavTarget.Splash.route) {
                SplashScreen(
                    sessaoPronta = sessao != EstadoSessao.Carregando && sessao !is EstadoSessao.Erro,
                    sessaoComErro = sessao is EstadoSessao.Erro,
                    onTentarDeNovo = container.sessaoRepository::tentarDeNovo,
                    onPronto = { navController.irParaSessao(sessao) },
                )
            }

            // ---------- Login ----------
            composable(NavTarget.Login.route) {
                val vm: LoginViewModel = viewModel(
                    factory = fabrica { LoginViewModel(container.authRepository, container.sessaoRepository) }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                val atividade = LocalActivity.current
                LoginScreen(estado = estado, onEntrar = { atividade?.let(vm::entrar) })
            }

            // ---------- Sem loja ----------
            composable(NavTarget.SemLoja.route) {
                val vm: SemLojaViewModel = viewModel(
                    factory = fabrica {
                        SemLojaViewModel(container.authRepository, container.lojaRepository, container.equipeRepository)
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                SemLojaScreen(
                    estado = estado,
                    onModoChange = vm::onModoChange,
                    onNomeChange = vm::onNomeChange,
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
                val vm: ProdutoViewModel = viewModel(
                    factory = fabrica {
                        ProdutoViewModel(
                            container.sessaoRepository,
                            container.authRepository,
                            container.catalogoRepository,
                            container.categoriaRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()

                // Mensagem enviada pela tela de cadastro/edição ao voltar.
                val mensagem by entrada.savedStateHandle
                    .getStateFlow<String?>(NavTarget.CHAVE_MENSAGEM, null)
                    .collectAsState()
                LaunchedEffect(mensagem) {
                    mensagem?.let {
                        vm.mostrarMensagemDoFormulario(
                            it,
                            entrada.savedStateHandle[NavTarget.CHAVE_ARQUIVADO_ID],
                            entrada.savedStateHandle[NavTarget.CHAVE_ARQUIVADO_NOME],
                        )
                        entrada.savedStateHandle[NavTarget.CHAVE_MENSAGEM] = null
                        entrada.savedStateHandle[NavTarget.CHAVE_ARQUIVADO_ID] = null
                        entrada.savedStateHandle[NavTarget.CHAVE_ARQUIVADO_NOME] = null
                    }
                }

                // Oferece trazer os produtos da v1.0 quando a loja está vazia.
                val importacao = rememberImportacao(container)
                LaunchedEffect(Unit) { importacao.oferecerSeLojaVazia() }
                Importacao(importacao)

                PrincipalScreen(
                    estado = estado,
                    onBuscaChange = vm::onBuscaChange,
                    onNovoProduto = { navController.navigate(NavTarget.ProdutoNovo.criarRota()) },
                    onEditarProduto = { id -> navController.navigate(NavTarget.ProdutoDetalhe.criarRota(id)) },
                    onAbrirRelatorio = { navController.irParaAba(NavTarget.Relatorio.route) },
                    onFiltrosChange = vm::onFiltrosChange,
                    onArquivar = vm::arquivar,
                    onRestaurar = vm::restaurar,
                    onSnackbarConsumida = vm::snackbarConsumida,
                    onAlternarGrupo = vm::alternarGrupo,
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            // ---------- Cadastro, edição e detalhe de produto ----------
            composable(
                route = NavTarget.ProdutoNovo.route,
                arguments = listOf(
                    navArgument(NavTarget.ProdutoNovo.ARG_PAI) {
                        type = NavType.StringType
                        nullable = true
                    }
                ),
            ) { entrada ->
                val paiId = entrada.arguments?.getString(NavTarget.ProdutoNovo.ARG_PAI)
                RotaProdutoForm(container, navController, produtoId = null, paiId = paiId)
            }
            composable(NavTarget.ProdutoEditar.route) { entrada ->
                val id = entrada.arguments?.getString(NavTarget.ProdutoEditar.ARG_ID)
                RotaProdutoForm(container, navController, produtoId = id)
            }
            composable(NavTarget.ProdutoDetalhe.route) { entrada ->
                val id = entrada.arguments?.getString(NavTarget.ProdutoDetalhe.ARG_ID)
                RotaProdutoDetalhe(container, navController, id, entrada)
            }

            // ---------- Relatório e análises ----------
            composable(NavTarget.Relatorio.route) {
                val vm: RelatorioViewModel = viewModel(
                    factory = fabrica {
                        RelatorioViewModel(
                            container.sessaoRepository,
                            container.catalogoRepository,
                            container.vendaRepository,
                            container.categoriaRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                RelatorioScreen(
                    estado = estado,
                    onPeriodoChange = vm::onPeriodoChange,
                    onTentarDeNovo = vm::tentarDeNovo,
                    analises = listOf(
                        R.string.abc_titulo to { navController.navigate(NavTarget.CurvaAbc.route) },
                        R.string.giro_titulo to { navController.navigate(NavTarget.Giro.route) },
                        R.string.parados_titulo to { navController.navigate(NavTarget.Parados.route) },
                        R.string.exportar_titulo to { navController.navigate(NavTarget.Exportar.route) },
                    ),
                )
            }
            composable(NavTarget.CurvaAbc.route) { RotaCurvaAbc(container) { navController.popBackStack() } }
            composable(NavTarget.Giro.route) { RotaGiro(container) { navController.popBackStack() } }
            composable(NavTarget.Parados.route) { RotaParados(container) { navController.popBackStack() } }
            composable(NavTarget.Exportar.route) { RotaExportar(container) { navController.popBackStack() } }
            composable(NavTarget.ImportarCsv.route) { RotaImportarCsv(container) { navController.popBackStack() } }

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

            // ---------- Vender ----------
            composable(NavTarget.Vender.route) { RotaVenda(container, navController) }
            composable(NavTarget.HistoricoVendas.route) {
                val vm: HistoricoVendasViewModel = viewModel(
                    factory = fabrica {
                        HistoricoVendasViewModel(
                            container.sessaoRepository,
                            container.vendaRepository,
                            container.equipeRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                HistoricoVendasScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onCarregarMais = vm::carregarMais,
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
                            container.catalogoRepository,
                            container.preferenciasRepository,
                            container.equipeRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                val atividade = LocalActivity.current
                val importacao = rememberImportacao(container)
                val estadoImportacao by importacao.estado.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { importacao.verificarDisponivel() }
                Importacao(importacao)
                // Cada cadastro só aparece para quem pode abrir a tela.
                val cadastros = buildList<Pair<Int, () -> Unit>> {
                    if (estado.papel.podeGerirCatalogo()) {
                        add(R.string.categorias_titulo to { navController.navigate(NavTarget.Categorias.route) })
                        add(R.string.locais_titulo to { navController.navigate(NavTarget.Locais.route) })
                        add(R.string.fornecedores_titulo to { navController.navigate(NavTarget.Fornecedores.route) })
                        add(R.string.csv_titulo to { navController.navigate(NavTarget.ImportarCsv.route) })
                    }
                }
                PerfilScreen(
                    estado = estado,
                    onTemaChange = vm::onTemaChange,
                    onAbrirEditarDados = vm::abrirEditarDados,
                    onAbrirEquipe = { navController.navigate(NavTarget.Equipe.route) },
                    onAbrirSobre = { navController.navigate(NavTarget.About.route) },
                    mostrarImportacao = estadoImportacao.disponivel,
                    onImportar = importacao::abrir,
                    cadastros = cadastros,
                    onPedirSair = vm::pedirSair,
                    onConfirmarSair = vm::confirmarSair,
                    onPedirSairDaLoja = vm::pedirSairDaLoja,
                    onConfirmarSairDaLoja = vm::confirmarSairDaLoja,
                    onPedirExcluirConta = vm::pedirExcluirConta,
                    onConfirmarExcluirConta = { atividade?.let(vm::confirmarExcluirConta) },
                    onFecharDialogo = vm::fecharDialogo,
                    onEditNomeLojaChange = vm::onEditNomeLojaChange,
                    onEditCategoriaChange = vm::onEditCategoriaChange,
                    onEditDiasParadoChange = vm::onEditDiasParadoChange,
                    onSalvarDados = vm::salvarDados,
                    onMensagemConsumida = vm::mensagemConsumida,
                    onTentarDeNovo = vm::tentarDeNovo,
                    secoesDoAparelho = { SecoesDoAparelho(container) },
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
