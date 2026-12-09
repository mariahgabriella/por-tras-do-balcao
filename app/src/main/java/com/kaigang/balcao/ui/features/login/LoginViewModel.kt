package com.kaigang.balcao.ui.features.login

import android.app.Activity
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaigang.balcao.R
import com.kaigang.balcao.data.auth.GoogleAuthRepository
import com.kaigang.balcao.data.firebase.SessaoRepository
import com.kaigang.balcao.domain.ErroApp
import com.kaigang.balcao.domain.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val entrando: Boolean = false,
    @StringRes val erro: Int? = null,
)

/*
 * O que faz: conduz a entrada com Google.
 * Por que existe: a tela só mostra o estado; quem fala com o login é o ViewModel.
 * O que quebra se sumir: o botão "Entrar com Google" não faz nada.
 */
class LoginViewModel(
    private val auth: GoogleAuthRepository,
    private val sessao: SessaoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    // Abre o login. A navegação depois do sucesso vem do estado da sessão.
    fun entrar(activity: Activity) {
        if (_estado.value.entrando) return
        _estado.update { LoginUiState(entrando = true) }
        viewModelScope.launch {
            val erro = when (val resultado = auth.entrar(activity)) {
                is Resultado.Sucesso -> {
                    auth.usuarioAtual?.let(sessao::salvarPerfil)
                    null
                }
                is Resultado.Falha -> when (resultado.erro) {
                    ErroApp.Cancelado -> null
                    ErroApp.SemConexao -> R.string.comum_conecte_internet
                    else -> R.string.login_erro_generico
                }
            }
            _estado.update { LoginUiState(erro = erro) }
        }
    }
}
