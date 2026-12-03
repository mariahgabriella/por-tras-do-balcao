package com.example.portrasdobalcao.data.firebase.dto

import com.example.portrasdobalcao.domain.model.RegistroMovimento
import com.example.portrasdobalcao.domain.model.TipoMovimento
import com.google.firebase.firestore.DocumentSnapshot

/*
 * O que faz: lê um documento de "movimentacoes".
 * Por que existe: o mapeamento é manual, para o R8 não renomear campos.
 * O que quebra se sumir: o histórico não é lido.
 */
fun DocumentSnapshot.paraRegistroMovimento(): RegistroMovimento? {
    val tipo = TipoMovimento.entries.firstOrNull { it.name == getString("tipo") } ?: return null
    // Escrita feita agora ainda não tem a hora do servidor: usa a estimativa.
    val estimativa = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    return RegistroMovimento(
        id = id,
        produtoId = getString("produtoId").orEmpty(),
        produtoNome = getString("produtoNome").orEmpty(),
        tipo = tipo,
        delta = getLong("delta")?.toInt() ?: 0,
        quantidade = getLong("quantidade")?.toInt() ?: 0,
        localOrigemId = getString("localOrigemId"),
        localDestinoId = getString("localDestinoId"),
        lote = getString("lote"),
        validade = getTimestamp("validade")?.toDate()?.time,
        usuarioNome = getString("usuarioNome").orEmpty(),
        pedidoId = getString("pedidoId"),
        criadoEm = getTimestamp("criadoEm", estimativa)?.toDate()?.time ?: 0,
    )
}
