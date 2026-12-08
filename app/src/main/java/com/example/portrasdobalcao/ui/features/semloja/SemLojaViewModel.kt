package com.example.portrasdobalcao.ui.features.semloja

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.data.firebase.TAMANHO_CONVITE
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.repository.LegadoRepository
import com.example.portrasdobalcao.ui.mensagemRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ModoSemLoja { CRIAR, CONVITE }

data class SemLojaUiState(
    val modo: ModoSemLoja = ModoSemLoja.CRIAR,
    val nome: String = "",
    val categoria: String = "",
    val codigo: String = "",
    val enviando: Boolean = false,
    // Falha ao enviar (rede, servidor); os erros de campo ficam nos campos.
    @StringRes val erro: Int? = null,
    @StringRes val erroNome: Int? = null,
    @StringRes val erroCategoria: Int? = null,
    @StringRes val erroCodigo: Int? = null,
)

/*
 * O que faz: cria uma loja ou entra em uma pelo código de convite.
 * Por que existe: quem acabou de entrar ainda não pertence a nenhuma loja.
 * O que quebra se sumir: contas novas ficam sem como usar o app.
 */
class SemLojaViewModel(
    private val auth: GoogleAuthRepository,
    private val lojas: LojaRepository,
    private val equipe: EquipeRepository,
    private val legado: LegadoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(SemLojaUiState())
    val estado: StateFlow<SemLojaUiState> = _estado.asStateFlow()

    // Quem veio da v1.0 já encontra o nome e a categoria preenchidos.
    init {
        viewModelScope.launch {
            val antiga = legado.buscarLoja() ?: return@launch
            _estado.update {
                // Não apaga o que a pessoa já começou a digitar.
                if (it.nome.isNotEmpty() || it.categoria.isNotEmpty()) it
                else it.copy(nome = antiga.nome, categoria = antiga.categoria)
            }
        }
    }

    // Quem entrou com a conta errada precisa poder sair; a navegação volta ao login pelo estado da sessão.
    fun sair() {
        viewModelScope.launch { auth.sair() }
    }

    fun onModoChange(modo: ModoSemLoja) =
        _estado.update { it.copy(modo = modo, erro = null, erroNome = null, erroCategoria = null, erroCodigo = null) }
    fun onNomeChange(v: String) = _estado.update { it.copy(nome = v, erro = null, erroNome = null) }
    fun onCategoriaChange(v: String) = _estado.update { it.copy(categoria = v, erro = null, erroCategoria = null) }

    // O código só tem letras e números maiúsculos.
    fun onCodigoChange(v: String) {
        val limpo = v.uppercase().filter { it.isLetterOrDigit() }.take(TAMANHO_CONVITE)
        _estado.update { it.copy(codigo = limpo, erro = null, erroCodigo = null) }
    }

    // Valida os campos e cria a loja. O nome do local padrão vem dos textos da tela.
    fun criar(nomeLocalPadrao: String) {
        val s = _estado.value
        val usuario = auth.usuarioAtual ?: return
        val nome = s.nome.trim()
        val categoria = s.categoria.trim()
        // Cada campo vazio recebe o seu próprio aviso.
        if (nome.isEmpty() || categoria.isEmpty()) {
            _estado.update {
                it.copy(
                    erroNome = R.string.comum_campo_vazio.takeIf { nome.isEmpty() },
                    erroCategoria = R.string.comum_campo_vazio.takeIf { categoria.isEmpty() },
                )
            }
            return
        }
        enviar { lojas.criar(usuario, nome, categoria, nomeLocalPadrao) }
    }

    // Valida o tamanho do código e entra na loja.
    fun entrarPorConvite() {
        val codigo = _estado.value.codigo
        val usuario = auth.usuarioAtual ?: return
        if (codigo.length != TAMANHO_CONVITE) {
            _estado.update { it.copy(erroCodigo = R.string.semloja_erro_convite) }
            return
        }
        enviar { equipe.entrarPorConvite(usuario, codigo) }
    }

    // Executa a operação uma vez por vez e mostra a falha, se houver.
    private fun enviar(operacao: suspend () -> Resultado<Unit>) {
        if (_estado.value.enviando) return
        _estado.update { it.copy(enviando = true, erro = null) }
        viewModelScope.launch {
            val erro = (operacao() as? Resultado.Falha)?.erro
            val texto = when (erro) {
                null -> null
                ErroApp.SemConexao -> R.string.comum_conecte_internet
                is ErroApp.Validacao -> erro.mensagemRes()
                else -> R.string.login_erro_generico
            }
            _estado.update { it.copy(enviando = false, erro = texto) }
        }
    }
}
