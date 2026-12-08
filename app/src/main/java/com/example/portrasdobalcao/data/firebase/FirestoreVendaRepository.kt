package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.model.Venda
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.portrasdobalcao.data.firebase.dto.paraVenda
import com.example.portrasdobalcao.domain.model.Periodo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import kotlinx.coroutines.flow.MutableSharedFlow

/*
 * O que faz: grava vendas no Firestore.
 * Por que existe: implementa o repositório de vendas.
 * O que quebra se sumir: as vendas não são salvas.
 */
class FirestoreVendaRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : VendaRepository {

    private fun loja(lojaId: String) = firestore.collection("lojas").document(lojaId)

    private fun vendas(lojaId: String) = loja(lojaId).collection("vendas")

    override fun novoId(lojaId: String): String = vendas(lojaId).document().id

    // No máximo 100 itens: 2 escritas por item mais a venda, abaixo de 500.
    override fun finalizar(lojaId: String, autor: Autor, venda: Venda, movimentos: List<Movimento>) {
        val lote = firestore.batch()
        lote.set(
            vendas(lojaId).document(venda.id),
            mapOf(
                "itens" to venda.itens.map {
                    mapOf(
                        "produtoId" to it.produtoId,
                        "nome" to it.nome,
                        "quantidade" to it.quantidade,
                        "precoUnitarioCentavos" to it.precoUnitarioCentavos,
                        "custoUnitarioCentavos" to it.custoUnitarioCentavos,
                    )
                },
                "totalCentavos" to venda.totalCentavos,
                "custoTotalCentavos" to venda.custoTotalCentavos,
                "uid" to autor.uid,
                "criadoEm" to FieldValue.serverTimestamp(),
            ),
        )
        movimentos.forEach { lote.adicionarMovimento(loja(lojaId), autor, it) }
        // Offline a venda já aparece; se o servidor recusar depois, a pessoa precisa saber que ela não valeu.
        lote.enviar(erros, R.string.venda_recusada)
    }

    override fun observarRecentes(lojaId: String, limite: Int): Flow<List<Venda>> =
        vendas(lojaId)
            .orderBy("criadoEm", Query.Direction.DESCENDING)
            .limit(limite.toLong())
            .comoFlow()
            .map { consulta -> consulta.documents.map { it.paraVenda() } }

    override fun observarDoPeriodo(lojaId: String, periodo: Periodo): Flow<List<Venda>> {
        var consulta: Query = vendas(lojaId)
        periodo.inicio?.let { consulta = consulta.whereGreaterThanOrEqualTo("criadoEm", Date(it)) }
        periodo.fim?.let { consulta = consulta.whereLessThan("criadoEm", Date(it)) }
        return consulta.comoFlow().map { lidas -> lidas.documents.map { it.paraVenda() } }
    }
}
