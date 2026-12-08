package com.example.portrasdobalcao.data.firebase.dto

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.Unidade
import com.example.portrasdobalcao.util.normalizar
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue

/*
 * O que faz: converte o documento do Firestore em Produto e o Produto em campos do documento.
 * Por que existe: o mapeamento é manual para a minificação não renomear campos.
 * O que quebra se sumir: nenhum produto é lido nem gravado.
 */

// Lê um documento; devolve null se ele não existir.
fun DocumentSnapshot.paraProduto(): Produto? {
    if (!exists()) return null
    return Produto(
        id = id,
        nome = getString("nome").orEmpty(),
        sku = getString("sku").orEmpty(),
        codigoBarras = getString("codigoBarras").orEmpty(),
        categoriaId = getString("categoriaId").orEmpty(),
        unidade = Unidade.de(getString("unidade")),
        precoCustoCentavos = getLong("precoCustoCentavos") ?: 0,
        precoVendaCentavos = getLong("precoVendaCentavos"),
        quantidadeMinima = getLong("quantidadeMinima")?.toInt() ?: 0,
        quantidadeTotal = getLong("quantidadeTotal")?.toInt() ?: 0,
        estoquePorLocal = mapaDeInteiros("estoquePorLocal"),
        fornecedorIds = (get("fornecedorIds") as? List<*>)?.filterIsInstance<String>().orEmpty(),
        fotoPath = getString("fotoPath"),
        fotoUrl = getString("fotoUrl"),
        produtoPaiId = getString("produtoPaiId"),
        atributos = mapaDeTextos("atributos"),
        ativo = getBoolean("ativo") ?: true,
        // Sem a estimativa, uma alteração feita offline viria sem data.
        atualizadoEm = getTimestamp("atualizadoEm", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()?.time ?: 0,
        criadoEm = getTimestamp("criadoEm", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()?.time ?: 0,
    )
}

// Campos que o cadastro pode mudar. Quantidades e foto ficam de fora de propósito.
fun Produto.camposDeCadastro(autor: Autor): Map<String, Any?> = mapOf(
    "nome" to nome,
    "nomeBusca" to normalizar(nome),
    "sku" to sku,
    "codigoBarras" to codigoBarras,
    "categoriaId" to categoriaId,
    "unidade" to unidade.name,
    "precoCustoCentavos" to precoCustoCentavos,
    "precoVendaCentavos" to precoVendaCentavos,
    "quantidadeMinima" to quantidadeMinima,
    "produtoPaiId" to produtoPaiId,
    "atributos" to atributos,
    "fornecedorIds" to fornecedorIds,
    "atualizadoEm" to FieldValue.serverTimestamp(),
    "atualizadoPor" to autor.uid,
)

// Só os campos do cadastro que mudaram em relação ao que a tela abriu.
// Por que: gravar tudo faria quem salva por último desfazer a mudança de outra pessoa em outro campo.
fun Produto.camposAlterados(original: Produto, autor: Autor): Map<String, Any?> {
    val alterados = mutableMapOf<String, Any?>()
    if (nome != original.nome) {
        alterados["nome"] = nome
        alterados["nomeBusca"] = normalizar(nome)
    }
    if (sku != original.sku) alterados["sku"] = sku
    if (codigoBarras != original.codigoBarras) alterados["codigoBarras"] = codigoBarras
    if (categoriaId != original.categoriaId) alterados["categoriaId"] = categoriaId
    if (unidade != original.unidade) alterados["unidade"] = unidade.name
    if (precoCustoCentavos != original.precoCustoCentavos) alterados["precoCustoCentavos"] = precoCustoCentavos
    if (precoVendaCentavos != original.precoVendaCentavos) alterados["precoVendaCentavos"] = precoVendaCentavos
    if (quantidadeMinima != original.quantidadeMinima) alterados["quantidadeMinima"] = quantidadeMinima
    if (produtoPaiId != original.produtoPaiId) alterados["produtoPaiId"] = produtoPaiId
    if (atributos != original.atributos) alterados["atributos"] = atributos
    if (fornecedorIds != original.fornecedorIds) alterados["fornecedorIds"] = fornecedorIds
    alterados["atualizadoEm"] = FieldValue.serverTimestamp()
    alterados["atualizadoPor"] = autor.uid
    return alterados
}

// Documento completo de um produto novo, que nasce sem estoque.
fun Produto.documentoNovo(autor: Autor): Map<String, Any?> = camposDeCadastro(autor) + mapOf(
    "quantidadeTotal" to 0,
    "estoquePorLocal" to emptyMap<String, Int>(),
    "fotoPath" to null,
    "ativo" to true,
    "criadoEm" to FieldValue.serverTimestamp(),
)

// Lê um mapa texto -> número.
private fun DocumentSnapshot.mapaDeInteiros(campo: String): Map<String, Int> =
    (get(campo) as? Map<*, *>).orEmpty().entries.mapNotNull { (chave, valor) ->
        if (chave is String && valor is Number) chave to valor.toInt() else null
    }.toMap()

// Lê um mapa texto -> texto.
private fun DocumentSnapshot.mapaDeTextos(campo: String): Map<String, String> =
    (get(campo) as? Map<*, *>).orEmpty().entries.mapNotNull { (chave, valor) ->
        if (chave is String && valor is String) chave to valor else null
    }.toMap()
