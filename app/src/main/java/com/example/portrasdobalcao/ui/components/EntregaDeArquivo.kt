package com.example.portrasdobalcao.ui.components

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.ArquivoGerado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/*
 * O que faz: oferece compartilhar ou salvar um arquivo gerado.
 * Por que existe: CSV, PDF e o modelo de importação são entregues do mesmo jeito.
 * O que quebra se sumir: o arquivo fica preso dentro do app.
 */
@Composable
fun EntregaDeArquivo(arquivo: ArquivoGerado?, onFechar: () -> Unit) {
    if (arquivo == null) return
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    // O seletor do Android escolhe onde salvar, sem permissão de armazenamento.
    val contrato = remember(arquivo.mime) { ActivityResultContracts.CreateDocument(arquivo.mime) }
    val salvar = rememberLauncherForActivityResult(contrato) { destino ->
        if (destino == null) return@rememberLauncherForActivityResult
        escopo.launch {
            val deuCerto = copiar(contexto, arquivo, destino)
            val aviso = if (deuCerto) R.string.arquivo_salvo else R.string.arquivo_erro
            Toast.makeText(contexto, aviso, Toast.LENGTH_SHORT).show()
            onFechar()
        }
    }

    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(stringResource(R.string.arquivo_pronto)) },
        text = { Text(arquivo.nome) },
        confirmButton = {
            TextButton(onClick = {
                compartilharArquivo(contexto, arquivo)
                onFechar()
            }) {
                Text(stringResource(R.string.comum_compartilhar))
            }
        },
        dismissButton = {
            TextButton(onClick = { salvar.launch(arquivo.nome) }) {
                Text(stringResource(R.string.comum_salvar))
            }
        },
    )
}

// Empresta o arquivo ao app escolhido, só para leitura.
private fun compartilharArquivo(contexto: Context, arquivo: ArquivoGerado) {
    val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", File(arquivo.caminho))
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = arquivo.mime
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(arquivo.nome, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    contexto.startActivity(Intent.createChooser(envio, null))
}

private suspend fun copiar(contexto: Context, arquivo: ArquivoGerado, destino: Uri): Boolean =
    withContext(Dispatchers.IO) {
        try {
            val saida = contexto.contentResolver.openOutputStream(destino) ?: return@withContext false
            saida.use { File(arquivo.caminho).inputStream().use { entrada -> entrada.copyTo(it) } }
            true
        } catch (e: IOException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }
