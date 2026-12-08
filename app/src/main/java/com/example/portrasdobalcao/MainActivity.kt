package com.example.portrasdobalcao

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

/*
 * O que faz: é a única Activity; aplica o tema, desenha a navegação e mostra erros de sincronização.
 * Por que existe: é a porta de entrada da interface. É FragmentActivity porque a biometria exige.
 * O que quebra se sumir: o app não tem tela.
 */
class MainActivity : FragmentActivity() {
    // Tela pedida por um aviso, atalho ou widget, até a navegação usá-la.
    private var destino by mutableStateOf<String?>(null)

    // Monta a interface quando o Android cria a tela.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer.getInstance(applicationContext)
        // Ao recriar a tela (girar, por exemplo), o pedido já foi atendido.
        if (savedInstanceState == null) destino = intent.getStringExtra(EXTRA_DESTINO)
        setContent {
            // Tema escolhido na tela de Perfil (Claro / Escuro / Do Sistema).
            val tema by container.preferenciasRepository.tema.collectAsState(initial = TemaApp.SISTEMA)
            val escuro = when (tema) {
                TemaApp.CLARO -> false
                TemaApp.ESCURO -> true
                TemaApp.SISTEMA -> isSystemInDarkTheme()
            }
            val avisos = remember { SnackbarHostState() }

            // Mostra o erro de uma escrita que o servidor recusou, em qualquer tela.
            LaunchedEffect(Unit) {
                container.errosDeSincronizacao.collect { erro ->
                    val texto = if (erro == ErroApp.Desconhecido) {
                        R.string.comum_erro_sincronizar
                    } else {
                        erro.mensagemRes()
                    }
                    avisos.showSnackbar(getString(texto))
                }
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        destino = intent.getStringExtra(EXTRA_DESTINO)
    }
}
