package com.example.portrasdobalcao.ui.features.equipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Membro
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.podeGerirEquipe
import com.example.portrasdobalcao.ui.esperarLoja
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipeUiState(
    val carregando: Boolean = true,
    val erro: Boolean = false,
    val membros: List<Membro> = emptyList(),
    val papelDoConvite: Papel = Papel.FUNCIONARIO,
    val codigo: String? = null,
    val removendo: Membro? = null,
    // Aviso depois de trocar o papel de alguém; a tela mostra e consome.
    val papelMudado: Pair<String, Papel>? = null,
)

/*
 * O que faz: lista a equipe, muda papéis, remove membros e gera convites.
 * Por que existe: só o dono administra quem usa a loja.
 * O que quebra se sumir: não há como convidar ninguém.
 */
class EquipeViewModel(
    private val sessao: SessaoRepository,
    private val equipe: EquipeRepository,
) : ViewModel() {
    // Só o dono chega nesta tela; se não for, nada é carregado.
    private var atual: EstadoSessao.ComLoja? = null
    private var leitura: Job? = null

    private val _estado = MutableStateFlow(EquipeUiState())
    val estado: StateFlow<EquipeUiState> = _estado.asStateFlow()

    init {
        carregar()
    }

    // Espera a sessão (até 10 s) e lê a equipe; sem loja ou sem permissão, mostra o erro.
    private fun carregar() {
        leitura?.cancel()
        _estado.update { it.copy(carregando = true, erro = false) }
        leitura = viewModelScope.launch {
            val loja = sessao.esperarLoja()?.takeIf { it.papel.podeGerirEquipe() }
            atual = loja
            if (loja == null) {
                _estado.update { it.copy(carregando = false, erro = true) }
                return@launch
            }
            equipe.observarMembros(loja.lojaId)
                .catch { _estado.update { it.copy(carregando = false, erro = true) } }
                .collect { lista -> _estado.update { it.copy(carregando = false, membros = lista) } }
        }
    }

    fun tentarDeNovo() = carregar()

    fun mudarPapel(membro: Membro, papel: Papel) {
        val loja = atual ?: return
        equipe.mudarPapel(loja.lojaId, membro.uid, papel)
        _estado.update { it.copy(papelMudado = membro.nome to papel) }
    }

    fun avisoConsumido() = _estado.update { it.copy(papelMudado = null) }

    fun pedirRemocao(membro: Membro) = _estado.update { it.copy(removendo = membro) }
    fun cancelarRemocao() = _estado.update { it.copy(removendo = null) }

    fun confirmarRemocao() {
        val loja = atual ?: return
        val membro = _estado.value.removendo ?: return
        equipe.remover(loja.lojaId, membro.uid)
        cancelarRemocao()
    }

    fun onPapelDoConviteChange(papel: Papel) = _estado.update { it.copy(papelDoConvite = papel) }

    // Gera um código novo com o papel escolhido.
    fun gerarConvite() {
        val loja = atual ?: return
        val codigo = equipe.gerarConvite(loja.lojaId, _estado.value.papelDoConvite, loja.uid)
        _estado.update { it.copy(codigo = codigo) }
    }

    // Apaga o código mostrado para ele parar de valer.
    fun apagarConvite() {
        val codigo = _estado.value.codigo ?: return
        equipe.apagarConvite(codigo)
        _estado.update { it.copy(codigo = null) }
    }
}
