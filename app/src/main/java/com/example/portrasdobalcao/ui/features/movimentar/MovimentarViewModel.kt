package com.example.portrasdobalcao.ui.features.movimentar

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.podeAjustarEstoque
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.AplicarMovimento
import com.example.portrasdobalcao.domain.usecase.PedidoMovimento
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.util.parseCentavos
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// O que foi digitado na folha de movimentação.
data class CamposMovimento(
    val tipo: TipoMovimento = TipoMovimento.ENTRADA,
    val quantidade: String = "",
    // Só no ajuste: se soma ou subtrai.
    val ajusteSoma: Boolean = true,
    val origemId: String = ID_LOCAL_PADRAO,
    val destinoId: String? = null,
    val lote: String = "",
    val validade: Long? = null,
    val custo: String = "",
    // Texto do alerta de estoque mínimo; começa com o valor salvo.
    val minima: String? = null,
)

data class MovimentarUiState(
    // Nulo quando a folha está fechada.
    val produto: Produto? = null,
    val locais: List<Local> = emptyList(),
    val papel: Papel = Papel.FUNCIONARIO,
    val campos: CamposMovimento = CamposMovimento(),
    @StringRes val erro: Int? = null,
    // Aviso para mostrar depois que a ação deu certo.
    @StringRes val mensagem: Int? = null,
)

/*
 * O que faz: controla a folha "Movimentar" de um produto.
 * Por que existe: a aba Estoque e o detalhe do produto usam a mesma folha.
 * O que quebra se sumir: não há como dar entrada, saída, transferir ou ajustar.
 */
class MovimentarViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val produtos: ProdutoRepository,
    private val locais: LocalRepository,
    private val aplicarMovimento: AplicarMovimento,
) : ViewModel() {
    private val _estado = MutableStateFlow(MovimentarUiState())
    val estado: StateFlow<MovimentarUiState> = _estado.asStateFlow()
    private var observacao: Job? = null

    private fun lojaAtual() = sessao.estado.value as? EstadoSessao.ComLoja

    // Abre a folha e acompanha o produto, para o saldo ficar sempre atual.
    fun abrir(produtoId: String) {
        val loja = lojaAtual() ?: return
        observacao?.cancel()
        _estado.value = MovimentarUiState(papel = loja.papel)
        observacao = viewModelScope.launch {
            combine(produtos.observar(loja.lojaId, produtoId), locais.observar(loja.lojaId)) { p, l -> p to l }
                .catch { _estado.update { it.copy(produto = null, mensagem = R.string.comum_erro_carregar) } }
                .collect { (produto, onde) -> _estado.update { it.copy(produto = produto, locais = onde) } }
        }
    }

    fun fechar() {
        observacao?.cancel()
        _estado.update { MovimentarUiState(mensagem = it.mensagem) }
    }

    fun onCamposChange(campos: CamposMovimento) {
        if (!campos.quantidade.all { it.isDigit() } || campos.minima?.all { it.isDigit() } == false) return
        _estado.update { it.copy(campos = campos, erro = null) }
    }

    fun confirmar() {
        val loja = lojaAtual() ?: return
        val s = _estado.value
        val produto = s.produto ?: return
        val c = s.campos
        if (c.tipo == TipoMovimento.AJUSTE && !loja.papel.podeAjustarEstoque()) return

        val quantidade = c.quantidade.toIntOrNull() ?: 0
        val entrada = c.tipo == TipoMovimento.ENTRADA
        // O custo é opcional, mas se for digitado precisa ser um valor válido.
        val informaCusto = entrada && loja.papel.podeVerCusto() && c.custo.isNotBlank()
        val custo = if (informaCusto) parseCentavos(c.custo) else null
        if (informaCusto && custo == null) {
            _estado.update { it.copy(erro = R.string.movimento_custo_invalido) }
            return
        }
        val pedido = PedidoMovimento(
            produto = produto,
            tipo = c.tipo,
            quantidade = if (c.tipo == TipoMovimento.AJUSTE && !c.ajusteSoma) -quantidade else quantidade,
            localId = c.origemId,
            localDestinoId = c.destinoId.takeIf { c.tipo == TipoMovimento.TRANSFERENCIA },
            custoUnitarioCentavos = custo,
            lote = c.lote.trim().takeIf { entrada && it.isNotEmpty() },
            validade = c.validade.takeIf { entrada },
        )
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        viewModelScope.launch {
            when (val resultado = aplicarMovimento(loja.lojaId, autor, pedido)) {
                is Resultado.Sucesso -> {
                    _estado.update { it.copy(mensagem = R.string.movimentacao_sucesso) }
                    fechar()
                }
                is Resultado.Falha -> _estado.update { it.copy(erro = resultado.erro.mensagemRes()) }
            }
        }
    }

    // Salva o alerta sem mexer no estoque.
    fun salvarMinima() {
        val loja = lojaAtual() ?: return
        if (!loja.papel.podeGerirCatalogo()) return
        val s = _estado.value
        val produto = s.produto ?: return
        val minima = s.campos.minima?.toIntOrNull() ?: return
        produtos.definirQuantidadeMinima(loja.lojaId, produto.id, minima)
        _estado.update { it.copy(mensagem = R.string.alerta_estoque_configurado) }
        fechar()
    }

    fun mensagemConsumida() {
        _estado.update { it.copy(mensagem = null) }
    }
}
