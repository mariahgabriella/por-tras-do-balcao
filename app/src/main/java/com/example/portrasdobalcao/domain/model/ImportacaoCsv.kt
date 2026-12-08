package com.example.portrasdobalcao.domain.model
import androidx.compose.material.icons.automirrored.outlined.List

/*
 * O que faz: descreve o que foi lido de uma planilha de produtos.
 * Por que existe: a prévia mostra tudo antes de qualquer gravação.
 * O que quebra se sumir: a importação não tem o que mostrar nem gravar.
 */

// Uma linha válida. Campo nulo ou vazio quer dizer "não veio no arquivo".
data class LinhaImportada(
    val linha: Int,
    val nome: String,
    val sku: String,
    val codigoBarras: String,
    val categoria: String,
    val unidade: Unidade?,
    val precoCustoCentavos: Long,
    val precoVendaCentavos: Long?,
    val quantidade: Int,
    val quantidadeMinima: Int?,
)

enum class MotivoErro {
    NOME_VAZIO, CUSTO_INVALIDO, PRECO_INVALIDO, UNIDADE_DESCONHECIDA,
    QUANTIDADE_INVALIDA, MINIMO_INVALIDO, CODIGO_REPETIDO, SKU_REPETIDO,
}

data class LinhaComErro(val linha: Int, val motivo: MotivoErro)

// Problemas que impedem ler o arquivo inteiro.
enum class ProblemaArquivo { ILEGIVEL, NAO_UTF8, SEM_COLUNAS, GRANDE_DEMAIS, VAZIO }

sealed interface LeituraCsv {
    data class Lido(val validas: List<LinhaImportada>, val erros: List<LinhaComErro>) : LeituraCsv
    data class Recusado(val problema: ProblemaArquivo) : LeituraCsv
}
