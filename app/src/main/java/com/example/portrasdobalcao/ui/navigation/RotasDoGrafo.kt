// O que faz: guarda as rotas auxiliares do grafo (importação, movimentar, contagem, fornecedores, exportar,
// importar CSV, vender, compras, reposição, recebimento, pedido e produto), cada uma montando o seu ViewModel.
// Por que existe: o NavGraph.kt passava de mil linhas; aqui ficam as rotas, e lá só o desenho do grafo.
// O que quebra se sumir: o NavGraph deixa de compilar, pois chama estas funções.

package com.example.portrasdobalcao.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import com.example.portrasdobalcao.AppContainer
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.usecase.Recebimento
import com.example.portrasdobalcao.ui.features.compras.ComprasScreen
import com.example.portrasdobalcao.ui.features.compras.ComprasViewModel
import com.example.portrasdobalcao.ui.features.compras.PedidoScreen
import com.example.portrasdobalcao.ui.features.compras.PedidoViewModel
import com.example.portrasdobalcao.ui.features.compras.RecebimentoScreen
import com.example.portrasdobalcao.ui.features.compras.RecebimentoViewModel
import com.example.portrasdobalcao.ui.features.compras.ReposicaoScreen
import com.example.portrasdobalcao.ui.features.compras.ReposicaoViewModel
import com.example.portrasdobalcao.ui.features.exportar.ExportarScreen
import com.example.portrasdobalcao.ui.features.exportar.ExportarViewModel
import com.example.portrasdobalcao.ui.features.fornecedor.FolhaFornecedor
import com.example.portrasdobalcao.ui.features.fornecedor.FornecedorScreen
import com.example.portrasdobalcao.ui.features.fornecedor.FornecedorViewModel
import com.example.portrasdobalcao.ui.features.fornecedor.ProdutosDoFornecedor
import com.example.portrasdobalcao.ui.features.importacao.DialogoImportacaoLegado
import com.example.portrasdobalcao.ui.features.importacao.ImportacaoViewModel
import com.example.portrasdobalcao.ui.features.importarcsv.ImportarCsvScreen
import com.example.portrasdobalcao.ui.features.importarcsv.ImportarCsvViewModel
import com.example.portrasdobalcao.ui.features.inventario.ContagemScreen
import com.example.portrasdobalcao.ui.features.inventario.ContagemViewModel
import com.example.portrasdobalcao.ui.features.movimentar.FolhaMovimentar
import com.example.portrasdobalcao.ui.features.movimentar.MovimentarViewModel
import com.example.portrasdobalcao.ui.features.principal.ProdutoViewModel
import com.example.portrasdobalcao.ui.features.produto.ProdutoDetalheScreen
import com.example.portrasdobalcao.ui.features.produto.ProdutoFormScreen
import com.example.portrasdobalcao.ui.features.produto.ProdutoFormViewModel
import com.example.portrasdobalcao.ui.features.venda.VendaScreen
import com.example.portrasdobalcao.ui.features.venda.VendaViewModel
import com.example.portrasdobalcao.util.fabrica

// Cria o ViewModel da importação para a tela atual.
@Composable
internal fun rememberImportacao(container: AppContainer): ImportacaoViewModel = viewModel(
    factory = fabrica {
        ImportacaoViewModel(container.sessaoRepository, container.authRepository, container.importarLegado)
    }
)

// Desenha o diálogo da importação, quando houver um.
@Composable
internal fun Importacao(vm: ImportacaoViewModel) {
    val estado by vm.estado.collectAsState()
    DialogoImportacaoLegado(estado.dialogo, onImportar = vm::importar, onFechar = vm::fechar)
}

@Composable
internal fun rememberMovimentar(container: AppContainer): MovimentarViewModel = viewModel(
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
internal fun Movimentar(vm: MovimentarViewModel, avisos: SnackbarHostState) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    LaunchedEffect(estado.mensagem) {
        val mensagem = estado.mensagem ?: return@LaunchedEffect
        // Mostra primeiro e só depois consome: consumir antes troca a chave do efeito e cancela o aviso.
        try {
            avisos.showSnackbar(contexto.getString(mensagem))
        } finally {
            vm.mensagemConsumida()
        }
    }
    FolhaMovimentar(estado, vm::onCamposChange, vm::confirmar, vm::salvarMinima, vm::fechar)
}

@Composable
internal fun RotaContagem(container: AppContainer, navController: NavController, inventarioId: String) {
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
internal fun RotaFornecedores(container: AppContainer, navController: NavController) {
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
                navController.navigate(NavTarget.ProdutoDetalhe.criarRota(id))
            }
        }
    }
}

@Composable
internal fun RotaExportar(container: AppContainer, onVoltar: () -> Unit) {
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
                container.lojaRepository,
                container.pdfRelatorio,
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
internal fun RotaImportarCsv(container: AppContainer, onVoltar: () -> Unit) {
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
internal fun RotaVenda(container: AppContainer, navController: NavController) {
    val vm: VendaViewModel = viewModel(
        factory = fabrica {
            VendaViewModel(
                container.sessaoRepository,
                container.catalogoRepository,
                container.localRepository,
                container.vendaRepository,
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
        onTentarDeNovo = vm::tentarDeNovo,
    )
}

@Composable
internal fun RotaCompras(container: AppContainer, navController: NavController) {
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
internal fun RotaReposicao(container: AppContainer, navController: NavController) {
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
internal fun RotaRecebimento(container: AppContainer, navController: NavController, pedidoId: String) {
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
        onTentarDeNovo = vm::tentarDeNovo,
    )
}

@Composable
internal fun RotaPedido(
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
                container.lojaRepository,
                container.pdfRelatorio,
                container.arquivoRepository,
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
        onGerarPdf = vm::gerarPdf,
        onFecharArquivo = vm::fecharArquivo,
        onTentarDeNovo = vm::tentarDeNovo,
    )
}

// Detalhe só de leitura. Reaproveita o ViewModel do formulário: ele já traz produto, variações e papel.
@Composable
internal fun RotaProdutoDetalhe(
    container: AppContainer,
    navController: NavController,
    produtoId: String?,
    entrada: NavBackStackEntry,
) {
    val vm: ProdutoFormViewModel = viewModel(
        key = "produto_detalhe_$produtoId",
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
                null,
            )
        },
    )
    val estado by vm.estado.collectAsState()
    val avisos = remember { SnackbarHostState() }
    val movimentar = rememberMovimentar(container)
    Movimentar(movimentar, avisos)

    // O formulário avisa "salvo" ao voltar para cá; o aviso aparece nesta tela.
    val mensagem by entrada.savedStateHandle
        .getStateFlow<String?>(NavTarget.CHAVE_MENSAGEM, null)
        .collectAsState()
    val textoSalvo = stringResource(R.string.principal_salvo)
    LaunchedEffect(mensagem) {
        if (mensagem != ProdutoViewModel.MSG_SALVO) return@LaunchedEffect
        entrada.savedStateHandle[NavTarget.CHAVE_MENSAGEM] = null
        avisos.showSnackbar(textoSalvo)
    }

    ProdutoDetalheScreen(
        estado = estado,
        avisos = avisos,
        onVoltar = { navController.popBackStack() },
        onEditar = { produtoId?.let { navController.navigate(NavTarget.ProdutoEditar.criarRota(it)) } },
        onMovimentar = { produtoId?.let(movimentar::abrir) },
        onHistorico = { navController.navigate(NavTarget.Movimentacoes.criarRota(produtoId)) },
        onHistoricoCusto = {
            produtoId?.let { navController.navigate(NavTarget.HistoricoCusto.criarRota(it)) }
        },
        onAbrirVariacao = { id -> navController.navigate(NavTarget.ProdutoDetalhe.criarRota(id)) },
        onConfirmarArquivarChange = vm::onConfirmarArquivarChange,
        onArquivar = vm::arquivar,
        onConcluido = { arquivado ->
            val aviso = navController.previousBackStackEntry?.savedStateHandle
            if (arquivado != null) {
                aviso?.set(NavTarget.CHAVE_ARQUIVADO_ID, arquivado.id)
                aviso?.set(NavTarget.CHAVE_ARQUIVADO_NOME, arquivado.nome)
                aviso?.set(NavTarget.CHAVE_MENSAGEM, ProdutoViewModel.MSG_ARQUIVADO)
            }
            navController.popBackStack()
        },
        onTentarDeNovo = vm::carregar,
    )
}

@Composable
internal fun RotaProdutoForm(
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
        onConcluido = { arquivado ->
            val aviso = navController.previousBackStackEntry?.savedStateHandle
            if (arquivado == null) {
                aviso?.set(NavTarget.CHAVE_MENSAGEM, ProdutoViewModel.MSG_SALVO)
            } else {
                aviso?.set(NavTarget.CHAVE_ARQUIVADO_ID, arquivado.id)
                aviso?.set(NavTarget.CHAVE_ARQUIVADO_NOME, arquivado.nome)
                aviso?.set(NavTarget.CHAVE_MENSAGEM, ProdutoViewModel.MSG_ARQUIVADO)
            }
            navController.popBackStack()
        },
        onTentarDeNovo = vm::carregar,
    )
}
