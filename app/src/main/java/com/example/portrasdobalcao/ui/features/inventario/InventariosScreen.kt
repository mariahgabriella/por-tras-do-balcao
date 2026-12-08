package com.example.portrasdobalcao.ui.features.inventario

import androidx.compose.foundation.layout.Arrangement
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.ID_LOCAL_PADRAO
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.BotaoPrimario
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.EstadoTela
import com.example.portrasdobalcao.ui.components.MenuOpcoes
import com.example.portrasdobalcao.util.formatarDataHora

/*
 * O que faz: escolhe o local de um novo inventário e lista os anteriores.
 * Por que existe: é a entrada do inventário.
 * O que quebra se sumir: a rota de inventários fica sem tela.
 */
@Composable
fun InventariosScreen(
    estado: UiState<ListaInventarios>,
    onVoltar: () -> Unit,
    onIniciar: (String) -> Unit,
    onAbrir: (String) -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    var localId by rememberSaveable { mutableStateOf(ID_LOCAL_PADRAO) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.inventario_titulo), onVoltar = onVoltar) },
    ) { padding ->
        EstadoTela(
            estado = estado,
            textoVazio = stringResource(R.string.inventario_vazio),
            modifier = Modifier.padding(padding),
            onTentarDeNovo = onTentarDeNovo,
        ) { lista ->
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(Espaco.Medio),
                verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Espaco.Pequeno)) {
                        MenuOpcoes(
                            rotulo = stringResource(R.string.estoque_local),
                            opcoes = lista.locais.map { it.id to it.nome },
                            selecionado = localId,
                            onSelecionar = { localId = it },
                        )
                        BotaoPrimario(stringResource(R.string.inventario_iniciar), { onIniciar(localId) }, Modifier.fillMaxWidth())
                    }
                }
                if (lista.inventarios.isEmpty()) {
                    item { Text(stringResource(R.string.inventario_vazio)) }
                }
                items(lista.inventarios, key = { it.id }) { inventario ->
                    CartaoApp(Modifier.fillMaxWidth(), onClick = { onAbrir(inventario.id) }) {
                        Column(Modifier.padding(Espaco.Medio)) {
                            Text(
                                lista.locais.firstOrNull { it.id == inventario.localId }?.nome ?: "—",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(formatarDataHora(inventario.iniciadoEm))
                            Text(
                                stringResource(
                                    if (inventario.aberto) R.string.inventario_aberto
                                    else R.string.inventario_concluido
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
