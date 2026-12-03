package com.example.portrasdobalcao.ui.navigation

sealed class NavTarget(val route: String) {
    data object Splash : NavTarget("splash")
    data object Login : NavTarget("login")
    data object SemLoja : NavTarget("sem_loja")
    data object Equipe : NavTarget("equipe")
    data object Categorias : NavTarget("categorias")
    data object Principal : NavTarget("principal")
    data object ProdutoNovo : NavTarget("produto_novo?pai={pai}") {
        const val ARG_PAI = "pai"
        fun criarRota(paiId: String? = null) = if (paiId == null) "produto_novo" else "produto_novo?pai=$paiId"
    }
    data object ProdutoEditar : NavTarget("produto/{id}") {
        const val ARG_ID = "id"
        fun criarRota(id: String) = "produto/$id"
    }
    data object Relatorio : NavTarget("relatorio")
    data object Estoque : NavTarget("estoque")
    data object Perfil : NavTarget("perfil")
    data object About : NavTarget("about")

    companion object {
        /** Chave usada pela tela de produto para avisar a lista ("salvo" / "excluido"). */
        const val CHAVE_MENSAGEM = "mensagem_produto"
    }
}
