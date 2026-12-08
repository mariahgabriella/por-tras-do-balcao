package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.google.firebase.firestore.DocumentSnapshot
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Movimento
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.portrasdobalcao.data.firebase.dto.paraRegistroMovimento
import com.example.portrasdobalcao.domain.model.FiltroMovimentos
import com.example.portrasdobalcao.domain.model.PaginaMovimentos
import com.example.portrasdobalcao.domain.model.RegistroMovimento
import com.example.portrasdobalcao.domain.model.TipoMovimento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow

private const val POR_PAGINA = 50L

/*
 * O que faz: grava movimentos no Firestore.
 * Por que existe: implementa o repositório usado pelo AplicarMovimento.
 * O que quebra se sumir: o estoque não muda.
 */
class FirestoreMovimentoRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : MovimentoRepository {

    private fun loja(lojaId: String) = firestore.collection("lojas").document(lojaId)

    override suspend fun aplicar(lojaId: String, autor: Autor, movimentos: List<Movimento>): Resultado<Unit> {
        val lote = firestore.batch()
        movimentos.forEach { lote.adicionarMovimento(loja(lojaId), autor, it) }
        lote.enviar(erros)
        return Resultado.Sucesso(Unit)
    }

    // Leitura única: usa o servidor e, sem internet, o cache.
    override suspend fun buscarPagina(
        lojaId: String,
        filtro: FiltroMovimentos,
        depoisDe: Any?,
    ): Resultado<PaginaMovimentos> = try {
        var consulta: Query = loja(lojaId).collection("movimentacoes")
        // Só há índice para um destes dois filtros por vez; com os dois, o tipo é filtrado no aparelho.
        val tipoNoServidor = filtro.tipo.takeIf { filtro.produtoId == null }
        filtro.produtoId?.let { consulta = consulta.whereEqualTo("produtoId", it) }
        tipoNoServidor?.let { consulta = consulta.whereEqualTo("tipo", it.name) }
        filtro.periodo.inicio?.let { consulta = consulta.whereGreaterThanOrEqualTo("criadoEm", Date(it)) }
        filtro.periodo.fim?.let { consulta = consulta.whereLessThan("criadoEm", Date(it)) }
        consulta = consulta.orderBy("criadoEm", Query.Direction.DESCENDING)
        (depoisDe as? DocumentSnapshot)?.let { consulta = consulta.startAfter(it) }

        val documentos = consulta.limit(POR_PAGINA).get().await().documents
        val itens = documentos
            .mapNotNull { it.paraRegistroMovimento() }
            .filter { filtro.tipo == null || it.tipo == filtro.tipo }
        // Página cheia significa que pode haver mais.
        val proxima = documentos.lastOrNull().takeIf { documentos.size.toLong() == POR_PAGINA }
        Resultado.Sucesso(PaginaMovimentos(itens, proxima))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(MapeadorErro.de(e))
    }

    override fun observarDesde(
        lojaId: String,
        inicio: Long,
        tipos: List<TipoMovimento>,
    ): Flow<List<RegistroMovimento>> {
        var consulta: Query = loja(lojaId).collection("movimentacoes")
        if (tipos.isNotEmpty()) consulta = consulta.whereIn("tipo", tipos.map { it.name })
        return consulta
            .whereGreaterThanOrEqualTo("criadoEm", Date(inicio))
            // A mesma ordem do índice "tipo + criadoEm".
            .orderBy("criadoEm", Query.Direction.DESCENDING)
            .comoFlow()
            .map { lidos -> lidos.documents.mapNotNull { it.paraRegistroMovimento() } }
    }
}
