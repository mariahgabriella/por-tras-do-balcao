package com.example.portrasdobalcao.ui.features.perfil

import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.local.TemaApp
import com.example.portrasdobalcao.data.local.TemaPreferences
import com.example.portrasdobalcao.data.repository.ProdutoRepository
import com.example.portrasdobalcao.data.repository.UsuarioRepository
import com.example.portrasdobalcao.data.local.SessaoManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuarioUi(
    val nomeLoja: String,
    val nomeGestor: String,
    val categoria: String,
    val fotoUrl: String?,
    val diasParado: Int = 60,
) {
    /** Primeira letra das duas primeiras palavras do nome da loja. */
    val iniciais: String
        get() = nomeLoja.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
            .joinToString("") { it.first().uppercase() }
}

enum class DialogoPerfil { NENHUM, EDITAR_DADOS, ALTERAR_SENHA, SAIR }
enum class ErroPerfil { VAZIO, LOJA_DUPLICADA, SENHA_CURTA, SENHA_ATUAL_INCORRETA, CONFIRMACAO_DIFERENTE }
enum class MensagemPerfil { DADOS_SALVOS, SENHA_ALTERADA, ERRO_SALVAR, ERRO_FOTO }

data class PerfilUiState(
    val carregando: Boolean = true,
    val erro: Boolean = false,
    val usuario: UsuarioUi? = null,
    val totalProdutos: Int = 0,
    val totalInvestido: Double = 0.0,
    val tema: TemaApp = TemaApp.SISTEMA,
    val dialogo: DialogoPerfil = DialogoPerfil.NENHUM,
    val salvando: Boolean = false,
    // editar dados
    val editNomeLoja: String = "",
    val editGestor: String = "",
    val editCategoria: String = "",
    val nomeLojaVazio: Boolean = false,
    val categoriaVazia: Boolean = false,
    val editDiasParado: String = "",
    val diasParadoInvalido: Boolean = false,
    val mensagem: MensagemPerfil? = null,
    /** true = a tela deve voltar ao Login (sair, ou sem sessão). */
    val irParaLogin: Boolean = false,
)

class PerfilViewModel(
    private val usuarioRepo: UsuarioRepository,
    private val produtoRepo: ProdutoRepository,
    private val temaPrefs: TemaPreferences,
    private val sessao: SessaoManager,
) : ViewModel() {
    private val usuarioId: Long? = sessao.getUsuarioId()

    private val _estado = MutableStateFlow(
        PerfilUiState(
            carregando = usuarioId != null,
            tema = temaPrefs.tema.value,
            irParaLogin = usuarioId == null, // id nulo: vai para o Login
        )
    )
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    private var job: Job? = null

    init {
        if (usuarioId != null) observar(usuarioId)
    }

    private fun observar(id: Long) {
        job?.cancel()
        _estado.update { it.copy(carregando = true, erro = false) }
        job = viewModelScope.launch {
            combine(usuarioRepo.observarPorId(id), produtoRepo.observarItens()) { usuario, itens ->
                usuario to itens
            }
                .catch { _estado.update { s -> s.copy(carregando = false, erro = true) } }
                .collect { (loja, itens) ->
                    val conta = auth.usuarioAtual
                    _estado.update {
                        it.copy(
                            carregando = false,
                            erro = loja == null,
                            usuario = loja?.let { l ->
                                UsuarioUi(l.nome, conta?.nome.orEmpty(), l.categoria, conta?.fotoUrl, l.diasParado)
                            },
                            totalProdutos = itens.size,
                            totalInvestidoCentavos = itens.sumOf { i -> i.valorInvestidoCentavos },
                        )
                    }
                }
        }
    }

    fun tentarDeNovo() {
        usuarioId?.let { observar(it) }
    }

    // ---------- Foto ----------
    fun onFotoEscolhida(uri: Uri) {
        val id = usuarioId ?: return
        viewModelScope.launch {
            usuarioRepo.salvarFoto(id, uri).onFailure {
                _estado.update { it.copy(mensagem = MensagemPerfil.ERRO_FOTO) }
            }
        }
    }

    // ---------- Tema ----------
    fun onTemaChange(tema: TemaApp) {
        temaPrefs.salvar(tema)
        _estado.update { it.copy(tema = tema) }
    }

    // ---------- Diálogos ----------
    fun fecharDialogo() = _estado.update { it.copy(dialogo = DialogoPerfil.NENHUM, salvando = false) }

    fun abrirEditarDados() {
        val u = _estado.value.usuario ?: return
        _estado.update {
            it.copy(
                dialogo = DialogoPerfil.EDITAR_DADOS,
                editDiasParado = u.diasParado.toString(),
                diasParadoInvalido = false,
                editNomeLoja = u.nomeLoja,
                editGestor = u.nomeGestor,
                editCategoria = u.categoria,
                erroNomeLoja = null, erroGestor = null, erroCategoria = null,
            )
        }
    }

    fun onEditNomeLojaChange(v: String) = _estado.update { it.copy(editNomeLoja = v, erroNomeLoja = null) }
    fun onEditGestorChange(v: String) = _estado.update { it.copy(editGestor = v, erroGestor = null) }
    fun onEditCategoriaChange(v: String) = _estado.update { it.copy(editCategoria = v, erroCategoria = null) }

    fun onEditDiasParadoChange(v: String) {
        if (v.all { it.isDigit() }) _estado.update { it.copy(editDiasParado = v, diasParadoInvalido = false) }
    }

    // Valida e grava os dados da loja (funciona offline).
    fun salvarDados() {
        val atual = sessaoAtual() ?: return
        val nome = _estado.value.editNomeLoja.trim()
        val categoria = _estado.value.editCategoria.trim()
        val dias = _estado.value.editDiasParado.toIntOrNull()?.takeIf { it > 0 }
        if (nome.isEmpty() || categoria.isEmpty() || dias == null) {
            _estado.update {
                it.copy(
                    nomeLojaVazio = nome.isEmpty(),
                    categoriaVazia = categoria.isEmpty(),
                    diasParadoInvalido = dias == null,
                )
            }
            return
        }
        lojas.atualizar(atual.lojaId, nome, categoria, dias)
        _estado.update { it.copy(dialogo = DialogoPerfil.NENHUM, mensagem = MensagemPerfil.DADOS_SALVOS) }
    }

    fun abrirAlterarSenha() {
        _estado.update {
            it.copy(
                dialogo = DialogoPerfil.ALTERAR_SENHA,
                senhaAtual = "", senhaNova = "", senhaConfirmar = "",
                erroSenhaAtual = null, erroSenhaNova = null, erroSenhaConfirmar = null,
            )
        }
    }

    fun onSenhaAtualChange(v: String) = _estado.update { it.copy(senhaAtual = v, erroSenhaAtual = null) }
    fun onSenhaNovaChange(v: String) = _estado.update { it.copy(senhaNova = v, erroSenhaNova = null) }
    fun onSenhaConfirmarChange(v: String) = _estado.update { it.copy(senhaConfirmar = v, erroSenhaConfirmar = null) }

    fun salvarSenha() {
        val id = usuarioId ?: return
        val s = _estado.value
        if (s.salvando) return

        val erroAtual = if (s.senhaAtual.isEmpty()) ErroPerfil.VAZIO else null
        val erroNova = when {
            s.senhaNova.isEmpty() -> ErroPerfil.VAZIO
            s.senhaNova.length < TAMANHO_MINIMO_SENHA -> ErroPerfil.SENHA_CURTA
            else -> null
        }
        val erroConfirmar = when {
            s.senhaConfirmar.isEmpty() -> ErroPerfil.VAZIO
            s.senhaConfirmar != s.senhaNova -> ErroPerfil.CONFIRMACAO_DIFERENTE
            else -> null
        }
        if (erroAtual != null || erroNova != null || erroConfirmar != null) {
            _estado.update {
                it.copy(erroSenhaAtual = erroAtual, erroSenhaNova = erroNova, erroSenhaConfirmar = erroConfirmar)
            }
            return
        }

        _estado.update { it.copy(salvando = true) }
        viewModelScope.launch {
            usuarioRepo.alterarSenha(id, s.senhaAtual, s.senhaNova).fold(
                onSuccess = { confere ->
                    if (confere) {
                        _estado.update {
                            it.copy(
                                salvando = false,
                                dialogo = DialogoPerfil.NENHUM,
                                mensagem = MensagemPerfil.SENHA_ALTERADA,
                            )
                        }
                    } else {
                        _estado.update { it.copy(salvando = false, erroSenhaAtual = ErroPerfil.SENHA_ATUAL_INCORRETA) }
                    }
                },
                onFailure = { _estado.update { it.copy(salvando = false, mensagem = MensagemPerfil.ERRO_SALVAR) } },
            )
        }
    }

    // ---------- Sair ----------
    fun pedirSair() = _estado.update { it.copy(dialogo = DialogoPerfil.SAIR) }

    // Sai da conta; a navegação volta ao login pelo estado da sessão.
    fun confirmarSair() {
        fecharDialogo()
        viewModelScope.launch { auth.sair() }
    }

    fun mensagemConsumida() = _estado.update { it.copy(mensagem = null) }

    private companion object {
        const val TAMANHO_MINIMO_SENHA = 4
    }
}
