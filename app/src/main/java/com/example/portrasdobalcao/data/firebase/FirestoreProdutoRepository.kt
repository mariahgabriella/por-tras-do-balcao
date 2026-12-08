package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.ProdutoAtualizadoImportado
import com.example.portrasdobalcao.domain.model.ProdutoNovoImportado
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.DocumentSnapshot
import com.example.portrasdobalcao.domain.model.RegistroCusto
import com.example.portrasdobalcao.data.firebase.dto.camposAlterados
import com.example.portrasdobalcao.data.firebase.dto.camposDeCadastro
import com.example.portrasdobalcao.data.firebase.dto.documentoNovo
import com.example.portrasdobalcao.data.firebase.dto.paraProduto
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

/*
 * O que faz: lê e grava produtos no Firestore.
 * Por que existe: o Firestore é a única fonte de verdade, com cache offline.
 * O que quebra se sumir: o catálogo para de funcionar.
 */
class FirestoreProdutoRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : ProdutoRepository {

    private fun produtos(lojaId: String) =
        firestore.collection("lojas").document(lojaId).collection("produtos")

    // Um listener só para a lista; a busca e os filtros são feitos em memória.
    private fun porSituacao(lojaId: String, ativo: Boolean): Flow<List<Produto>> =
        produtos(lojaId).whereEqualTo("ativo", ativo).comoFlow()
            .map { consulta -> consulta.documents.mapNotNull { it.paraProduto() } }

    override fun observarAtivos(lojaId: String) = porSituacao(lojaId, ativo = true)

    override fun observarArquivados(lojaId: String) = porSituacao(lojaId, ativo = false)

    override fun observar(lojaId: String, id: String): Flow<Produto?> =
        produtos(lojaId).document(id).comoFlow().map { it.paraProduto() }

    override fun novoId(lojaId: String): String = produtos(lojaId).document().id

    override suspend fun salvar(
        lojaId: String,
        autor: Autor,
        produto: Produto,
        novo: Boolean,
        custoMudou: Boolean,
        original: Produto?,
    ): Resultado<Unit> {
        val referencia = produtos(lojaId).document(produto.id)
        val lote = firestore.batch()
        if (novo) {
            lote.set(referencia, produto.documentoNovo(autor))
        } else {
            // Sem o original (não deveria ocorrer), grava o cadastro inteiro.
            lote.update(
                referencia,
                original?.let { produto.camposAlterados(it, autor) } ?: produto.camposDeCadastro(autor),
            )
        }
        if (custoMudou) lote.adicionarHistoricoCusto(referencia, autor, produto.precoCustoCentavos)
        lote.enviar(erros)
        return Resultado.Sucesso(Unit)
    }

    override suspend fun arquivar(lojaId: String, autor: Autor, id: String) =
        mudarSituacao(lojaId, autor, id, ativo = false)

    override suspend fun restaurar(lojaId: String, autor: Autor, id: String) =
        mudarSituacao(lojaId, autor, id, ativo = true)

    override fun definirQuantidadeMinima(lojaId: String, produtoId: String, minima: Int) {
        firestore.batch()
            .update(
                produtos(lojaId).document(produtoId),
                mapOf("quantidadeMinima" to minima, "atualizadoEm" to FieldValue.serverTimestamp()),
            )
            .enviar(erros)
    }

    override fun gravarImportados(
        lojaId: String,
        autor: Autor,
        novos: List<ProdutoNovoImportado>,
        atualizados: List<ProdutoAtualizadoImportado>,
    ) {
        val lote = firestore.batch()
        val loja = firestore.collection("lojas").document(lojaId)
        novos.forEach { novo ->
            // O produto já nasce com a quantidade: um set só, em vez de set e update no mesmo documento,
            // que as regras do Firestore avaliariam contra um documento que ainda não existe.
            val entrada = novo.entrada
            val documento = novo.produto.documentoNovo(autor) + if (entrada == null) {
                emptyMap()
            } else {
                mapOf("quantidadeTotal" to entrada.delta, "estoquePorLocal" to entrada.deltasPorLocal)
            }
            lote.set(produtos(lojaId).document(novo.produto.id), documento)
            entrada?.let { lote.registrarMovimento(loja, autor, it) }
        }
        atualizados.forEach { atualizado ->
            val produto = atualizado.produto
            val referencia = produtos(lojaId).document(produto.id)
            lote.update(referencia, produto.camposDeCadastro(autor))
            if (atualizado.custoMudou) {
                lote.adicionarHistoricoCusto(referencia, autor, produto.precoCustoCentavos)
            }
        }
        lote.enviar(erros)
    }

    // Chamado pelo envio da foto, depois que o arquivo subiu.
    fun gravarFoto(lojaId: String, produtoId: String, uid: String, caminho: String, link: String) {
        firestore.batch()
            .update(
                produtos(lojaId).document(produtoId),
                mapOf(
                    "fotoPath" to caminho,
                    "fotoUrl" to link,
                    "atualizadoEm" to FieldValue.serverTimestamp(),
                    "atualizadoPor" to uid,
                ),
            )
            .enviar(erros)
    }

    // Nada é apagado: só o campo "ativo" muda.
    private fun mudarSituacao(lojaId: String, autor: Autor, id: String, ativo: Boolean): Resultado<Unit> {
        firestore.batch()
            .update(
                produtos(lojaId).document(id),
                mapOf(
                    "ativo" to ativo,
                    "atualizadoEm" to FieldValue.serverTimestamp(),
                    "atualizadoPor" to autor.uid,
                ),
            )
            .enviar(erros)
        return Resultado.Sucesso(Unit)
    }

    override suspend fun buscarAtivos(lojaId: String): Resultado<List<Produto>> = try {
        // Usa o servidor e, sem internet, o cache.
        val consulta = produtos(lojaId).whereEqualTo("ativo", true).get().await()
        Resultado.Sucesso(consulta.documents.mapNotNull { it.paraProduto() })
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(MapeadorErro.de(e))
    }

    override fun observarHistoricoCusto(lojaId: String, produtoId: String): Flow<List<RegistroCusto>> =
        produtos(lojaId).document(produtoId).collection("historicoCusto")
            .orderBy("criadoEm", Query.Direction.DESCENDING)
            .comoFlow()
            .map { consulta ->
                consulta.documents.map {
                    val estimativa = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    RegistroCusto(
                        id = it.id,
                        custoCentavos = it.getLong("precoCustoCentavos") ?: 0,
                        uid = it.getString("uid").orEmpty(),
                        criadoEm = it.getTimestamp("criadoEm", estimativa)?.toDate()?.time ?: 0,
                    )
                }
            }
}
