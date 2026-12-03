package com.example.portrasdobalcao.ui.features.produto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class CampoForm { NOME, CATEGORIA, QUANTIDADE, MINIMA, CUSTO }
enum class ErroCampo { VAZIO, CUSTO_INVALIDO, QUANTIDADE_INVALIDA }
enum class MensagemForm { ERRO_SALVAR, ERRO_EXCLUIR }
enum class ConclusaoForm { SALVO, EXCLUIDO }

data class ProdutoFormUiState(
    val editando: Boolean = false,
    val carregando: Boolean = false,
    val erroCarregar: Boolean = false,
    val naoEncontrado: Boolean = false,
    val nome: String = "",
    val categoria: String = "",
    val quantidade: String = "",
    val minima: String = "",
    val custo: String = "",
    val erroNome: ErroCampo? = null,
    val erroCategoria: ErroCampo? = null,
    val erroQuantidade: ErroCampo? = null,
    val erroMinima: ErroCampo? = null,
    val erroCusto: ErroCampo? = null,
    val salvando: Boolean = false,
    val confirmandoExclusao: Boolean = false,
    val mensagem: MensagemForm? = null,
    val concluido: ConclusaoForm? = null,
)

/** produtoId == null: modo novo. Caso contrário: modo edição. */
class ProdutoFormViewModel(
    sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val produtos: ProdutoRepository,
    private val categorias: CategoriaRepository,
    private val aplicarMovimento: AplicarMovimento,
    private val fotos: FotoRepository,
    private val fornecedores: FornecedorRepository,
    private val produtoId: String?,
    private val paiId: String? = null,
) : ViewModel() {
    private val _estado = MutableStateFlow(ProdutoFormUiState(editando = produtoId != null))
    val estado: StateFlow<ProdutoFormUiState> = _estado.asStateFlow()

    init {
        if (loja != null) {
            _estado.update { it.copy(papel = loja.papel) }
            observarCategorias(loja.lojaId)
            observarAtivos(loja.lojaId)
            observarFornecedores(loja.lojaId)
            carregar()
            copiarDoPai(loja.lojaId)
        }
    }

    fun carregarProduto(id: Long) {
        _estado.update { it.copy(carregando = true, erroCarregar = false, naoEncontrado = false) }
        viewModelScope.launch {
            repo.buscarItem(id).fold(
                onSuccess = { item ->
                    if (item == null) {
                        _estado.update { it.copy(carregando = false, naoEncontrado = true) }
                    } else {
                        _estado.update {
                            it.copy(
                                carregando = false,
                                nome = item.nome,
                                categoria = item.categoria,
                                quantidade = item.quantidade.toString(),
                                minima = item.quantidadeMinima.toString(),
                                custo = String.format(Locale("pt", "BR"), "%.2f", item.precoCusto),
                            )
                        }
                    }
                },
                onFailure = { _estado.update { it.copy(carregando = false, erroCarregar = true) } },
            )
        }
    }

    fun tentarCarregarDeNovo() {
        if (produtoId != null) carregarProduto(produtoId)
    }

    fun onCampoChange(campo: CampoForm, texto: String) {
        _estado.update {
            when (campo) {
                CampoForm.NOME -> it.copy(nome = texto, erroNome = null)
                CampoForm.CATEGORIA -> it.copy(categoria = texto, erroCategoria = null)
                CampoForm.QUANTIDADE -> it.copy(quantidade = apenasDigitos(texto), erroQuantidade = null)
                CampoForm.MINIMA -> it.copy(minima = apenasDigitos(texto), erroMinima = null)
                CampoForm.CUSTO -> it.copy(custo = filtrarDecimal(texto), erroCusto = null)
            }
        }
    }

    private fun observarFornecedores(lojaId: String) {
        viewModelScope.launch {
            fornecedores.observarTodos(lojaId)
                .catch { _estado.update { it.copy(erroCarregar = true) } }
                .collect { lista -> _estado.update { it.copy(fornecedores = lista) } }
        }
    }

    private fun observarAtivos(lojaId: String) {
        viewModelScope.launch {
            produtos.observarAtivos(lojaId)
                .catch { _estado.update { it.copy(erroCarregar = true) } }
                .collect { lista -> _estado.update { it.copy(ativos = lista) } }
        }
    }

    fun salvar() {
        val s = _estado.value
        if (s.salvando) return // impede duplo toque

        val novo = s.copy(
            erroNome = validar(CampoForm.NOME, s),
            erroCategoria = validar(CampoForm.CATEGORIA, s),
            erroQuantidade = validar(CampoForm.QUANTIDADE, s),
            erroMinima = validar(CampoForm.MINIMA, s),
            erroCusto = validar(CampoForm.CUSTO, s),
        )
        val temErro = listOf(
            novo.erroNome, novo.erroCategoria, novo.erroQuantidade, novo.erroMinima, novo.erroCusto,
        ).any { it != null }
        if (temErro) {
            _estado.value = novo
            return
        }

        _estado.value = novo.copy(salvando = true)
        viewModelScope.launch {
            repo.salvar(
                id = produtoId,
                nome = s.nome.trim(),
                categoria = s.categoria.trim(),
                quantidade = s.quantidade.toInt(),
                minima = s.minima.toInt(),
                custo = s.custo.replace(',', '.').toDouble(),
            ).fold(
                onSuccess = { _estado.update { it.copy(salvando = false, concluido = ConclusaoForm.SALVO) } },
                // mantém o que foi digitado
                onFailure = { _estado.update { it.copy(salvando = false, mensagem = MensagemForm.ERRO_SALVAR) } },
            )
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
        fornecedorIds = p.fornecedorIds,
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

    fun onFotoEscolhida(uri: String) = _estado.update { it.copy(fotoNova = uri, erroFoto = null) }

    // ── Nova categoria ──
    fun onNovaCategoriaChange(texto: String?) = _estado.update { it.copy(novaCategoria = texto) }

    // Cria a categoria, ou escolhe a que já existe com o mesmo nome.
    fun confirmarNovaCategoria() {
        val atual = loja ?: return
        val nome = _estado.value.novaCategoria?.trim().orEmpty()
        if (nome.isEmpty()) return
        viewModelScope.launch {
            repo.excluir(id).fold(
                onSuccess = { _estado.update { it.copy(salvando = false, concluido = ConclusaoForm.EXCLUIDO) } },
                onFailure = { _estado.update { it.copy(salvando = false, mensagem = MensagemForm.ERRO_EXCLUIR) } },
            )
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
            fornecedorIds = campos.fornecedorIds,
            // Linhas incompletas são ignoradas.
            atributos = campos.atributos
                .filter { it.first.isNotBlank() && it.second.isNotBlank() }
                .associate { it.first.trim() to it.second.trim() },
        )
        if (s.salvando) return
        _estado.update { it.copy(salvando = true) }
        viewModelScope.launch {
            // A foto vai primeiro: se não puder ser guardada, nada é salvo e a pessoa vê o aviso.
            val foto = s.fotoNova?.let { fotos.guardarEEnviar(atual.lojaId, produto.id, it) }
            if (foto is Resultado.Falha) {
                _estado.update { it.copy(salvando = false, erroFoto = R.string.produto_erro_foto) }
                return@launch
            }
            val custoMudou = s.original != null && s.original.precoCustoCentavos != produto.precoCustoCentavos
            produtos.salvar(atual.lojaId, autor, produto, novo, custoMudou)
            val inicial = campos.quantidadeInicial.toIntOrNull() ?: 0
            if (novo && inicial > 0) {
                val pedido = PedidoMovimento(produto, TipoMovimento.ENTRADA, inicial, ID_LOCAL_PADRAO)
                aplicarMovimento(atual.lojaId, autor, pedido)
            }
            _estado.update { it.copy(concluido = true) }
        }
    }

    private fun validarInteiro(texto: String): ErroCampo? {
        if (texto.isBlank()) return ErroCampo.VAZIO
        val valor = texto.toIntOrNull()
        return if (valor == null || valor < 0) ErroCampo.QUANTIDADE_INVALIDA else null
    }

    private fun apenasDigitos(texto: String): String = texto.filter { it in '0'..'9' }

    /** Aceita dígitos e um único separador (vírgula ou ponto). */
    private fun filtrarDecimal(texto: String): String {
        var viuSeparador = false
        return buildString {
            for (c in texto) {
                if (c in '0'..'9') {
                    append(c)
                } else if ((c == ',' || c == '.') && !viuSeparador) {
                    viuSeparador = true
                    append(c)
                }
            }
        }
    }
}
