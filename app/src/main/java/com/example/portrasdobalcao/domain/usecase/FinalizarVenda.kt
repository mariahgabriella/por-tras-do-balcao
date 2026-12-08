package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.ITENS_MAXIMOS_POR_VENDA
import com.example.portrasdobalcao.domain.model.ItemVenda
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.example.portrasdobalcao.domain.model.Venda
import com.example.portrasdobalcao.domain.repository.VendaRepository

// Um item do carrinho já convertido em números.
data class ItemParaVender(
    val produto: Produto,
    val quantidade: Int,
    val precoUnitarioCentavos: Long?,
)

/*
 * O que faz: valida o carrinho, congela os custos e grava a venda.
 * Por que existe: venda e baixa de estoque precisam acontecer juntas.
 * O que quebra se sumir: não há como concluir uma venda.
 */
class FinalizarVenda(
    private val aplicarMovimento: AplicarMovimento,
    private val repositorio: VendaRepository,
) {
    operator fun invoke(
        lojaId: String,
        autor: Autor,
        localId: String,
        itens: List<ItemParaVender>,
        podeEditarPreco: Boolean,
    ): Resultado<Unit> {
        if (itens.isEmpty()) return recusar(R.string.venda_carrinho_vazio)
        if (itens.size > ITENS_MAXIMOS_POR_VENDA) return recusar(R.string.venda_erro_limite)

        val id = repositorio.novoId(lojaId)
        val vendidos = mutableListOf<ItemVenda>()
        val movimentos = itens.map { item ->
            val cadastrado = item.produto.precoVendaCentavos
            // Quem não edita preço vende sempre pelo cadastrado.
            val preco = if (podeEditarPreco) item.precoUnitarioCentavos else cadastrado
            if (preco == null) return recusar(R.string.venda_erro_preco)
            val custo = item.produto.precoCustoCentavos
            val pedido = PedidoMovimento(
                produto = item.produto,
                tipo = TipoMovimento.VENDA,
                quantidade = item.quantidade,
                localId = localId,
                custoUnitarioCentavos = custo,
                precoUnitarioCentavos = preco,
                vendaId = id,
            )
            val movimento = when (val preparado = aplicarMovimento.preparar(pedido)) {
                is Resultado.Sucesso -> preparado.valor
                is Resultado.Falha -> return preparado
            }
            vendidos += ItemVenda(item.produto.id, item.produto.nome, item.quantidade, preco, custo)
            movimento
        }
        repositorio.finalizar(lojaId, autor, Venda(id = id, itens = vendidos), movimentos)
        return Resultado.Sucesso(Unit)
    }

    private fun recusar(mensagem: Int) = Resultado.Falha(ErroApp.Validacao(mensagem))
}
