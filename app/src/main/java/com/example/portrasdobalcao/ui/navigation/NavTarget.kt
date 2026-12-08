package com.example.portrasdobalcao.ui.navigation

sealed class NavTarget(val route: String) {
    data object Splash : NavTarget("splash")
    data object Login : NavTarget("login")
    data object SemLoja : NavTarget("sem_loja")
    data object Equipe : NavTarget("equipe")
    data object Categorias : NavTarget("categorias")
    data object Locais : NavTarget("locais")
    data object Compras : NavTarget("compras")
    data object Reposicao : NavTarget("reposicao")
    data object Recebimento : NavTarget("receber/{id}") {
        const val ARG_ID = "id"
        fun criarRota(pedidoId: String) = "receber/$pedidoId"
    }
    data object Pedido : NavTarget("pedido?id={id}&fornecedor={fornecedor}") {
        const val ARG_ID = "id"
        const val ARG_FORNECEDOR = "fornecedor"
        fun abrir(id: String) = "pedido?id=$id"
        fun novo(fornecedorId: String) = "pedido?fornecedor=$fornecedorId"
    }
    data object HistoricoCusto : NavTarget("custo/{id}") {
        const val ARG_ID = "id"
        fun criarRota(produtoId: String) = "custo/$produtoId"
    }
    data object Fornecedores : NavTarget("fornecedores")
    data object Inventarios : NavTarget("inventarios")
    data object Contagem : NavTarget("inventario/{id}") {
        const val ARG_ID = "id"
        fun criarRota(id: String) = "inventario/$id"
    }
    data object Movimentacoes : NavTarget("movimentacoes?produto={produto}") {
        const val ARG_PRODUTO = "produto"
        fun criarRota(produtoId: String? = null) =
            if (produtoId == null) "movimentacoes" else "movimentacoes?produto=$produtoId"
    }
    data object Principal : NavTarget("principal")
    data object ProdutoNovo : NavTarget("produto_novo?pai={pai}") {
        const val ARG_PAI = "pai"
        fun criarRota(paiId: String? = null) = if (paiId == null) "produto_novo" else "produto_novo?pai=$paiId"
    }
    data object ProdutoEditar : NavTarget("produto/{id}") {
        const val ARG_ID = "id"
        fun criarRota(id: String) = "produto/$id"
    }
    data object ProdutoDetalhe : NavTarget("produto_detalhe/{id}") {
        const val ARG_ID = "id"
        fun criarRota(id: String) = "produto_detalhe/$id"
    }
    data object Relatorio : NavTarget("relatorio")
    data object Estoque : NavTarget("estoque")
    // Só para abrir de fora: leva à aba Estoque com o filtro ligado.
    data object EstoqueBaixo : NavTarget("estoque_baixo")
    data object Vender : NavTarget("vender")
    data object ImportarCsv : NavTarget("importar_csv")
    data object Exportar : NavTarget("exportar")
    data object CurvaAbc : NavTarget("curva_abc")
    data object Giro : NavTarget("giro")
    data object Parados : NavTarget("parados")
    data object HistoricoVendas : NavTarget("vendas")
    data object Perfil : NavTarget("perfil")
    data object About : NavTarget("about")

    companion object {
        /** Chave usada pela tela de produto para avisar a lista ("salvo" / "excluido"). */
        const val CHAVE_MENSAGEM = "mensagem_produto"

        // Produto ocultado: a lista mostra "ocultado" com Desfazer.
        const val CHAVE_ARQUIVADO_ID = "produto_arquivado_id"
        const val CHAVE_ARQUIVADO_NOME = "produto_arquivado_nome"
    }
}
