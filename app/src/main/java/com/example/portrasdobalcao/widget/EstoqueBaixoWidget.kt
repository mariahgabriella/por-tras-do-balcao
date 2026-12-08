package com.example.portrasdobalcao.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.portrasdobalcao.AppContainer
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.ResumoEstoqueBaixo
import com.example.portrasdobalcao.ui.navigation.NavTarget
import com.example.portrasdobalcao.ui.navigation.intentParaDestino
import com.example.portrasdobalcao.ui.theme.DarkColorScheme
import com.example.portrasdobalcao.ui.theme.LightColorScheme
import com.example.portrasdobalcao.work.conferirEstoqueAgora

private val CORES = ColorProviders(light = LightColorScheme, dark = DarkColorScheme)

/*
 * O que faz: mostra na tela inicial quantos produtos estão acabando.
 * Por que existe: o dono vê o que falta sem abrir o app.
 * O que quebra se sumir: o widget deixa de existir.
 */
class EstoqueBaixoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val preferencias = AppContainer.getInstance(context).preferenciasRepository
        provideContent {
            val resumo by preferencias.resumoWidget.collectAsState(initial = null)
            GlanceTheme(colors = CORES) { Conteudo(resumo) }
        }
    }
}

@Composable
private fun Conteudo(resumo: ResumoEstoqueBaixo?) {
    val contexto = LocalContext.current
    val cor = GlanceTheme.colors.onSurface
    // Texto de apoio (título e nomes) em tom mais suave, vindo do tema.
    val corSuave = GlanceTheme.colors.onSurfaceVariant
    Column(
        GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .padding(12.dp)
            .clickable(actionStartActivity(intentParaDestino(contexto, NavTarget.EstoqueBaixo))),
    ) {
        Text(contexto.getString(R.string.widget_titulo), style = TextStyle(color = corSuave, fontSize = 12.sp))
        if (resumo == null) {
            // Ainda não houve conferência, ou ninguém está em uma loja.
            Text(contexto.getString(R.string.widget_sem_dados), style = TextStyle(color = cor))
            return@Column
        }
        Text(
            resumo.quantidade.toString(),
            style = TextStyle(color = cor, fontSize = 28.sp, fontWeight = FontWeight.Bold),
        )
        resumo.primeirosNomes.forEach {
            Text(it, maxLines = 1, style = TextStyle(color = corSuave, fontSize = 12.sp))
        }
    }
}

// Registrado no manifest; o Android fala com o widget por aqui.
class EstoqueBaixoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EstoqueBaixoWidget()

    // Um widget recém-colocado não espera as 12 horas para ter dados.
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        conferirEstoqueAgora(context)
    }
}
