package com.example.portrasdobalcao.ui.features.produto

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.usecase.CampoProduto
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.BotaoTexto
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.DialogoConfirmacao
import com.example.portrasdobalcao.ui.components.EstadoErro
import com.example.portrasdobalcao.ui.components.FotoProduto
import com.example.portrasdobalcao.ui.components.larguraDeFormulario

/*
 * O que faz: formulário de produto em seções (Básico, Preços, Estoque, Mais opções) com Salvar fixo;
 * para funcionário, é o detalhe só de leitura.
 * Por que existe: é onde o catálogo é cadastrado e consultado.
 * O que quebra se sumir: as rotas de produto ficam sem tela.
 */
@Composable
fun ProdutoFormScreen(
    estado: ProdutoFormUiState,
    avisos: SnackbarHostState,
    onCamposChange: (CamposProduto) -> Unit,
    onNovaCategoriaChange: (String?) -> Unit,
    onConfirmarNovaCategoria: () -> Unit,
    onFotoEscolhida: (String) -> Unit,
    onSalvar: () -> Unit,
    onVoltar: () -> Unit,
    onMovimentar: () -> Unit,
    onHistorico: () -> Unit,
    onHistoricoCusto: () -> Unit,
    onAbrirVariacao: (String) -> Unit,
    onAdicionarVariacao: () -> Unit,
    onConfirmarArquivarChange: (Boolean) -> Unit,
    onArquivar: () -> Unit,
    onConcluido: (Produto?) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    val concluir by rememberUpdatedState(onConcluido)
    LaunchedEffect(estado.concluido) {
        if (estado.concluido) concluir(estado.arquivado)
    }

    // Sair com algo digitado pergunta antes; sem alterações, volta direto.
    var confirmandoSaida by rememberSaveable { mutableStateOf(false) }
    val perguntaAntesDeSair = estado.podeEditar && estado.temAlteracoes && !estado.concluido
    val tentarSair = { if (perguntaAntesDeSair) confirmandoSaida = true else onVoltar() }
    BackHandler(enabled = perguntaAntesDeSair) { confirmandoSaida = true }

    val titulo = when {
        !estado.editando -> R.string.produto_titulo_novo
        estado.podeEditar -> R.string.produto_titulo_editar
        else -> R.string.produto_titulo_detalhe
    }

    Scaffold(
        snackbarHost = { SnackbarHost(avisos) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(titulo), onVoltar = tentarSair) },
        // O Salvar fica sempre à vista, fora da rolagem.
        bottomBar = {
            if (estado.podeEditar && !estado.carregando && !estado.erroCarregar) {
                Surface(tonalElevation = 2.dp) {
                    BotaoPrimario(
                        texto = stringResource(R.string.comum_salvar),
                        onClick = onSalvar,
                        enabled = !estado.salvando,
                        modifier = Modifier.fillMaxWidth().larguraDeFormulario().imePadding().padding(16.dp),
                    )
                }
            }
        },
    ) { padding ->
        when {
            estado.carregando -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            estado.erroCarregar -> EstadoErro(
                stringResource(R.string.comum_erro_carregar),
                onTentarDeNovo,
                Modifier.padding(padding),
            )

            else -> Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .larguraDeFormulario()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // ── foto ──
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    FotoProduto(estado.fotoMostrada, estado.campos.nome, Modifier.size(120.dp))
                    estado.erroFoto?.let {
                        Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                    }
                    if (estado.podeEditar) BotoesDeFoto(onFotoEscolhida)
                }
                SecaoBasico(estado, onCamposChange, onNovaCategoriaChange)
                // Uma variação mostra os pares atributo e valor, como "Tamanho: M".
                if (estado.paiId != null || estado.original?.produtoPaiId != null) {
                    Column { CamposDeAtributos(estado.campos, estado.podeEditar, onCamposChange) }
                }
                SecaoPrecos(estado, onCamposChange)
                SecaoEstoque(estado, onCamposChange, onMovimentar)
                SecaoFornecedores(estado, onCamposChange)
                MaisOpcoes(estado, onCamposChange, onHistorico, onHistoricoCusto, onAbrirVariacao, onAdicionarVariacao) {
                    onConfirmarArquivarChange(true)
                }
            }
        }
    }

    if (confirmandoSaida) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.produto_descartar_titulo),
            texto = stringResource(R.string.produto_descartar_texto),
            rotuloConfirmar = stringResource(R.string.produto_descartar),
            onConfirmar = { confirmandoSaida = false; onVoltar() },
            onCancelar = { confirmandoSaida = false },
            perigo = true,
        )
    }

    estado.novaCategoria?.let { texto ->
        AlertDialog(
            onDismissRequest = { onNovaCategoriaChange(null) },
            title = { Text(stringResource(R.string.produto_nova_categoria)) },
            text = {
                CampoComRotulo(stringResource(R.string.produto_nome), texto, { onNovaCategoriaChange(it) })
            },
            confirmButton = { BotaoTexto(stringResource(R.string.comum_salvar), onConfirmarNovaCategoria) },
            dismissButton = {
                BotaoTexto(stringResource(R.string.comum_cancelar), { onNovaCategoriaChange(null) })
            },
        )
    }

    if (estado.confirmandoArquivar) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.produto_arquivar_titulo),
            texto = stringResource(R.string.produto_arquivar_texto),
            rotuloConfirmar = stringResource(R.string.produto_arquivar),
            onConfirmar = onArquivar,
            onCancelar = { onConfirmarArquivarChange(false) },
            perigo = true,
        )
    }
}

// Seção recolhida com o que se usa pouco: códigos, variações, históricos e ocultar.
// Abre sozinha para quem só consulta, para o pai com variações e quando um código tem erro.
@Composable
private fun MaisOpcoes(
    estado: ProdutoFormUiState,
    onChange: (CamposProduto) -> Unit,
    onHistorico: () -> Unit,
    onHistoricoCusto: () -> Unit,
    onAbrirVariacao: (String) -> Unit,
    onAdicionarVariacao: () -> Unit,
    onOcultar: () -> Unit,
) {
    var aberto by rememberSaveable { mutableStateOf(false) }
    val abertoSempre = !estado.podeEditar || estado.ehPai ||
        CampoProduto.SKU in estado.erros || CampoProduto.CODIGO in estado.erros
    val visivel = aberto || abertoSempre
    HorizontalDivider()
    BotaoTexto(
        texto = stringResource(if (visivel) R.string.produto_menos_opcoes else R.string.produto_mais_opcoes),
        onClick = { aberto = !aberto },
        enabled = !abertoSempre,
    )
    if (!visivel) return
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CamposDeCodigo(estado, onChange)
        Column { SecaoVariacoes(estado, onAbrirVariacao, onAdicionarVariacao) }
        // O produto pai não se movimenta, então não tem histórico.
        if (estado.original != null && !estado.ehPai) {
            BotaoTexto(stringResource(R.string.produto_historico), onHistorico)
        }
        if (estado.original != null && estado.papel.podeVerCusto()) {
            BotaoTexto(stringResource(R.string.custo_titulo), onHistoricoCusto)
        }
        // Um pai com variações ativas não pode ser ocultado.
        if (estado.podeEditar && estado.original?.ativo == true && !estado.ehPai) {
            BotaoTexto(stringResource(R.string.produto_arquivar), onOcultar, perigo = true)
        }
    }
}
