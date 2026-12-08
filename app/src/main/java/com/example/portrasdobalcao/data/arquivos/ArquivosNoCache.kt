package com.example.portrasdobalcao.data.arquivos

import android.content.Context
import android.net.Uri
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.ArquivoGerado
import com.example.portrasdobalcao.domain.repository.ArquivoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

private const val UM_DIA_MS = 24L * 60 * 60 * 1000
// Bem acima do que 2000 linhas ocupam.
private const val TAMANHO_MAXIMO = 2 * 1024 * 1024

/*
 * O que faz: grava os arquivos exportados em cacheDir/exportacoes.
 * Por que existe: é a única pasta de exportação que o FileProvider compartilha.
 * O que quebra se sumir: as exportações não são gravadas.
 */
class ArquivosNoCache(private val context: Context) : ArquivoRepository {
    private val pasta get() = File(context.cacheDir, "exportacoes")

    override suspend fun gravar(nome: String, mime: String, conteudo: ByteArray): Resultado<ArquivoGerado> =
        withContext(Dispatchers.IO) {
            try {
                pasta.mkdirs()
                val arquivo = File(pasta, nome)
                arquivo.writeBytes(conteudo)
                Resultado.Sucesso(ArquivoGerado(nome, arquivo.absolutePath, mime))
            } catch (e: IOException) {
                Resultado.Falha(ErroApp.Desconhecido)
            }
        }

    override suspend fun ler(origem: String): Resultado<ByteArray> = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(Uri.parse(origem))?.use { entrada ->
                val saida = ByteArrayOutputStream()
                val pedaco = ByteArray(8 * 1024)
                while (saida.size() <= TAMANHO_MAXIMO) {
                    val lidos = entrada.read(pedaco)
                    if (lidos < 0) return@use Resultado.Sucesso(saida.toByteArray())
                    saida.write(pedaco, 0, lidos)
                }
                null
            } ?: Resultado.Falha(ErroApp.Desconhecido)
        } catch (e: IOException) {
            Resultado.Falha(ErroApp.Desconhecido)
        } catch (e: SecurityException) {
            Resultado.Falha(ErroApp.Desconhecido)
        }
    }

    override suspend fun limparAntigos() {
        withContext(Dispatchers.IO) {
            val limite = System.currentTimeMillis() - UM_DIA_MS
            pasta.listFiles()?.filter { it.lastModified() < limite }?.forEach { it.delete() }
        }
    }
}
