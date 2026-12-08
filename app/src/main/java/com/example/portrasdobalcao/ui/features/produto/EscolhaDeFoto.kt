package com.example.portrasdobalcao.ui.features.produto

import android.content.Context
import com.example.portrasdobalcao.ui.theme.Espaco
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.portrasdobalcao.R
import java.io.File

/*
 * O que faz: botões para tirar uma foto ou escolher uma da galeria.
 * Por que existe: usa os contratos do Android, que não pedem permissão de câmera nem de armazenamento.
 * O que quebra se sumir: não há como pôr foto em um produto.
 */
@Composable
fun BotoesDeFoto(onFotoEscolhida: (String) -> Unit) {
    val contexto = LocalContext.current
    // Guardado para sobreviver caso a tela seja recriada enquanto a câmera está aberta.
    var destino by rememberSaveable { mutableStateOf<String?>(null) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tirou ->
        val uri = destino
        if (tirou && uri != null) onFotoEscolhida(uri)
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFotoEscolhida(uri.toString())
    }

    Row(horizontalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
        OutlinedButton(onClick = {
            val uri = novoArquivoDaCamera(contexto)
            destino = uri.toString()
            camera.launch(uri)
        }) {
            Text(stringResource(R.string.foto_camera))
        }
        OutlinedButton(onClick = {
            galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) {
            Text(stringResource(R.string.foto_galeria))
        }
    }
}

// Cria um arquivo no cache e devolve o endereço que o app de câmera pode escrever.
private fun novoArquivoDaCamera(contexto: Context): Uri {
    val pasta = File(contexto.cacheDir, "camera").apply { mkdirs() }
    val arquivo = File(pasta, "foto-${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", arquivo)
}
