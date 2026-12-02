package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/*
 * O que faz: mostra a foto de um produto, ou um ícone quando não há foto.
 * Por que existe: lista e formulário usam o mesmo desenho, sempre com descrição.
 * O que quebra se sumir: as fotos não aparecem.
 */
@Composable
fun FotoProduto(
    // Link da internet, endereço local ou null.
    origem: String?,
    nome: String,
    modifier: Modifier = Modifier,
) {
    val forma = RoundedCornerShape(12.dp)
    Box(modifier.clip(forma), contentAlignment = Alignment.Center) {
        if (origem == null) {
            Icon(Icons.Outlined.Image, contentDescription = nome, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            AsyncImage(
                model = origem,
                contentDescription = nome,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
