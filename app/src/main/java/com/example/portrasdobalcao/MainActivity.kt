package com.example.portrasdobalcao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.portrasdobalcao.data.prefs.TemaApp
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.ui.bloqueio.PortaoDeBloqueio
import com.example.portrasdobalcao.ui.bloqueio.vigiarInatividade
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.ui.navigation.EXTRA_DESTINO
import com.example.portrasdobalcao.ui.navigation.NavGraph
import com.example.portrasdobalcao.ui.theme.PorTrasDoBalcaoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer.getInstance(applicationContext)
        setContent {
            // Tema escolhido na tela de Perfil (Claro / Escuro / Do Sistema).
            val tema by container.temaPreferences.tema.collectAsState()
            val escuro = when (tema) {
                TemaApp.CLARO -> false
                TemaApp.ESCURO -> true
                TemaApp.SISTEMA -> isSystemInDarkTheme()
            }
            PorTrasDoBalcaoTheme(darkTheme = escuro) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(vigiarInatividade(container.controleDeBloqueio)) {
                        PortaoDeBloqueio(container) {
                            NavGraph(
                                container = container,
                                destino = destino,
                                onDestinoUsado = { destino = null },
                            )
                        }
                        // O espaço de baixo deixa o aviso acima da barra de navegação.
                        SnackbarHost(
                            hostState = avisos,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 80.dp),
                        )
                    }
                }
            }
        }
    }
}
