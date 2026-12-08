package com.example.portrasdobalcao.ui.components

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.portrasdobalcao.R

// Biometria ou a senha do aparelho. A combinação com BIOMETRIC_STRONG não é aceita
// nas versões 28 e 29 do Android, então antes da 30 usamos BIOMETRIC_WEAK.
private val AUTENTICADORES =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        BIOMETRIC_STRONG or DEVICE_CREDENTIAL
    } else {
        BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    }

// Falso quando o aparelho não tem biometria nem senha de tela.
@Composable
fun autenticacaoDisponivel(): Boolean {
    val contexto = LocalContext.current
    return BiometricManager.from(contexto).canAuthenticate(AUTENTICADORES) ==
        BiometricManager.BIOMETRIC_SUCCESS
}

/*
 * O que faz: devolve a função que abre o pedido de biometria do Android.
 * Por que existe: ligar o bloqueio e desbloquear usam o mesmo pedido.
 * O que quebra se sumir: não há como confirmar quem está com o aparelho.
 */
@Composable
fun rememberPedidoDeAutenticacao(onErro: () -> Unit = {}, onSucesso: () -> Unit): () -> Unit {
    val atividade = LocalActivity.current as? FragmentActivity
    val titulo = stringResource(R.string.bloqueio_pedido_titulo)
    val sucesso by rememberUpdatedState(onSucesso)
    val falhou by rememberUpdatedState(onErro)
    val pedido = remember(atividade) {
        atividade?.let {
            val resposta = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = sucesso()

                // Cancelar não é erro: a pessoa pode tentar de novo. Falha de verdade vira mensagem.
                override fun onAuthenticationError(codigo: Int, mensagem: CharSequence) {
                    val cancelou = codigo == BiometricPrompt.ERROR_USER_CANCELED ||
                        codigo == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        codigo == BiometricPrompt.ERROR_CANCELED
                    if (!cancelou) falhou()
                }
            }
            BiometricPrompt(it, ContextCompat.getMainExecutor(it), resposta)
        }
    }
    return {
        // Com a senha do aparelho permitida, o Android não aceita botão "Cancelar" próprio.
        val informacoes = BiometricPrompt.PromptInfo.Builder()
            .setTitle(titulo)
            .setAllowedAuthenticators(AUTENTICADORES)
            .build()
        pedido?.authenticate(informacoes)
    }
}
