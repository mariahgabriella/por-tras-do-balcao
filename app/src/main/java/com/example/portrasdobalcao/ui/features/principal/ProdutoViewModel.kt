package com.example.portrasdobalcao.ui.features.principal

import androidx.compose.material.icons.automirrored.outlined.List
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
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Um produto pronto para a lista, com as variações dele.
data class ItemProdutoUi(
    val grupo: GrupoProduto,
    val categoria: String,
    val expandido: Boolean = false,
) {
    val produto: Produto get() = grupo.produto
}

// Ordenação e filtros escolhidos na tela.
data class Filtros(
    val ordem: OrdemProdutos = OrdemProdutos.NOME,
    val categoriaId: String? = null,
    val soEstoqueBaixo: Boolean = false,
    val mostrarArquivados: Boolean = false,
)

sealed interface SnackbarProduto {
    data object Salvo : SnackbarProduto
    // Guarda o id para o "Desfazer".
    data class Arquivado(val id: String, val nome: String) : SnackbarProduto
}

data class PrincipalUiState(
    val tela: UiState<List<ItemProdutoUi>> = UiState.Carregando,
    val busca: String = "",
    val papel: Papel = Papel.FUNCIONARIO,
    val filtros: Filtros = Filtros(),
    val categorias: List<Categoria> = emptyList(),
    val snackbar: SnackbarProduto? = null,
)

// Tudo o que vem do banco para montar a lista.
private data class Catalogo(
    val papel: Papel,
    val produtos: List<Produto>,
    val categorias: List<Categoria>,
    val arquivados: List<Produto>,
)

/*
 * O que faz: monta a lista de produtos com busca.
 * Por que existe: a tela só desenha o estado.
 * O que quebra se sumir: a tela Produtos não abre.
 */
class ProdutoViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val produtos: ProdutoRepository,
    categorias: CategoriaRepository,
) : ViewModel() {
    private val busca = MutableStateFlow("")
    private val filtros = MutableStateFlow(Filtros())
    // Pais que estão abertos mostrando as variações.
    private val expandidos = MutableStateFlow(emptySet<String>())
    private val tentativa = MutableStateFlow(0)
    private val snackbar = MutableStateFlow<SnackbarProduto?>(null)

    // Os arquivados só são lidos quando o filtro está ligado.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun arquivadosSeLigado(lojaId: String) = filtros
        .map { it.mostrarArquivados }
        .distinctUntilChanged()
        .flatMapLatest { ligado ->
            if (ligado) produtos.observarArquivados(lojaId) else flowOf(emptyList())
        }

    private val catalogo = sessao.observarDaLoja(tentativa) { loja ->
        combine(
            produtos.observarAtivos(loja.lojaId),
            categorias.observar(loja.lojaId),
            arquivadosSeLigado(loja.lojaId),
        ) { ativos, cats, arquivados -> Catalogo(loja.papel, ativos, cats, arquivados) }
    }

    val estado: StateFlow<PrincipalUiState> =
        combine(catalogo, busca, filtros, expandidos, snackbar) { dados, texto, escolha, abertos, aviso ->
            montar(dados, texto, escolha, abertos).copy(snackbar = aviso)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrincipalUiState())

    // Aplica busca, filtros e ordenação em memória.
    private fun montar(
        dados: UiState<Catalogo>,
        texto: String,
        escolha: Filtros,
        abertos: Set<String>,
    ): PrincipalUiState {
        if (dados !is UiState.Sucesso) {
            val outro: UiState<List<ItemProdutoUi>> =
                if (dados is UiState.Erro) dados else UiState.Carregando
            return PrincipalUiState(tela = outro, busca = texto, filtros = escolha)
        }
        val catalogo = dados.itens
        val todos = catalogo.produtos + catalogo.arquivados
        // O grupo passa se o pai passar; senão, ficam só as variações que passarem.
        fun passa(p: Produto) = p.combinaCom(texto) &&
            (escolha.categoriaId == null || p.categoriaId == escolha.categoriaId) &&
            (!escolha.soEstoqueBaixo || p.estoqueBaixo)
        val grupos = agruparVariacoes(todos).filter { g ->
            val paiPassa = passa(g.produto) && !(escolha.soEstoqueBaixo && g.ehPai)
            paiPassa || g.variacoes.any(::passa)
        }
        val nomes = catalogo.categorias.associate { it.id to it.nome }
        val itens = ordenarProdutos(grupos, escolha.ordem).map {
            // Durante a busca os grupos abrem sozinhos, para o resultado aparecer.
            val aberto = it.produto.id in abertos || texto.isNotBlank()
            ItemProdutoUi(it, nomes[it.produto.categoriaId].orEmpty(), aberto)
        }
        val tela = if (todos.isEmpty()) UiState.Vazio else UiState.Sucesso(itens)
        return PrincipalUiState(
            tela = tela,
            busca = texto,
            papel = catalogo.papel,
            filtros = escolha,
            categorias = catalogo.categorias,
        )
    }

    fun onBuscaChange(texto: String) {
        busca.value = texto
    }

    fun alternarGrupo(id: String) {
        expandidos.value = expandidos.value.let { if (id in it) it - id else it + id }
    }

    fun onFiltrosChange(novos: Filtros) {
        filtros.value = novos
    }

    // Exclusão lógica, com opção de desfazer.
    fun arquivar(produto: Produto) = alterar { loja, autor ->
        produtos.arquivar(loja.lojaId, autor, produto.id)
        snackbar.value = SnackbarProduto.Arquivado(produto.id, produto.nome)
    }

    fun restaurar(id: String) = alterar { loja, autor -> produtos.restaurar(loja.lojaId, autor, id) }

    // Só quem gere o catálogo altera produtos.
    private fun alterar(operacao: suspend (EstadoSessao.ComLoja, Autor) -> Unit) {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return
        if (!loja.papel.podeGerirCatalogo()) return
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        viewModelScope.launch { operacao(loja, autor) }
    }

    fun tentarDeNovo() {
        tentativa.value++
    }

    // Mensagem enviada pelo formulário ao voltar; ocultar traz o produto para o Desfazer.
    fun mostrarMensagemDoFormulario(tipo: String, produtoId: String? = null, nome: String? = null) {
        when {
            tipo == MSG_SALVO -> snackbar.value = SnackbarProduto.Salvo
            tipo == MSG_ARQUIVADO && produtoId != null && nome != null ->
                snackbar.value = SnackbarProduto.Arquivado(produtoId, nome)
        }
    }

    fun snackbarConsumida() {
        snackbar.value = null
    }

    companion object {
        const val MSG_SALVO = "salvo"
        const val MSG_ARQUIVADO = "arquivado"
    }
}
