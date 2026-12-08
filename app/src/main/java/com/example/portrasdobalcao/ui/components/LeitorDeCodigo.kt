package com.example.portrasdobalcao.ui.components

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.portrasdobalcao.R
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/*
 * O que faz: botão que abre o leitor de código de barras do Google e devolve o texto lido.
 * Por que existe: o leitor roda no Google Play Services e não pede permissão de câmera.
 * O que quebra se sumir: os códigos só podem ser digitados.
 */
@Composable
fun BotaoEscanear(onLido: (String) -> Unit) {
    val contexto = LocalContext.current
    val aoLer by rememberUpdatedState(onLido)
    val disponivel = remember(contexto) {
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(contexto) == ConnectionResult.SUCCESS
    }
    // Sem Play Services o botão continua, e tocar nele explica e manda digitar o código.
    IconButton(onClick = {
        if (!disponivel) {
            Toast.makeText(contexto, R.string.escanear_indisponivel, Toast.LENGTH_LONG).show()
            return@IconButton
        }
        val opcoes = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODE_128,
            )
            .enableAutoZoom()
            .build()
        // Cancelar ou falhar não faz nada: a pessoa continua podendo digitar.
        GmsBarcodeScanning.getClient(contexto, opcoes).startScan()
            .addOnSuccessListener { codigo -> codigo.rawValue?.let(aoLer) }
            // Cancelar não cai aqui; só falha de verdade, e a pessoa fica sabendo.
            .addOnFailureListener { Toast.makeText(contexto, R.string.escanear_falhou, Toast.LENGTH_LONG).show() }
    }) {
        Icon(Icons.Default.QrCodeScanner, contentDescription = stringResource(R.string.escanear_codigo))
    }
}
