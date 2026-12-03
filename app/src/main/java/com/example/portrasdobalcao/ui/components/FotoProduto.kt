package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.portrasdobalcao.data.storage.origemDaFoto
import com.example.portrasdobalcao.domain.model.Produto
import java.io.File

// Foto de um produto: usa a origemDaFoto, então toda lista mostra a mesma foto que o formulário.
@Composable
fun FotoDoProduto(produto: Produto, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val origem = remember(produto.id, produto.fotoUrl, produto.atualizadoEm) {
        origemDaFoto(contexto, produto.id, produto.fotoUrl)
    }
    FotoProduto(origem, produto.nome, modifier)
}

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
    // Caminho de arquivo vira File: o Coil inclui a data de alteração na chave e não mostra a foto antiga.
    val modelo: Any? = origem?.let { if (it.startsWith("/")) File(it) else it }
    Box(modifier.clip(forma), contentAlignment = Alignment.Center) {
        if (origem == null) {
            Icon(Icons.Outlined.Image, contentDescription = nome, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            AsyncImage(
                model = modelo,
                contentDescription = nome,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
