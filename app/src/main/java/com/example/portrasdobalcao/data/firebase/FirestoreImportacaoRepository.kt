package com.example.portrasdobalcao.data.firebase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.domain.model.ProdutoImportado
import com.example.portrasdobalcao.domain.repository.ImportacaoRepository
import com.example.portrasdobalcao.util.normalizar
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

private const val CATEGORIAS_POR_LOTE = 400

/*
 * O que faz: grava na nuvem os dados vindos da v1.0.
 * Por que existe: é a parte da importação que conhece o Firestore.
 * O que quebra se sumir: a importação não tem onde gravar.
 */
class FirestoreImportacaoRepository(
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
) : ImportacaoRepository {

    private fun loja(lojaId: String) = firestore.collection("lojas").document(lojaId)

    // A leitura usa o servidor e, sem internet, o cache.
    override suspend fun idsDeProdutos(lojaId: String): Resultado<Set<String>> = ler {
        loja(lojaId).collection("produtos").get().await().documents.map { it.id }.toSet()
    }

    override suspend fun categorias(lojaId: String): Resultado<Map<String, String>> = ler {
        loja(lojaId).collection("categorias").get().await().documents
            .associate { it.getString("nomeNormalizado").orEmpty() to it.id }
    }

    override fun criarCategorias(lojaId: String, nomes: List<String>): Map<String, String> {
        val criadas = mutableMapOf<String, String>()
        nomes.chunked(CATEGORIAS_POR_LOTE).forEach { grupo ->
            val lote = firestore.batch()
            grupo.forEach { nome ->
                val referencia = loja(lojaId).collection("categorias").document()
                lote.set(referencia, mapOf("nome" to nome, "nomeNormalizado" to normalizar(nome)))
                criadas[normalizar(nome)] = referencia.id
            }
            lote.enviar(erros)
        }
        return criadas
    }

    override fun gravarProdutos(lojaId: String, autor: Autor, produtos: List<ProdutoImportado>) {
        val lote = firestore.batch()
        produtos.forEach { p ->
            val referencia = loja(lojaId).collection("produtos").document(p.id)
            lote.set(
                referencia,
                mapOf(
                    "nome" to p.nome,
                    "nomeBusca" to normalizar(p.nome),
                    "sku" to "",
                    "codigoBarras" to "",
                    "categoriaId" to p.categoriaId,
                    "unidade" to "UN",
                    "precoCustoCentavos" to p.precoCustoCentavos,
                    "precoVendaCentavos" to null,
                    "quantidadeMinima" to p.quantidadeMinima,
                    "quantidadeTotal" to p.quantidade,
                    "estoquePorLocal" to mapOf(ID_LOCAL_PADRAO to p.quantidade),
                    "fornecedorIds" to emptyList<String>(),
                    "fotoPath" to null,
                    "produtoPaiId" to null,
                    "atributos" to emptyMap<String, String>(),
                    "ativo" to true,
                    "criadoEm" to FieldValue.serverTimestamp(),
                    "atualizadoEm" to FieldValue.serverTimestamp(),
                    "atualizadoPor" to autor.uid,
                ),
            )
            // O saldo inicial entra no histórico, para a soma dos movimentos bater com o estoque.
            if (p.quantidade > 0) {
                lote.set(
                    loja(lojaId).collection("movimentacoes").document(p.id),
                    mapOf(
                        "produtoId" to p.id,
                        "produtoNome" to p.nome,
                        "tipo" to "AJUSTE",
                        "delta" to p.quantidade,
                        "quantidade" to p.quantidade,
                        "localDestinoId" to ID_LOCAL_PADRAO,
                        "uid" to autor.uid,
                        "usuarioNome" to autor.nome,
                        "criadoEm" to FieldValue.serverTimestamp(),
                    ),
                )
            }
        }
        lote.enviar(erros)
    }

    // Transforma falha de leitura em Resultado.
    private suspend fun <T> ler(bloco: suspend () -> T): Resultado<T> = try {
        Resultado.Sucesso(bloco())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(MapeadorErro.de(e))
    }
}
