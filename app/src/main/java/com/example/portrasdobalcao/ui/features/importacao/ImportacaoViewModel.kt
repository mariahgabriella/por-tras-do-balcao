package com.example.portrasdobalcao.ui.features.importacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.usecase.ImportarLegado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DialogoImportacao {
    data object Fechado : DialogoImportacao
    data class Perguntar(val quantidade: Int) : DialogoImportacao
    data object Importando : DialogoImportacao
    data class Concluida(val quantidade: Int) : DialogoImportacao
    data object Falhou : DialogoImportacao
}

data class ImportacaoUiState(
    // Mostra a opção no Perfil quando ainda há o que importar.
    val disponivel: Boolean = false,
    val dialogo: DialogoImportacao = DialogoImportacao.Fechado,
)

/*
 * O que faz: oferece e executa a importação dos produtos da v1.0.
 * Por que existe: Produtos e Perfil usam o mesmo fluxo.
 * O que quebra se sumir: não há como trazer os dados antigos.
 */
class ImportacaoViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val importarLegado: ImportarLegado,
) : ViewModel() {
    private val _estado = MutableStateFlow(ImportacaoUiState())
    val estado: StateFlow<ImportacaoUiState> = _estado.asStateFlow()

    // "Agora não" vale até o app ser aberto de novo.
    private var recusada = false

    // Só quem gere o catálogo pode criar produtos na loja.
    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    // Atualiza se a opção deve aparecer no Perfil.
    fun verificarDisponivel() {
        if (lojaAtual() == null) return
        viewModelScope.launch {
            val quantidade = importarLegado.quantidadeDisponivel()
            _estado.update { it.copy(disponivel = quantidade > 0) }
        }
    }

    // Pergunta sozinho só quando a loja ainda não tem produtos.
    fun oferecerSeLojaVazia() {
        val loja = lojaAtual() ?: return
        if (recusada) return
        viewModelScope.launch {
            val quantidade = importarLegado.quantidadeDisponivel()
            if (quantidade > 0 && importarLegado.lojaVazia(loja.lojaId)) perguntar(quantidade)
        }
    }

    // Aberta pelo menu do Perfil.
    fun abrir() {
        viewModelScope.launch {
            val quantidade = importarLegado.quantidadeDisponivel()
            if (quantidade > 0) perguntar(quantidade)
        }
    }

    private fun perguntar(quantidade: Int) =
        _estado.update { it.copy(dialogo = DialogoImportacao.Perguntar(quantidade)) }

    // Executa a importação uma vez por vez.
    fun importar() {
        val loja = lojaAtual() ?: return
        if (_estado.value.dialogo == DialogoImportacao.Importando) return
        _estado.update { it.copy(dialogo = DialogoImportacao.Importando) }
        viewModelScope.launch {
            val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
            val fim = when (val resultado = importarLegado(loja.lojaId, autor)) {
                is Resultado.Sucesso -> DialogoImportacao.Concluida(resultado.valor)
                is Resultado.Falha -> DialogoImportacao.Falhou
            }
            _estado.update { it.copy(dialogo = fim) }
            verificarDisponivel()
        }
    }

    // Fecha o diálogo e não pergunta de novo nesta execução.
    fun fechar() {
        recusada = true
        _estado.update { it.copy(dialogo = DialogoImportacao.Fechado) }
    }
}
