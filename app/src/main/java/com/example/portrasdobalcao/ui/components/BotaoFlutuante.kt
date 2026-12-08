// O que faz: o botão flutuante "+" do app, na cor primária do tema.
// Por que existe: o amarelo sobre o creme dava cerca de 1,4:1 de contraste no tema claro, abaixo dos 3:1 que a WCAG pede.
// A cor primária (ameixa no claro, amarelo no escuro) passa nos dois temas, e as quatro telas com "+" ficam iguais.
// O que quebra se sumir: as telas de Produtos, Categorias, Locais e Fornecedores ficam sem o botão padronizado.

package com.example.portrasdobalcao.ui.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

// O conteúdo é o ícone, com o contentDescription que a tela escolher.
@Composable
fun BotaoFlutuante(onClick: () -> Unit, conteudo: @Composable () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        content = conteudo,
    )
}
