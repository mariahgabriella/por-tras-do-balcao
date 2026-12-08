package com.example.portrasdobalcao.ui.navigation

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
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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

@Composable
fun NavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    // Barra inferior oculta em splash e login.
    val mostrarBarra = rotaAtual != null && rotaAtual != NavTarget.Splash.route && rotaAtual != NavTarget.Login.route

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
                val logado = remember { container.sessaoManager.estaLogado() }
                SplashScreen(
                    logado = logado,
                    onIrParaPrincipal = { navController.irLimpandoPilha(NavTarget.Principal.route) },
                    onIrParaLogin = { navController.irLimpandoPilha(NavTarget.Login.route) },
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
                    onAvisoConsumido = vm::avisoConsumido,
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
                    analises = listOf(
                        R.string.abc_titulo to { navController.navigate(NavTarget.CurvaAbc.route) },
                        R.string.giro_titulo to { navController.navigate(NavTarget.Giro.route) },
                        R.string.parados_titulo to { navController.navigate(NavTarget.Parados.route) },
                        R.string.exportar_titulo to { navController.navigate(NavTarget.Exportar.route) },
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

            composable(NavTarget.Exportar.route) {
                RotaExportar(container) { navController.popBackStack() }
            }

            composable(NavTarget.ImportarCsv.route) {
                RotaImportarCsv(container) { navController.popBackStack() }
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

            // ---------- Vender ----------
            composable(NavTarget.Vender.route) {
                RotaVenda(container, navController)
            }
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
                            container.usuarioRepository,
                            container.produtoRepository,
                            container.temaPreferences,
                            container.sessaoManager,
                        )
                    }
                )
                val estado by vm.estado.collectAsState()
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
                        add(R.string.csv_titulo to { navController.navigate(NavTarget.ImportarCsv.route) })
                    }
                }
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
                    onEditDiasParadoChange = vm::onEditDiasParadoChange,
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
    FolhaMovimentar(estado, vm::onCamposChange, vm::confirmar, vm::salvarMinima, vm::fechar)
}

@Composable
private fun RotaContagem(container: AppContainer, navController: NavController, inventarioId: String) {
    val vm: ContagemViewModel = viewModel(
        factory = fabrica {
            ContagemViewModel(
                container.sessaoRepository,
                container.authRepository,
                container.concluirInventario,
                container.inventarioRepository,
                container.catalogoRepository,
                inventarioId,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    // Ao sair da tela, grava o que ainda estava esperando.
    DisposableEffect(vm) { onDispose { vm.gravarAgora() } }
    ContagemScreen(
        estado = estado,
        onVoltar = { navController.popBackStack() },
        onBuscaChange = vm::onBuscaChange,
        onContadoChange = vm::onContadoChange,
        onCodigoLido = vm::onCodigoLido,
        onMensagemConsumida = vm::mensagemConsumida,
        onRevisar = vm::abrirRevisao,
        onFecharRevisao = vm::fecharRevisao,
        onConcluir = vm::concluir,
        onTentarDeNovo = vm::tentarDeNovo,
    )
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
private fun RotaExportar(container: AppContainer, onVoltar: () -> Unit) {
    val vm: ExportarViewModel = viewModel(
        factory = fabrica {
            ExportarViewModel(
                container.sessaoRepository,
                container.catalogoRepository,
                container.categoriaRepository,
                container.localRepository,
                container.movimentoRepository,
                container.vendaRepository,
                container.equipeRepository,
                container.arquivoRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    ExportarScreen(
        estado = estado,
        onVoltar = onVoltar,
        onPeriodoChange = vm::onPeriodoChange,
        onGerar = vm::gerar,
        onFecharArquivo = vm::fecharArquivo,
    )
}

@Composable
private fun RotaImportarCsv(container: AppContainer, onVoltar: () -> Unit) {
    val vm: ImportarCsvViewModel = viewModel(
        factory = fabrica {
            ImportarCsvViewModel(
                container.sessaoRepository,
                container.arquivoRepository,
                container.importarCsv,
                container.authRepository,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    ImportarCsvScreen(
        estado = estado,
        onVoltar = onVoltar,
        onEscolher = vm::escolher,
        onBaixarModelo = vm::baixarModelo,
        onFecharModelo = vm::fecharModelo,
        onModoChange = vm::onModoChange,
        onImportar = vm::importar,
    )
}

@Composable
private fun RotaVenda(container: AppContainer, navController: NavController) {
    val vm: VendaViewModel = viewModel(
        factory = fabrica {
            VendaViewModel(
                container.sessaoRepository,
                container.catalogoRepository,
                container.localRepository,
                container.authRepository,
                container.finalizarVenda,
            )
        }
    )
    val estado by vm.estado.collectAsStateWithLifecycle()
    VendaScreen(
        estado = estado,
        onBuscaChange = vm::onBuscaChange,
        onCodigoLido = vm::onCodigoLido,
        onAdicionar = vm::adicionar,
        onAlterar = vm::alterar,
        onRemover = vm::remover,
        onLocalChange = vm::onLocalChange,
        onMensagemConsumida = vm::mensagemConsumida,
        onFinalizar = vm::finalizar,
        onHistorico = { navController.navigate(NavTarget.HistoricoVendas.route) },
    )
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
        factory = fabrica { ProdutoFormViewModel(container.produtoRepository, produtoId) },
    )
    val estado by vm.estado.collectAsState()

    ProdutoFormScreen(
        estado = estado,
        onCampoChange = vm::onCampoChange,
        onCampoPerdeuFoco = vm::onCampoPerdeuFoco,
        onSalvar = vm::salvar,
        onCancelar = { navController.popBackStack() },
        onPedirExclusao = vm::pedirExclusao,
        onConfirmarExclusao = vm::confirmarExclusao,
        onCancelarExclusao = vm::cancelarExclusao,
        onMensagemConsumida = vm::mensagemConsumida,
        onConcluido = { conclusao ->
            val tipo = if (conclusao == ConclusaoForm.SALVO) ProdutoViewModel.MSG_SALVO else ProdutoViewModel.MSG_EXCLUIDO
            navController.previousBackStackEntry?.savedStateHandle?.set(NavTarget.CHAVE_MENSAGEM, tipo)
            navController.popBackStack()
        },
        onTentarCarregarDeNovo = vm::tentarCarregarDeNovo,
    )
}
