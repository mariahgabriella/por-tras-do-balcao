package com.example.portrasdobalcao.ui.features.estoque

import androidx.lifecycle.ViewModel
import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.usecase.AplicarMovimento
import com.example.portrasdobalcao.domain.usecase.combinaCom
import com.example.portrasdobalcao.domain.usecase.PedidoMovimento
import com.example.portrasdobalcao.ui.mensagemRes
import kotlinx.coroutines.launch
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Local
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.erroDeLeitura
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Um produto e o saldo mostrado: do local escolhido ou o total.
data class ItemEstoque(val produto: Produto, val saldo: Int)

// O que foi escolhido na tela.
data class FiltrosEstoque(
    val localId: String? = null,
    val soEstoqueBaixo: Boolean = false,
    // Preenchido pelo leitor de código de barras.
    val codigo: String? = null,
    // Texto digitado na busca por nome, SKU ou código.
    val busca: String = "",
)

// Aviso depois de um + ou −: guarda o que foi feito para o "Desfazer" fazer o contrário.
sealed interface AvisoEstoque {
    data class Feito(val produto: Produto, val entrada: Boolean, val localId: String) : AvisoEstoque
    data class Falhou(@StringRes val mensagem: Int) : AvisoEstoque
}

data class EstoqueUiState(
    val tela: UiState<List<ItemEstoque>> = UiState.Carregando,
    val locais: List<Local> = emptyList(),
    val papel: Papel = Papel.FUNCIONARIO,
    val filtros: FiltrosEstoque = FiltrosEstoque(),
    val aviso: AvisoEstoque? = null,
)

class EstoqueViewModel(private val repo: ProdutoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstoqueUiState())
    val estado: StateFlow<EstoqueUiState> = _estado.asStateFlow()

/*
 * O que faz: monta a lista de saldos da aba Estoque.
 * Por que existe: a tela só desenha o estado.
 * O que quebra se sumir: a aba Estoque não abre.
 */
class EstoqueViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    produtos: ProdutoRepository,
    locais: LocalRepository,
    private val aplicarMovimento: AplicarMovimento,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val aviso = MutableStateFlow<AvisoEstoque?>(null)
    private val filtros = MutableStateFlow(FiltrosEstoque())

    init {
        carregar()
    }

    // O que faz: decide qual UiState mostrar na tela de estoque.
    // Por que existe: segue o mesmo padrão de try/catch da tela Principal.
    // O que quebra se sumir: a tela fica sem saber se está carregando, vazia, com erro ou com sucesso.
    fun carregar() {
        job?.cancel()
        _estado.update { it.copy(tela = UiState.Carregando) }
        job = viewModelScope.launch {
            try {
                repo.observarItens().collect { lista ->
                    _estado.update {
                        it.copy(tela = if (lista.isEmpty()) UiState.Vazio else UiState.Sucesso(lista))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(tela = UiState.Erro(erroDeLeitura(e))) }
            }
        }
    }

    val estado: StateFlow<EstoqueUiState> = combine(dados, filtros, aviso) { d, f, a -> montar(d, f).copy(aviso = a) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstoqueUiState())

    fun abrirMovimentacao(produto: ProdutoItem) {
        _estado.update { it.copy(produtoEmMovimentacao = produto, quantidadeInput = "", resultado = null) }
    }

    fun fecharMovimentacao() {
        _estado.update { it.copy(produtoEmMovimentacao = null) }
    }

    fun onTipoChange(tipo: TipoMovimentacao) {
        _estado.update { it.copy(tipoMovimentacao = tipo) }
    }

    fun onQuantidadeChange(valor: String) {
        if (valor.all { it.isDigit() }) {
            _estado.update { it.copy(quantidadeInput = valor) }
        }
        val loja = dados.itens
        // Um local removido deixa de valer como filtro.
        val localId = escolha.localId?.takeIf { id -> loja.locais.any { it.id == id } }
        val itens = loja.produtos
            .filter { !escolha.soEstoqueBaixo || it.estoqueBaixo }
            .filter { escolha.codigo == null || it.codigoBarras == escolha.codigo }
            .filter { it.combinaCom(escolha.busca) }
            .sortedBy { normalizar(it.nome) }
            .map { ItemEstoque(it, if (localId == null) it.quantidadeTotal else it.estoquePorLocal[localId] ?: 0) }
        return EstoqueUiState(
            tela = if (loja.produtos.isEmpty()) UiState.Vazio else UiState.Sucesso(itens),
            locais = loja.locais,
            papel = loja.papel,
            filtros = escolha.copy(localId = localId),
        )
    }

    fun confirmar() {
        val s = _estado.value
        val produtoId = s.produtoEmMovimentacao?.id ?: return
        val qtd = s.quantidadeInput.toIntOrNull() ?: 0

        viewModelScope.launch {
            val res = repo.movimentar(produtoId, s.tipoMovimentacao, qtd)
            _estado.update { it.copy(resultado = res) }
            if (res is ResultadoOperacao.Sucesso) {
                fecharMovimentacao()
            }
        }
    }

    // Entrada ou saída de 1 unidade, no local filtrado ou no padrão. O saldo nunca fica negativo:
    // o caso de uso recusa a saída sem estoque e a tela mostra o motivo.
    fun ajustarUmaUnidade(produto: Produto, entrada: Boolean) = movimentarUma(produto, entrada, avisar = true)

    // Desfazer é o movimento contrário, para o histórico continuar completo.
    fun desfazer(feito: AvisoEstoque.Feito) = movimentarUma(feito.produto, !feito.entrada, avisar = false, localId = feito.localId)

    private fun movimentarUma(produto: Produto, entrada: Boolean, avisar: Boolean, localId: String? = null) {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return
        val local = localId ?: filtros.value.localId ?: localDoToque(produto, entrada)
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        val tipo = if (entrada) TipoMovimento.ENTRADA else TipoMovimento.SAIDA
        viewModelScope.launch {
            val pedido = PedidoMovimento(produto, tipo, 1, local)
            when (val resultado = aplicarMovimento(loja.lojaId, autor, pedido)) {
                is Resultado.Sucesso ->
                    if (avisar) aviso.value = AvisoEstoque.Feito(produto, entrada, local)
                is Resultado.Falha -> aviso.value = AvisoEstoque.Falhou(resultado.erro.mensagemRes())
            }
        }
    }

    // Sem local filtrado: a entrada vai para o local padrão. A saída sai do padrão se ele tiver estoque;
    // senão, do primeiro local que tiver. Assim o − funciona quando o total é maior que zero.
    private fun localDoToque(produto: Produto, entrada: Boolean): String {
        if (entrada || (produto.estoquePorLocal[ID_LOCAL_PADRAO] ?: 0) > 0) return ID_LOCAL_PADRAO
        return produto.estoquePorLocal.entries.firstOrNull { it.value > 0 }?.key ?: ID_LOCAL_PADRAO
    }

    fun avisoConsumido() {
        aviso.value = null
    }

    fun tentarDeNovo() {
        tentativa.value++
    }
}
