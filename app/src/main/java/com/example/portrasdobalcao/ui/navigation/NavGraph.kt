package com.example.portrasdobalcao.ui.navigation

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
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.ui.features.categorias.CategoriasScreen
import com.example.portrasdobalcao.ui.features.categorias.CategoriasViewModel
import com.example.portrasdobalcao.ui.features.locais.LocaisScreen
import com.example.portrasdobalcao.ui.features.locais.LocaisViewModel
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
import com.example.portrasdobalcao.ui.features.login.LoginScreen
import com.example.portrasdobalcao.ui.features.login.LoginViewModel
import com.example.portrasdobalcao.ui.features.perfil.PerfilScreen
import com.example.portrasdobalcao.ui.features.perfil.PerfilViewModel
import com.example.portrasdobalcao.ui.features.principal.PrincipalScreen
import com.example.portrasdobalcao.ui.features.principal.ProdutoViewModel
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
                    onSenhaChange = vm::onSenhaChange,
                    onAlternarSenhaVisivel = vm::onAlternarSenhaVisivel,
                    onEnviar = vm::onEnviar,
                    onTentarDeNovo = vm::verificarUsuario,
                    onLoginConcluido = { navController.irLimpandoPilha(NavTarget.Principal.route) },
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
                    onNovoProduto = { navController.navigate(NavTarget.ProdutoNovo.criarRota()) },
                    onEditarProduto = { id -> navController.navigate(NavTarget.ProdutoEditar.criarRota(id)) },
                    onAbrirRelatorio = { navController.irParaAba(NavTarget.Relatorio.route) },
                    onFiltrosChange = vm::onFiltrosChange,
                    onArquivar = vm::arquivar,
                    onRestaurar = vm::restaurar,
                    onSnackbarConsumida = vm::snackbarConsumida,
                    onAlternarGrupo = vm::alternarGrupo,
                    onTentarDeNovo = vm::tentarDeNovo,
                )
            }

            // ---------- Cadastro / edição de produto ----------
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
            composable(
                route = NavTarget.ProdutoEditar.route,
                arguments = listOf(navArgument(NavTarget.ProdutoEditar.ARG_ID) { type = NavType.StringType }),
            ) { entrada ->
                val id = entrada.arguments?.getString(NavTarget.ProdutoEditar.ARG_ID)
                RotaProdutoForm(container, navController, produtoId = id)
            }

            // ---------- Relatório ----------
            composable(NavTarget.Relatorio.route) {
                val vm: RelatorioViewModel = viewModel(factory = fabrica { RelatorioViewModel(container.produtoRepository) })
                val estado by vm.estado.collectAsState()
                RelatorioScreen(
                    estado = estado,
                    onVoltar = { navController.popBackStack() },
                    onTentarDeNovo = vm::carregar,
                )
            }

            // ---------- Estoque ----------
            composable(NavTarget.Estoque.route) {
                val vm: EstoqueViewModel = viewModel(
                    factory = fabrica {
                        EstoqueViewModel(
                            container.sessaoRepository,
                            container.catalogoRepository,
                            container.localRepository,
                        )
                    }
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                EstoqueScreen(
                    estado = estado,
                    onFiltrosChange = vm::onFiltrosChange,
                    onItemClick = { movimentar.abrir(it.produto.id) },
                    onHistorico = { navController.navigate(NavTarget.Movimentacoes.criarRota()) },
                    onInventario = { navController.navigate(NavTarget.Inventarios.route) },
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
                    }
                }
                PerfilScreen(
                    cadastros = cadastros,
                    mostrarImportacao = estadoImportacao.disponivel,
                    onImportar = importacao::abrir,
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
private fun RotaProdutoForm(
    container: AppContainer,
    navController: NavController,
    produtoId: String?,
    paiId: String? = null,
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
                produtoId,
                paiId,
            )
        },
    )
    val estado by vm.estado.collectAsState()

    ProdutoFormScreen(
        estado = estado,
        onCamposChange = vm::onCamposChange,
        onNovaCategoriaChange = vm::onNovaCategoriaChange,
        onConfirmarNovaCategoria = vm::confirmarNovaCategoria,
        onSalvar = vm::salvar,
        onVoltar = { navController.popBackStack() },
        onMovimentar = { navController.irParaAba(NavTarget.Estoque.route) },
        onAbrirVariacao = { id -> navController.navigate(NavTarget.ProdutoEditar.criarRota(id)) },
        onAdicionarVariacao = { navController.navigate(NavTarget.ProdutoNovo.criarRota(produtoId)) },
        onConfirmarArquivarChange = vm::onConfirmarArquivarChange,
        onArquivar = vm::arquivar,
        onConcluido = {
            navController.previousBackStackEntry?.savedStateHandle
                ?.set(NavTarget.CHAVE_MENSAGEM, ProdutoViewModel.MSG_SALVO)
            navController.popBackStack()
        },
        onTentarDeNovo = vm::carregar,
    )
}
