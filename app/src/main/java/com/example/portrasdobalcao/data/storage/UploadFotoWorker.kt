package com.example.portrasdobalcao.data.storage

import android.content.Context
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.portrasdobalcao.AppContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

const val CHAVE_LOJA = "lojaId"
const val CHAVE_PRODUTO = "produtoId"
private const val TENTATIVAS_MAXIMAS = 5

// Erros do Storage em que repetir o envio só gasta bateria.
private val SEM_REMEDIO = setOf(
    StorageException.ERROR_NOT_AUTHORIZED,
    StorageException.ERROR_BUCKET_NOT_FOUND,
    StorageException.ERROR_PROJECT_NOT_FOUND,
    StorageException.ERROR_QUOTA_EXCEEDED,
)

/*
 * O que faz: envia a foto de um produto ao Storage e grava o link no produto.
 * Por que existe: roda em segundo plano quando há internet, mesmo com o app fechado.
 * O que quebra se sumir: as fotos ficam só no aparelho.
 */
class UploadFotoWorker(context: Context, parametros: WorkerParameters) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {
        val lojaId = inputData.getString(CHAVE_LOJA) ?: return Result.failure()
        val produtoId = inputData.getString(CHAVE_PRODUTO) ?: return Result.failure()
        val arquivo = arquivoDeFotoPendente(applicationContext, produtoId)
        if (!arquivo.exists()) return Result.success()
        val uid = Firebase.auth.currentUser?.uid ?: return Result.failure()

        return try {
            val caminho = "lojas/$lojaId/produtos/$produtoId.jpg"
            val referencia = Firebase.storage.reference.child(caminho)
            referencia.putFile(Uri.fromFile(arquivo), storageMetadata { contentType = "image/jpeg" }).await()
            val link = referencia.downloadUrl.await().toString()
            AppContainer.getInstance(applicationContext)
                .gravarFotoDoProduto(lojaId, produtoId, uid, caminho, link)
            arquivo.delete()
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: StorageException) {
            // Sem permissão, sem bucket (projeto sem plano Blaze) ou sem cota, tentar de novo não resolve.
            // A foto continua no aparelho, que é o comportamento esperado sem Storage.
            if (e.errorCode in SEM_REMEDIO) Result.failure() else tentarDeNovo()
        } catch (e: Exception) {
            tentarDeNovo()
        }
    }

    private fun tentarDeNovo(): Result =
        if (runAttemptCount < TENTATIVAS_MAXIMAS) Result.retry() else Result.failure()
}
