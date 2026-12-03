package com.example.portrasdobalcao.ui.features.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.data.prefs.TemaApp
import com.example.portrasdobalcao.data.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Papel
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
    val nomeUsuario: String,
    val categoria: String,
    val fotoUrl: String?,
) {
    /** Primeira letra das duas primeiras palavras do nome da loja. */
    val iniciais: String
        get() = nomeLoja.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
            .joinToString("") { it.first().uppercase() }
}

enum class DialogoPerfil { NENHUM, EDITAR_DADOS, SAIR }
enum class MensagemPerfil { DADOS_SALVOS, ERRO_SALVAR }

data class PerfilUiState(
    val carregando: Boolean = true,
    val erro: Boolean = false,
    val usuario: UsuarioUi? = null,
    val papel: Papel = Papel.FUNCIONARIO,
    val totalProdutos: Int = 0,
    val totalInvestido: Double = 0.0,
    val tema: TemaApp = TemaApp.SISTEMA,
    val dialogo: DialogoPerfil = DialogoPerfil.NENHUM,
    // editar dados da loja
    val editNomeLoja: String = "",
    val editCategoria: String = "",
    val nomeLojaVazio: Boolean = false,
    val categoriaVazia: Boolean = false,
    val mensagem: MensagemPerfil? = null,
)

/*
 * O que faz: junta loja, conta e preferências para a tela de Perfil.
 * Por que existe: a tela só desenha o estado.
 * O que quebra se sumir: o Perfil não abre.
 */
class PerfilViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val lojas: LojaRepository,
    private val produtoRepo: ProdutoRepository,
    private val preferencias: PreferenciasRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    private var job: Job? = null

    init {
        observar()
        // Mantém o seletor de tema igual ao que está salvo.
        viewModelScope.launch {
            preferencias.tema.collect { tema -> _estado.update { it.copy(tema = tema) } }
        }
    }

    // Quem está logado e em qual loja; null durante a saída.
    private fun sessaoAtual() = sessao.estado.value as? EstadoSessao.ComLoja

    private fun observar() {
        val atual = sessaoAtual() ?: return
        job?.cancel()
        _estado.update { it.copy(carregando = true, erro = false, papel = atual.papel) }
        job = viewModelScope.launch {
            combine(lojas.observar(atual.lojaId), produtoRepo.observarItens()) { loja, itens -> loja to itens }
                .catch { _estado.update { s -> s.copy(carregando = false, erro = true) } }
                .collect { (loja, itens) ->
                    val conta = auth.usuarioAtual
                    _estado.update {
                        it.copy(
                            carregando = false,
                            erro = loja == null,
                            usuario = loja?.let { l ->
                                UsuarioUi(l.nome, conta?.nome.orEmpty(), l.categoria, conta?.fotoUrl)
                            },
                            totalProdutos = itens.size,
                            totalInvestido = itens.sumOf { i -> i.subtotal },
                        )
                    }
                }
        }
    }

    fun tentarDeNovo() = observar()

    // Salva a escolha; a tela se atualiza pelo Flow das preferências.
    fun onTemaChange(tema: TemaApp) {
        temaPrefs.salvar(tema)
        _estado.update { it.copy(tema = tema) }
    }

    // ── Diálogos ──
    fun fecharDialogo() = _estado.update { it.copy(dialogo = DialogoPerfil.NENHUM) }

    fun abrirEditarDados() {
        val u = _estado.value.usuario ?: return
        _estado.update {
            it.copy(
                dialogo = DialogoPerfil.EDITAR_DADOS,
                editNomeLoja = u.nomeLoja,
                editCategoria = u.categoria,
                nomeLojaVazio = false,
                categoriaVazia = false,
            )
        }
    }

    fun onEditNomeLojaChange(v: String) = _estado.update { it.copy(editNomeLoja = v, nomeLojaVazio = false) }
    fun onEditCategoriaChange(v: String) = _estado.update { it.copy(editCategoria = v, categoriaVazia = false) }

    // Valida e grava nome e categoria da loja (funciona offline).
    fun salvarDados() {
        val atual = sessaoAtual() ?: return
        val nome = _estado.value.editNomeLoja.trim()
        val categoria = _estado.value.editCategoria.trim()
        if (nome.isEmpty() || categoria.isEmpty()) {
            _estado.update { it.copy(nomeLojaVazio = nome.isEmpty(), categoriaVazia = categoria.isEmpty()) }
            return
        }
        lojas.atualizar(atual.lojaId, nome, categoria)
        _estado.update { it.copy(dialogo = DialogoPerfil.NENHUM, mensagem = MensagemPerfil.DADOS_SALVOS) }
    }

    // ── Sair ──
    fun pedirSair() = _estado.update { it.copy(dialogo = DialogoPerfil.SAIR) }

    fun mensagemConsumida() = _estado.update { it.copy(mensagem = null) }
}
