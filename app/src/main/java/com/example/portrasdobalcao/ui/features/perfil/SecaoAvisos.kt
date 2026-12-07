package com.example.portrasdobalcao.ui.features.perfil

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.LinhaInterruptor

/*
 * O que faz: o interruptor do aviso de estoque baixo, com o pedido de permissão.
 * Por que existe: a permissão só é pedida quando a pessoa liga o aviso.
 * O que quebra se sumir: não há como ligar o aviso.
 */
@Composable
fun SecaoAvisos(ligado: Boolean, onChange: (Boolean) -> Unit) {
    val contexto = LocalContext.current
    var negada by rememberSaveable { mutableStateOf(false) }
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        negada = !concedida
        onChange(concedida)
    }
    LinhaInterruptor(
        texto = stringResource(R.string.aviso_interruptor),
        ligado = ligado,
        explicacao = if (negada) stringResource(R.string.aviso_negado) else null,
        onChange = { ligar ->
            negada = false
            // Antes do Android 13 não existe esta permissão.
            val precisaPedir = ligar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            if (precisaPedir) pedido.launch(Manifest.permission.POST_NOTIFICATIONS) else onChange(ligar)
        },
    )
}
