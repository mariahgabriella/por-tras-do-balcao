package com.example.portrasdobalcao.ui.features.compras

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
import com.example.portrasdobalcao.domain.model.PedidoCompra
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.ItemRecebido
import com.example.portrasdobalcao.domain.usecase.ReceberPedido
import com.example.portrasdobalcao.domain.usecase.Recebimento
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.util.centavosParaTexto
import com.example.portrasdobalcao.util.parseCentavos
import com.example.portrasdobalcao.ui.esperarLoja
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LinhaRecebimento(
    val produtoId: String,
    val nome: String,
    val quantidade: String,
    val custo: String,
    // Nulo enquanto a pessoa não mexeu: vale "ligado quando o custo difere".
    val escolhaAtualizar: Boolean? = null,
    val custoAtualCentavos: Long? = null,
) {
    val atualizarCusto: Boolean
        get() = escolhaAtualizar ?: (parseCentavos(custo) != custoAtualCentavos)
}

data class RecebimentoUiState(
    val pedido: PedidoCompra? = null,
    val linhas: List<LinhaRecebimento> = emptyList(),
    val locais: List<Local> = emptyList(),
    val localId: String = ID_LOCAL_PADRAO,
    val numeroNota: String = "",
    @StringRes val erro: Int? = null,
    val carregando: Boolean = true,
    // A sessão ou a leitura falhou; a tela oferece "Tentar de novo".
    val erroCarregar: Boolean = false,
    val concluido: Boolean = false,
    // Para mostrar a foto de cada item.
    val produtos: List<Produto> = emptyList(),
)

/*
 * O que faz: controla a conferência do que chegou.
 * Por que existe: quantidade e custo recebidos podem diferir do pedido.
 * O que quebra se sumir: não há como receber um pedido.
 */
class RecebimentoViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val pedidos: PedidoCompraRepository,
    private val produtos: ProdutoRepository,
    private val locais: LocalRepository,
    private val receberPedido: ReceberPedido,
    private val pedidoId: String,
) : ViewModel() {
    private val _estado = MutableStateFlow(RecebimentoUiState())
    val estado: StateFlow<RecebimentoUiState> = _estado.asStateFlow()
    private var catalogo = emptyList<Produto>()

    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    private var leitura: Job? = null

    init {
        carregar()
    }

    fun tentarDeNovo() = carregar()

    // Espera a sessão (até 10 s) e observa pedidos, produtos e locais; sem loja ou sem permissão, mostra o erro.
    private fun carregar() {
        leitura?.cancel()
        _estado.update { it.copy(carregando = true, erroCarregar = false) }
        leitura = viewModelScope.launch {
            val loja = sessao.esperarLoja()?.takeIf { it.papel.podeGerirCatalogo() }
            if (loja == null) {
                _estado.update { it.copy(carregando = false, erroCarregar = true) }
                return@launch
            }
            combine(
                pedidos.observarTodos(loja.lojaId),
                produtos.observarAtivos(loja.lojaId),
                locais.observar(loja.lojaId),
            ) { todos, itens, onde -> Triple(todos.firstOrNull { it.id == pedidoId }, itens, onde) }
                .catch { _estado.update { it.copy(carregando = false, erroCarregar = true) } }
                .collect { (pedido, itens, onde) ->
                    catalogo = itens
                    _estado.update { atual ->
                        // As linhas são criadas uma vez; depois só o custo atual é atualizado.
                        val base = atual.linhas.ifEmpty {
                            pedido?.itens.orEmpty().map {
                                LinhaRecebimento(
                                    it.produtoId,
                                    it.nome,
                                    it.quantidade.toString(),
                                    centavosParaTexto(it.custoUnitarioCentavos),
                                )
                            }
                        }
                        val linhas = base.map { linha ->
                            val produto = itens.firstOrNull { it.id == linha.produtoId }
                            linha.copy(custoAtualCentavos = produto?.precoCustoCentavos)
                        }
                        atual.copy(carregando = false, pedido = pedido, linhas = linhas, locais = onde, produtos = itens)
                    }
                }
        }
    }

    fun onNotaChange(texto: String) = _estado.update { it.copy(numeroNota = texto, erro = null) }

    fun onLocalChange(id: String) = _estado.update { it.copy(localId = id) }

    fun onLinhaChange(linha: LinhaRecebimento) {
        if (!linha.quantidade.all { it.isDigit() }) return
        _estado.update { s ->
            s.copy(linhas = s.linhas.map { if (it.produtoId == linha.produtoId) linha else it }, erro = null)
        }
    }

    fun confirmar() {
        val loja = lojaAtual() ?: return
        val s = _estado.value
        val pedido = s.pedido ?: return
        if (s.concluido) return
        val itens = s.linhas.map { linha ->
            val quantidade = linha.quantidade.toIntOrNull() ?: 0
            val custo = parseCentavos(linha.custo)
            if (quantidade > 0 && custo == null) {
                _estado.update { it.copy(erro = R.string.movimento_custo_invalido) }
                return
            }
            ItemRecebido(linha.produtoId, quantidade, custo ?: 0, linha.atualizarCusto)
        }
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        val recebimento = Recebimento(s.numeroNota, s.localId, itens)
        when (val resultado = receberPedido(loja.lojaId, autor, pedido, recebimento, catalogo)) {
            is Resultado.Sucesso -> _estado.update { it.copy(concluido = true) }
            is Resultado.Falha -> _estado.update { it.copy(erro = resultado.erro.mensagemRes()) }
        }
    }
}
