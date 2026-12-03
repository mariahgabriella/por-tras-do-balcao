package com.example.portrasdobalcao.ui.features.produto

import androidx.annotation.StringRes
import com.example.portrasdobalcao.domain.model.Categoria
import com.example.portrasdobalcao.domain.model.Fornecedor
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.Unidade
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.usecase.CampoProduto

/*
 * O que faz: guarda tudo o que o formulário de produto mostra.
 * Por que existe: o estado fica no ViewModel e sobrevive à rotação.
 * O que quebra se sumir: o formulário não tem o que desenhar.
 */

// Os textos digitados, como estão na tela.
data class CamposProduto(
    val nome: String = "",
    val sku: String = "",
    val codigoBarras: String = "",
    val categoriaId: String = "",
    val unidade: Unidade = Unidade.UN,
    val custo: String = "",
    val venda: String = "",
    val minima: String = "",
    val quantidadeInicial: String = "",
    val fornecedorIds: List<String> = emptyList(),
    // Pares atributo e valor, usados só nas variações.
    val atributos: List<Pair<String, String>> = emptyList(),
)

data class ProdutoFormUiState(
    val editando: Boolean = false,
    val carregando: Boolean = false,
    val erroCarregar: Boolean = false,
    val papel: Papel = Papel.FUNCIONARIO,
    val campos: CamposProduto = CamposProduto(),
    // O produto como está salvo; null quando é novo.
    val original: Produto? = null,
    // Endereço da foto escolhida e ainda não salva.
    val fotoNova: String? = null,
    // Aviso quando a foto escolhida não pôde ser guardada no aparelho.
    @StringRes val erroFoto: Int? = null,
    // Foto salva no aparelho que ainda não subiu.
    val fotoPendente: String? = null,
    val categorias: List<Categoria> = emptyList(),
    val fornecedores: List<Fornecedor> = emptyList(),
    // Produto que agrupa este, quando é uma variação.
    val paiId: String? = null,
    // Usados para conferir SKU e código repetidos.
    val ativos: List<Produto> = emptyList(),
    // Mensagem de cada campo com problema.
    val erros: Map<CampoProduto, Int> = emptyMap(),
    // Texto da nova categoria; null quando o diálogo está fechado.
    val novaCategoria: String? = null,
    val confirmandoArquivar: Boolean = false,
    val salvando: Boolean = false,
    val concluido: Boolean = false,
) {
    // Funcionário só consulta: o formulário vira a tela de detalhe.
    val podeEditar: Boolean get() = papel.podeGerirCatalogo()

    val variacoes: List<Produto>
        get() = ativos.filter { original != null && it.produtoPaiId == original.id }

    val ehPai: Boolean get() = variacoes.isNotEmpty()

    // A mais nova primeiro: escolhida agora, esperando envio ou já na nuvem.
    val fotoMostrada: String? get() = fotoNova ?: fotoPendente ?: original?.fotoUrl
}
