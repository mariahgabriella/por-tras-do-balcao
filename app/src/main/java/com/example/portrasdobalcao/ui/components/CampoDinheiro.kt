// O que faz: campo de preço com máscara de reais: a pessoa digita só números e vê "R$ 12,50".
// Por que existe: evita vírgula e ponto errados e abre o teclado numérico.
// O que quebra se sumir: os formulários voltam a depender de texto livre para preços.

package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.example.portrasdobalcao.util.formatarCentavos
import com.example.portrasdobalcao.util.parseCentavos
import com.example.portrasdobalcao.util.centavosParaTexto

// Limite: 99.999.999,99 em centavos, para não estourar um Long nem a tela.
private const val LIMITE_CENTAVOS = 9_999_999_999L

// O valor guardado continua em texto ("12,50"; vazio = sem valor), como os ViewModels já esperam.
@Composable
fun CampoDinheiro(
    valor: String,
    onValorChange: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    erro: String? = null,
    ajuda: String? = null,
    enabled: Boolean = true,
) {
    val centavos = parseCentavos(valor)
    val mostrado = if (centavos == null) "" else formatarCentavos(centavos)
    OutlinedTextField(
        value = TextFieldValue(mostrado, selection = TextRange(mostrado.length)),
        onValueChange = { novo ->
            val digitos = novo.text.filter { it in '0'..'9' }.trimStart('0')
            if (digitos.length > 11) return@OutlinedTextField
            val c = digitos.toLongOrNull() ?: 0L
            if (c > LIMITE_CENTAVOS) return@OutlinedTextField
            onValorChange(if (digitos.isEmpty()) "" else centavosParaTexto(c))
        },
        modifier = modifier,
        label = { Text(rotulo) },
        singleLine = true,
        enabled = enabled,
        isError = erro != null,
        supportingText = (erro ?: ajuda)?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
