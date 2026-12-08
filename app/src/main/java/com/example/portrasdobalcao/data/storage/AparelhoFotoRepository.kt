package com.example.portrasdobalcao.data.storage

import android.content.Context
import android.net.Uri
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.repository.FotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

// Fica em filesDir, que o Android não limpa sozinho como faz com o cache.
fun arquivoDeFotoPendente(context: Context, produtoId: String): File =
    File(File(context.filesDir, "fotos-pendentes"), "$produtoId.jpg")

// Único lugar que decide qual foto mostrar: a do aparelho (ainda não enviada) vale mais que o link.
fun origemDaFoto(context: Context, produtoId: String, fotoUrl: String?): String? =
    arquivoDeFotoPendente(context, produtoId).takeIf { it.exists() }?.absolutePath ?: fotoUrl

/*
 * O que faz: prepara a foto no aparelho e agenda o envio.
 * Por que existe: sem internet a foto precisa esperar sem se perder.
 * O que quebra se sumir: as fotos não são enviadas.
 */
class AparelhoFotoRepository(private val context: Context) : FotoRepository {

    override suspend fun guardarEEnviar(lojaId: String, produtoId: String, origem: String): Resultado<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val destino = arquivoDeFotoPendente(context, produtoId)
                destino.parentFile?.mkdirs()
                comprimirFoto(context.contentResolver, Uri.parse(origem), destino)
                agendar(lojaId, produtoId)
                Resultado.Sucesso(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resultado.Falha(ErroApp.Desconhecido)
            }
        }

    override fun arquivoPendente(produtoId: String): String? =
        arquivoDeFotoPendente(context, produtoId).takeIf { it.exists() }?.absolutePath

    // Um trabalho por produto: uma foto nova substitui a que ainda esperava.
    private fun agendar(lojaId: String, produtoId: String) {
        val pedido = OneTimeWorkRequestBuilder<UploadFotoWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInputData(workDataOf(CHAVE_LOJA to lojaId, CHAVE_PRODUTO to produtoId))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("foto-$produtoId", ExistingWorkPolicy.REPLACE, pedido)
    }
}
