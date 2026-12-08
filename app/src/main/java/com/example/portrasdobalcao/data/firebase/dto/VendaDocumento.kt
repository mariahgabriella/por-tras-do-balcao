package com.example.portrasdobalcao.data.firebase.dto

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.ItemVenda
import com.example.portrasdobalcao.domain.model.Venda
import com.google.firebase.firestore.DocumentSnapshot

/*
 * O que faz: lê um documento de "vendas".
 * Por que existe: o mapeamento é manual, para o R8 não renomear campos.
 * O que quebra se sumir: vendas e relatórios não são lidos.
 */
fun DocumentSnapshot.paraVenda(): Venda {
    val itens = (get("itens") as? List<*>).orEmpty().mapNotNull { item ->
        val mapa = item as? Map<*, *> ?: return@mapNotNull null
        ItemVenda(
            produtoId = mapa["produtoId"] as? String ?: return@mapNotNull null,
            nome = mapa["nome"] as? String ?: "",
            quantidade = (mapa["quantidade"] as? Number)?.toInt() ?: 0,
            precoUnitarioCentavos = (mapa["precoUnitarioCentavos"] as? Number)?.toLong() ?: 0,
            custoUnitarioCentavos = (mapa["custoUnitarioCentavos"] as? Number)?.toLong() ?: 0,
        )
    }
    // Venda feita agora ainda não tem a hora do servidor: usa a estimativa.
    val estimativa = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    return Venda(
        id = id,
        itens = itens,
        totalCentavos = getLong("totalCentavos") ?: 0,
        custoTotalCentavos = getLong("custoTotalCentavos") ?: 0,
        uid = getString("uid").orEmpty(),
        criadoEm = getTimestamp("criadoEm", estimativa)?.toDate()?.time ?: 0,
    )
}
