package com.example.portrasdobalcao.work

import androidx.compose.material.icons.automirrored.outlined.List
import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.portrasdobalcao.AppContainer
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.ResumoEstoqueBaixo
import com.example.portrasdobalcao.domain.usecase.calcularAviso
import com.example.portrasdobalcao.domain.usecase.listarEstoqueBaixo
import com.example.portrasdobalcao.widget.EstoqueBaixoWidget
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

// De quanto em quanto tempo o estoque é conferido.
const val INTERVALO_AVISO_HORAS = 12L

private const val TRABALHO_PERIODICO = "estoque_baixo"
private const val NOMES_NO_WIDGET = 3

/*
 * O que faz: de tempos em tempos confere quais produtos estão em estoque baixo.
 * Por que existe: o aviso precisa funcionar com o app fechado. Não há envio pelo servidor (FCM).
 * O que quebra se sumir: o app só mostra o estoque baixo quando está aberto.
 */
class EstoqueBaixoWorker(context: Context, parametros: WorkerParameters) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {
        val container = AppContainer.getInstance(applicationContext)
        // Sem conta ou sem loja não há o que conferir.
        if (container.authRepository.usuarioAtual == null) return Result.success()
        val lojaId = container.preferenciasRepository.lojaAtualId.first() ?: return Result.success()

        // Sem internet, a leitura usa o cache.
        val produtos = when (val lidos = container.catalogoRepository.buscarAtivos(lojaId)) {
            is Resultado.Sucesso -> lidos.valor
            is Resultado.Falha -> return Result.retry()
        }
        val baixos = listarEstoqueBaixo(produtos)
        val resumo = ResumoEstoqueBaixo(baixos.size, baixos.take(NOMES_NO_WIDGET).map { it.nome })
        container.preferenciasRepository.salvarResumoWidget(resumo)
        EstoqueBaixoWidget().updateAll(applicationContext)
        if (container.preferenciasRepository.avisoEstoqueBaixo.first()) {
            avisar(container.preferenciasRepository, baixos)
        }
        return Result.success()
    }

    private suspend fun avisar(preferencias: PreferenciasRepository, baixos: List<Produto>) {
        val aviso = calcularAviso(
            baixosAgora = baixos.map { it.id }.toSet(),
            jaAvisados = preferencias.produtosJaAvisados.first(),
        )
        val novos = baixos.filter { it.id in aviso.novos }
        // Se o aviso não pôde ser mostrado, tenta de novo no próximo ciclo.
        if (novos.isNotEmpty() && !avisarEstoqueBaixo(applicationContext, novos)) return
        preferencias.salvarProdutosAvisados(aviso.guardar)
    }
}

// KEEP: abrir o app de novo não reinicia a contagem do intervalo.
fun agendarConferenciaDeEstoque(context: Context) {
    val pedido = PeriodicWorkRequestBuilder<EstoqueBaixoWorker>(INTERVALO_AVISO_HORAS, TimeUnit.HOURS).build()
    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork(TRABALHO_PERIODICO, ExistingPeriodicWorkPolicy.KEEP, pedido)
}

// Uma conferência fora do intervalo.
fun conferirEstoqueAgora(context: Context) {
    WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<EstoqueBaixoWorker>().build())
}
