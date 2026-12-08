package com.example.portrasdobalcao.ui.features.perfil

import com.example.portrasdobalcao.domain.usecase.totalInvestido
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import kotlinx.coroutines.withContext
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.data.prefs.TemaApp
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
    val diasParado: Int = 60,
) {
    /** Primeira letra das duas primeiras palavras do nome da loja. */
    val iniciais: String
        get() = nomeLoja.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
            .joinToString("") { it.first().uppercase() }
}

enum class DialogoPerfil { NENHUM, EDITAR_DADOS, SAIR, SAIR_DA_LOJA, EXCLUIR_CONTA }
enum class MensagemPerfil { DADOS_SALVOS, ERRO_SALVAR, DONO_PRECISA_PASSAR, ERRO_EXCLUIR }

data class PerfilUiState(
    val carregando: Boolean = true,
    val erro: Boolean = false,
    val usuario: UsuarioUi? = null,
    val papel: Papel = Papel.FUNCIONARIO,
    val totalProdutos: Int = 0,
    val totalInvestidoCentavos: Long = 0,
    val tema: TemaApp = TemaApp.SISTEMA,
    val dialogo: DialogoPerfil = DialogoPerfil.NENHUM,
    // editar dados da loja
    val editNomeLoja: String = "",
    val editCategoria: String = "",
    val nomeLojaVazio: Boolean = false,
    val categoriaVazia: Boolean = false,
    val editDiasParado: String = "",
    val diasParadoInvalido: Boolean = false,
    val mensagem: MensagemPerfil? = null,
    // Excluindo a conta: a tela mostra só o carregando até terminar.
    val ocupado: Boolean = false,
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
    private val equipe: EquipeRepository,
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
            combine(lojas.observar(atual.lojaId), produtoRepo.observarAtivos(atual.lojaId)) { loja, itens -> loja to itens }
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
                            totalProdutos = semAgrupadores(itens).size,
                            totalInvestidoCentavos = totalInvestido(itens),
                        )
                    }
                }
        }
    }

    fun tentarDeNovo() = observar()

    // Salva a escolha; a tela se atualiza pelo Flow das preferências.
    fun onTemaChange(tema: TemaApp) {
        viewModelScope.launch { preferencias.salvarTema(tema) }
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
                editDiasParado = u.diasParado.toString(),
                diasParadoInvalido = false,
                nomeLojaVazio = false,
                categoriaVazia = false,
            )
        }
    }

    fun onEditNomeLojaChange(v: String) = _estado.update { it.copy(editNomeLoja = v, nomeLojaVazio = false) }
    fun onEditCategoriaChange(v: String) = _estado.update { it.copy(editCategoria = v, categoriaVazia = false) }

    fun onEditDiasParadoChange(v: String) {
        if (v.all { it.isDigit() }) _estado.update { it.copy(editDiasParado = v, diasParadoInvalido = false) }
    }

    // Valida e grava nome e categoria da loja (funciona offline).
    fun salvarDados() {
        val atual = sessaoAtual() ?: return
        val nome = _estado.value.editNomeLoja.trim()
        val categoria = _estado.value.editCategoria.trim()
        val dias = _estado.value.editDiasParado.toIntOrNull()?.takeIf { it > 0 }
        if (nome.isEmpty() || categoria.isEmpty() || dias == null) {
            _estado.update {
                it.copy(nomeLojaVazio = nome.isEmpty(), categoriaVazia = categoria.isEmpty(), diasParadoInvalido = dias == null)
            }
            return
        }
        lojas.atualizar(atual.lojaId, nome, categoria, dias)
        _estado.update { it.copy(dialogo = DialogoPerfil.NENHUM, mensagem = MensagemPerfil.DADOS_SALVOS) }
    }

    // ── Sair ──
    fun pedirSair() = _estado.update { it.copy(dialogo = DialogoPerfil.SAIR) }

    // Sai da conta; a navegação volta ao login pelo estado da sessão.
    fun confirmarSair() {
        fecharDialogo()
        viewModelScope.launch { auth.sair() }
    }

    // ── Sair da loja e excluir a conta ──
    // O dono só pode sair se houver outro dono; senão a loja ficaria sem ninguém que a administre.
    private fun pedir(dialogo: DialogoPerfil) {
        val atual = sessaoAtual() ?: return
        viewModelScope.launch {
            if (atual.papel == Papel.DONO) {
                val membros = equipe.observarMembros(atual.lojaId).first()
                val outroDono = membros.any { it.papel == Papel.DONO && it.uid != atual.uid }
                if (!outroDono) {
                    _estado.update { it.copy(mensagem = MensagemPerfil.DONO_PRECISA_PASSAR) }
                    return@launch
                }
            }
            _estado.update { it.copy(dialogo = dialogo) }
        }
    }

    fun pedirSairDaLoja() = pedir(DialogoPerfil.SAIR_DA_LOJA)

    fun pedirExcluirConta() = pedir(DialogoPerfil.EXCLUIR_CONTA)

    // Sai da loja; a sessão passa a "sem loja" e a navegação leva à tela de criar ou entrar.
    fun confirmarSairDaLoja() {
        val atual = sessaoAtual() ?: return
        fecharDialogo()
        equipe.sairDaLoja(atual.lojaId, atual.uid)
    }

    // Confirma a identidade, apaga os dados da pessoa e exclui a conta. A ordem importa: se a
    // confirmação falhar nada foi apagado. Ao fim, o login some e a navegação volta ao início.
    fun confirmarExcluirConta(activity: Activity) {
        val atual = sessaoAtual() ?: return
        fecharDialogo()
        _estado.update { it.copy(ocupado = true) }
        viewModelScope.launch {
            val identidade = auth.confirmarIdentidade(activity)
            val resultado = when {
                identidade is Resultado.Falha -> identidade
                // Depois de apagar os dados a sessão vira "sem loja" e a navegação descarta esta tela,
                // cancelando a coroutine. NonCancellable garante que a conta seja excluída até o fim.
                else -> withContext(NonCancellable) {
                    when (val dados = equipe.apagarDadosDoUsuario(atual.uid, atual.lojaId)) {
                        is Resultado.Falha -> dados
                        is Resultado.Sucesso -> auth.excluirConta()
                    }
                }
            }
            val cancelou = (resultado as? Resultado.Falha)?.erro == ErroApp.Cancelado
            _estado.update {
                it.copy(
                    ocupado = false,
                    mensagem = if (resultado is Resultado.Falha && !cancelou) MensagemPerfil.ERRO_EXCLUIR else null,
                )
            }
        }
    }

    fun mensagemConsumida() = _estado.update { it.copy(mensagem = null) }
}
