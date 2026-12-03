package com.example.portrasdobalcao.ui.features.produto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.repository.FotoRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.AplicarMovimento
import com.example.portrasdobalcao.domain.usecase.PedidoMovimento
import com.example.portrasdobalcao.domain.usecase.CadastroProduto
import com.example.portrasdobalcao.domain.usecase.validarProduto
import com.example.portrasdobalcao.util.centavosParaTexto
import com.example.portrasdobalcao.util.normalizar
import com.example.portrasdobalcao.util.parseCentavos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * O que faz: carrega, edita e salva um produto.
 * Por que existe: a tela só desenha o estado.
 * O que quebra se sumir: não há como cadastrar produtos.
 */
class ProdutoFormViewModel(
    sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val produtos: ProdutoRepository,
    private val categorias: CategoriaRepository,
    private val aplicarMovimento: AplicarMovimento,
    private val fotos: FotoRepository,
    private val produtoId: String?,
    private val paiId: String? = null,
) : ViewModel() {
    private val loja = sessao.estado.value as? EstadoSessao.ComLoja
    private val _estado = MutableStateFlow(
        ProdutoFormUiState(editando = produtoId != null, carregando = produtoId != null)
    )
    val estado: StateFlow<ProdutoFormUiState> = _estado.asStateFlow()

    init {
        if (loja != null) {
            _estado.update { it.copy(papel = loja.papel) }
            observarCategorias(loja.lojaId)
            observarAtivos(loja.lojaId)
            carregar()
            copiarDoPai(loja.lojaId)
        }
    }

    // Uma variação nova começa com os dados do produto pai.
    private fun copiarDoPai(lojaId: String) {
        val id = paiId ?: return
        _estado.update { it.copy(paiId = id, campos = it.campos.copy(atributos = listOf("" to ""))) }
        viewModelScope.launch {
            val pai = produtos.observar(lojaId, id)
                .catch { _estado.update { it.copy(erroCarregar = true) } }
                .firstOrNull() ?: return@launch
            _estado.update {
                it.copy(
                    campos = camposDe(pai).copy(sku = "", codigoBarras = "", atributos = listOf("" to "")),
                )
            }
        }
    }

    private fun observarCategorias(lojaId: String) {
        viewModelScope.launch {
            categorias.observar(lojaId)
                .catch { _estado.update { it.copy(erroCarregar = true) } }
                .collect { lista -> _estado.update { it.copy(categorias = lista) } }
        }
    }

    private fun observarAtivos(lojaId: String) {
        viewModelScope.launch {
            produtos.observarAtivos(lojaId)
                .catch { _estado.update { it.copy(erroCarregar = true) } }
                .collect { lista -> _estado.update { it.copy(ativos = lista) } }
        }
    }

    // Preenche os campos na primeira leitura; depois só atualiza o que veio do banco.
    fun carregar() {
        val atual = loja ?: return
        val id = produtoId ?: return
        _estado.update { it.copy(carregando = it.original == null, erroCarregar = false) }
        viewModelScope.launch {
            produtos.observar(atual.lojaId, id)
                .catch { _estado.update { it.copy(carregando = false, erroCarregar = true) } }
                .collect { produto ->
                    _estado.update {
                        it.copy(
                            carregando = false,
                            erroCarregar = produto == null,
                            campos = if (it.original == null && produto != null) camposDe(produto) else it.campos,
                            original = produto ?: it.original,
                        )
                    }
                }
        }
    }

    private fun camposDe(p: Produto) = CamposProduto(
        nome = p.nome,
        sku = p.sku,
        codigoBarras = p.codigoBarras,
        categoriaId = p.categoriaId,
        unidade = p.unidade,
        custo = centavosParaTexto(p.precoCustoCentavos),
        venda = p.precoVendaCentavos?.let(::centavosParaTexto).orEmpty(),
        minima = p.quantidadeMinima.toString(),
        atributos = p.atributos.map { it.key to it.value },
    )

    // Ao digitar, some a mensagem de erro do campo alterado.
    fun onCamposChange(novos: CamposProduto) = _estado.update { s ->
        val validado = validarProduto(cadastroDe(s.copy(campos = novos)), s.ativos)
        s.copy(campos = novos, erros = s.erros.filterKeys { it in validado })
    }

    private fun cadastroDe(s: ProdutoFormUiState) = CadastroProduto(
        id = s.original?.id,
        nome = s.campos.nome,
        sku = s.campos.sku,
        codigoBarras = s.campos.codigoBarras,
        categoriaId = s.campos.categoriaId,
        custo = s.campos.custo,
        venda = s.campos.venda,
        minima = s.campos.minima,
        quantidadeInicial = s.campos.quantidadeInicial.takeIf { s.original == null },
    )

    // ── Nova categoria ──
    fun onNovaCategoriaChange(texto: String?) = _estado.update { it.copy(novaCategoria = texto) }

    // Cria a categoria, ou escolhe a que já existe com o mesmo nome.
    fun confirmarNovaCategoria() {
        val atual = loja ?: return
        val nome = _estado.value.novaCategoria?.trim().orEmpty()
        if (nome.isEmpty()) return
        viewModelScope.launch {
            val existente = _estado.value.categorias.firstOrNull { it.nomeNormalizado == normalizar(nome) }
            val id = existente?.id ?: categorias.criar(atual.lojaId, nome)
            _estado.update { it.copy(novaCategoria = null, campos = it.campos.copy(categoriaId = id)) }
        }
    }

    // Grava o cadastro e, se for novo, a quantidade inicial como uma entrada.
    fun salvar() {
        val atual = loja ?: return
        val s = _estado.value
        if (!s.podeEditar || s.concluido) return
        val erros = validarProduto(cadastroDe(s), s.ativos)
        if (erros.isNotEmpty()) {
            _estado.update { it.copy(erros = erros) }
            return
        }
        val autor = Autor(atual.uid, auth.usuarioAtual?.nome.orEmpty())
        val novo = s.original == null
        val campos = s.campos
        val base = s.original
            ?: Produto(id = produtos.novoId(atual.lojaId), nome = "", produtoPaiId = paiId)
        val produto = base.copy(
            nome = campos.nome.trim(),
            sku = campos.sku.trim(),
            codigoBarras = campos.codigoBarras.trim(),
            categoriaId = campos.categoriaId,
            unidade = campos.unidade,
            precoCustoCentavos = parseCentavos(campos.custo) ?: 0,
            precoVendaCentavos = parseCentavos(campos.venda),
            quantidadeMinima = campos.minima.toIntOrNull() ?: 0,
            // Linhas incompletas são ignoradas.
            atributos = campos.atributos
                .filter { it.first.isNotBlank() && it.second.isNotBlank() }
                .associate { it.first.trim() to it.second.trim() },
        )
        if (s.salvando) return
        _estado.update { it.copy(salvando = true) }
        viewModelScope.launch {
            val custoMudou = s.original != null && s.original.precoCustoCentavos != produto.precoCustoCentavos
            produtos.salvar(atual.lojaId, autor, produto, novo, custoMudou)
            val inicial = campos.quantidadeInicial.toIntOrNull() ?: 0
            if (novo && inicial > 0) {
                val pedido = PedidoMovimento(produto, TipoMovimento.ENTRADA, inicial, ID_LOCAL_PADRAO)
                aplicarMovimento(atual.lojaId, autor, pedido)
            }
            // A tela só fecha depois que a foto foi copiada para o aparelho.
            s.fotoNova?.let { fotos.guardarEEnviar(atual.lojaId, produto.id, it) }
            _estado.update { it.copy(concluido = true) }
        }
    }

    // ── Arquivar ──
    fun onConfirmarArquivarChange(mostrar: Boolean) = _estado.update { it.copy(confirmandoArquivar = mostrar) }

    fun arquivar() {
        val atual = loja ?: return
        val produto = _estado.value.original ?: return
        val autor = Autor(atual.uid, auth.usuarioAtual?.nome.orEmpty())
        _estado.update { it.copy(confirmandoArquivar = false, concluido = true) }
        viewModelScope.launch { produtos.arquivar(atual.lojaId, autor, produto.id) }
    }
}
