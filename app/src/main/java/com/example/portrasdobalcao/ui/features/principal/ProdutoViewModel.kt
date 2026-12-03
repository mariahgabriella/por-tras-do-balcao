package com.example.portrasdobalcao.ui.features.principal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Categoria
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.usecase.OrdemProdutos
import com.example.portrasdobalcao.domain.usecase.ordenarProdutos
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.GrupoProduto
import com.example.portrasdobalcao.domain.usecase.agruparVariacoes
import com.example.portrasdobalcao.domain.usecase.combinaCom
import com.example.portrasdobalcao.domain.usecase.repeteSkuOuCodigo
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SnackbarProduto {
    data object Salvo : SnackbarProduto
    // Guarda o id para o "Desfazer".
    data class Arquivado(val id: String, val nome: String) : SnackbarProduto

    // Não foi possível mostrar de novo: outro produto ativo já usa o SKU ou o código.
    data object NaoRestaurado : SnackbarProduto
}

// O que faz: guarda o estado da tela principal, usando os 4 estados do UiState.
// Por que existe: substitui os campos soltos carregando/erro/itens por um único campo "tela".
// O que quebra se sumir: a tela volta a decidir o estado com booleans soltos, sem checagem do compilador.
data class PrincipalUiState(
    val tela: UiState = UiState.Carregando,
    val busca: String = "",
    val pendenteExclusao: ProdutoItem? = null,
    val snackbar: SnackbarProduto? = null,
)

class ProdutoViewModel(private val repo: ProdutoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(PrincipalUiState())
    val estado: StateFlow<PrincipalUiState> = _estado.asStateFlow()

    private var todos: List<ProdutoItem> = emptyList()
    private var job: Job? = null

    init {
        carregar()
    }

    // O que faz: decide qual dos 4 UiState mostrar, buscando os dados do repositório.
    // Por que existe: concentra o try/catch num só lugar, longe da tela.
    // O que quebra se sumir: a tela fica sem saber se está carregando, vazia, com erro ou com sucesso.
    fun carregar() {
        job?.cancel()
        _estado.update { it.copy(tela = UiState.Carregando) }
        job = viewModelScope.launch {
            try {
                //delay(2000)
                //repo.observarItens().collect { lista ->
                repo.observarItens().collect { lista ->
                    todos = lista
                    val buscaAtual = _estado.value.busca
                    val novaTela = if (lista.isEmpty()) {
                        UiState.Vazio
                    } else {
                        UiState.Sucesso(filtrar(lista, buscaAtual))
                    }
                    _estado.update { it.copy(tela = novaTela) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(tela = UiState.Erro(erroDeLeitura(e))) }
            }
        }
        // Nunca devolve Vazio: sem a lista, os filtros sumiriam e não haveria como mostrar os ocultos.
        return PrincipalUiState(
            tela = UiState.Sucesso(itens),
            busca = texto,
            papel = catalogo.papel,
            filtros = escolha,
            categorias = catalogo.categorias,
        )
    }

    // O que faz: atualiza o texto da busca e refiltra a lista, só quando já existe uma lista de sucesso.
    // Por que existe: evita tentar filtrar quando a tela ainda está carregando ou com erro.
    // O que quebra se sumir: a busca para de funcionar, ou tenta filtrar uma lista que não existe.
    fun onBuscaChange(texto: String) {
        _estado.update { estado ->
            val novaTela = if (estado.tela is UiState.Sucesso) {
                UiState.Sucesso(filtrar(todos, texto))
            } else {
                estado.tela
            }
            estado.copy(busca = texto, tela = novaTela)
        }
    }

    // Antes de mostrar de novo, confere se o SKU e o código ainda estão livres: outro produto pode tê-los usado.
    fun restaurar(id: String) = alterar { loja, autor ->
        val alvo = produtos.observar(loja.lojaId, id).first() ?: return@alterar
        if (repeteSkuOuCodigo(alvo, produtos.observarAtivos(loja.lojaId).first())) {
            snackbar.value = SnackbarProduto.NaoRestaurado
            return@alterar
        }
        produtos.restaurar(loja.lojaId, autor, id)
    }

    // Só quem gere o catálogo altera produtos.
    private fun alterar(operacao: suspend (EstadoSessao.ComLoja, Autor) -> Unit) {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return
        if (!loja.papel.podeGerirCatalogo()) return
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        viewModelScope.launch { operacao(loja, autor) }
    }

    fun desfazerExclusao(item: ProdutoItem) {
        viewModelScope.launch {
            repo.restaurar(item).onFailure {
                _estado.update { it.copy(snackbar = SnackbarProduto.ErroDesfazer) }
            }
        }
    }

    /** Mensagens vindas da tela de cadastro/edição ("salvo" ou "excluido"). */
    fun mostrarMensagemDoFormulario(tipo: String) {
        val msg = when (tipo) {
            MSG_SALVO -> SnackbarProduto.Salvo
            MSG_EXCLUIDO -> SnackbarProduto.ExcluidoSemDesfazer
            else -> return
        }
        _estado.update { it.copy(snackbar = msg) }
    }

    fun snackbarConsumida() = _estado.update { it.copy(snackbar = null) }

    private fun filtrar(lista: List<ProdutoItem>, busca: String): List<ProdutoItem> {
        val termo = normalizar(busca)
        return if (termo.isEmpty()) lista else lista.filter { normalizar(it.nome).contains(termo) }
    }

    companion object {
        const val MSG_SALVO = "salvo"
        const val MSG_EXCLUIDO = "excluido"
    }
}
