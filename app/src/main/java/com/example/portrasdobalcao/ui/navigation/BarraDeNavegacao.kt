package com.example.portrasdobalcao.ui.navigation

import com.example.portrasdobalcao.data.legado.Estoque
import com.example.portrasdobalcao.ui.features.relatorio.Relatorio
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.portrasdobalcao.R

private data class ItemBarra(val rota: String, @StringRes val rotulo: Int, val icone: ImageVector)

private val itensBarra = listOf(
    ItemBarra(NavTarget.Principal.route, R.string.nav_produtos, Icons.Outlined.Inventory2),
    ItemBarra(NavTarget.Estoque.route, R.string.nav_estoque, Icons.Outlined.Category),
    ItemBarra(NavTarget.Vender.route, R.string.nav_vender, Icons.Outlined.PointOfSale),
    ItemBarra(NavTarget.Relatorio.route, R.string.nav_relatorio, Icons.Outlined.BarChart),
    ItemBarra(NavTarget.Perfil.route, R.string.nav_perfil, Icons.Outlined.Person),
)

/*
 * O que faz: desenha as abas: barra embaixo no celular, trilho ao lado em telas largas.
 * Por que existe: o app precisa usar bem o espaço do tablet.
 * O que quebra se sumir: não há como trocar de aba.
 */
@Composable
fun BarraDeNavegacao(
    visivel: Boolean,
    verRelatorio: Boolean,
    rotaAtual: String?,
    onAbrirAba: (String) -> Unit,
    conteudo: @Composable () -> Unit,
) {
    val cores = MaterialTheme.colorScheme
    val coresDaBarra = NavigationBarItemDefaults.colors(
        selectedIconColor = cores.primary,
        selectedTextColor = cores.primary,
        indicatorColor = Color.Transparent,
        unselectedIconColor = cores.onSurfaceVariant,
        unselectedTextColor = cores.onSurfaceVariant,
    )
    val coresDoTrilho = NavigationRailItemDefaults.colors(
        selectedIconColor = cores.primary,
        selectedTextColor = cores.primary,
        indicatorColor = Color.Transparent,
        unselectedIconColor = cores.onSurfaceVariant,
        unselectedTextColor = cores.onSurfaceVariant,
    )
    val coresDoItem = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = coresDaBarra,
        navigationRailItemColors = coresDoTrilho,
    )
    val formato = if (visivel) {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
    } else {
        NavigationSuiteType.None
    }
    // Para o funcionário são 4 abas, sem o Relatório.
    val abas = itensBarra.filter { verRelatorio || it.rota != NavTarget.Relatorio.route }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            abas.forEach { aba ->
                item(
                    selected = rotaAtual == aba.rota,
                    onClick = { onAbrirAba(aba.rota) },
                    icon = { Icon(aba.icone, contentDescription = null) },
                    label = { Text(stringResource(aba.rotulo)) },
                    colors = coresDoItem,
                )
            }
        },
        layoutType = formato,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = cores.surfaceVariant,
            navigationRailContainerColor = cores.surfaceVariant,
        ),
        containerColor = cores.background,
        content = conteudo,
    )
}
