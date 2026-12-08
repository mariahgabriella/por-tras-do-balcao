package com.example.portrasdobalcao.ui.features.produto

import androidx.annotation.StringRes
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.portrasdobalcao.ui.components.CampoComRotulo

// Campo do formulário de produto com rótulo de strings.xml e o teclado certo.
@Composable
fun CampoTexto(
    @StringRes rotulo: Int,
    valor: String,
    enabled: Boolean,
    teclado: KeyboardType = KeyboardType.Text,
    erro: String? = null,
    iconeFinal: (@Composable () -> Unit)? = null,
    onChange: (String) -> Unit,
) {
    CampoComRotulo(
        rotulo = stringResource(rotulo),
        valor = valor,
        onValorChange = onChange,
        enabled = enabled,
        isError = erro != null,
        mensagemErro = erro,
        iconeFinal = iconeFinal,
        teclado = KeyboardOptions(keyboardType = teclado),
    )
}
