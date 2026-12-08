package com.example.portrasdobalcao.ui.features.produto

import androidx.compose.foundation.layout.heightIn
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.TituloSecao

// Marca os fornecedores do produto. O primeiro marcado é o usado na reposição.
@Composable
fun SecaoFornecedores(estado: ProdutoFormUiState, onChange: (CamposProduto) -> Unit) {
    if (!estado.podeEditar || estado.fornecedores.isEmpty()) return
    val marcados = estado.campos.fornecedorIds
    TituloSecao(stringResource(R.string.fornecedores_titulo))
    // Arquivados só aparecem se já estiverem marcados, para dar para desmarcar.
    estado.fornecedores.filter { it.ativo || it.id in marcados }.forEach { fornecedor ->
        val marcado = fornecedor.id in marcados
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(marcado, role = Role.Checkbox) { ligar ->
                    val novos = if (ligar) marcados + fornecedor.id else marcados - fornecedor.id
                    onChange(estado.campos.copy(fornecedorIds = novos))
                }
                .heightIn(min = 48.dp)
                .padding(vertical = Espaco.Pequeno),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = marcado, onCheckedChange = null)
            Text(fornecedor.nome, Modifier.padding(start = 12.dp))
        }
    }
}
