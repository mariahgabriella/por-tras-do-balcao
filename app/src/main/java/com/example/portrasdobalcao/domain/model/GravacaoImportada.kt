package com.example.portrasdobalcao.domain.model

/*
 * O que faz: descreve o que a importação de CSV vai gravar.
 * Por que existe: produto novo e atualização são gravados de jeitos diferentes.
 * O que quebra se sumir: a importação não tem o que enviar ao banco.
 */

// Produto novo; a entrada é o estoque inicial, quando veio quantidade.
data class ProdutoNovoImportado(val produto: Produto, val entrada: Movimento?)

// Cadastro de um produto que já existe. A quantidade não muda.
data class ProdutoAtualizadoImportado(val produto: Produto, val custoMudou: Boolean)

enum class ModoImportacao { SO_NOVOS, NOVOS_E_ATUALIZAR }

data class ResumoImportacao(val criados: Int, val atualizados: Int)
