package com.example.portrasdobalcao.ui.features.inventario

import androidx.compose.material.icons.automirrored.outlined.List
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.usecase.ConcluirInventario
import com.example.portrasdobalcao.domain.usecase.RevisaoInventario
import com.example.portrasdobalcao.domain.usecase.revisarInventario
import com.example.portrasdobalcao.ui.mensagemRes
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Inventario
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.repository.InventarioRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.usecase.combinaCom
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
import com.example.portrasdobalcao.ui.UiState
import com.example.portrasdobalcao.ui.observarDaLoja
import com.example.portrasdobalcao.util.normalizar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Espera entre a última tecla e a gravação.
private const val ESPERA_PARA_GRAVAR_MS = 700L

data class ItemContagem(val produto: Produto, val contado: String)

data class Contagem(
    val inventario: Inventario,
    val itens: List<ItemContagem>,
    // Todos os produtos com estoque próprio, para o leitor e a conclusão.
    val todos: List<Produto>,
)

data class ContagemUiState(
    val tela: UiState<Contagem> = UiState.Carregando,
    val busca: String = "",
    @StringRes val mensagem: Int? = null,
    // Preenchido enquanto a confirmação está aberta.
    val revisao: RevisaoInventario? = null,
)

private data class Dados(val inventario: Inventario?, val produtos: List<Produto>)

/*
 * O que faz: controla a digitação das quantidades contadas.
 * Por que existe: a contagem é salva enquanto a pessoa digita.
 * O que quebra se sumir: não há como contar o estoque.
 */
class ContagemViewModel(
    private val sessao: SessaoRepository,
    private val auth: GoogleAuthRepository,
    private val concluirInventario: ConcluirInventario,
    private val inventarios: InventarioRepository,
    produtos: ProdutoRepository,
    private val inventarioId: String,
) : ViewModel() {
    private val tentativa = MutableStateFlow(0)
    private val busca = MutableStateFlow("")
    private val mensagem = MutableStateFlow<Int?>(null)
    private val revisao = MutableStateFlow<RevisaoInventario?>(null)

    // Texto digitado agora, que vale mais que o valor salvo.
    private val digitado = MutableStateFlow(emptyMap<String, String>())
    private val aGravar = mutableMapOf<String, Int?>()
    private var gravacao: Job? = null

    private val dados = sessao.observarDaLoja(tentativa) { loja ->
        combine(
            inventarios.observar(loja.lojaId, inventarioId),
            produtos.observarAtivos(loja.lojaId),
        ) { inventario, lista -> Dados(inventario, semAgrupadores(lista)) }
    }

    val estado: StateFlow<ContagemUiState> =
        combine(combine(dados, busca, digitado, ::montar), mensagem, revisao) { base, aviso, aberta ->
            base.copy(mensagem = aviso, revisao = aberta)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ContagemUiState())

    private fun montar(
        dados: UiState<Dados>,
        texto: String,
        digitos: Map<String, String>,
    ): ContagemUiState {
        val tela: UiState<Contagem> = when (dados) {
            is UiState.Erro -> dados
            is UiState.Sucesso -> {
                val inventario = dados.itens.inventario
                if (inventario == null) {
                    UiState.Vazio
                } else {
                    // Sem busca, aparecem os produtos do local e os já contados.
                    val itens = dados.itens.produtos
                        .filter { p ->
                            val doLocal = inventario.localId in p.estoquePorLocal
                            val contado = p.id in inventario.contagens || p.id in digitos
                            when {
                                !inventario.aberto -> contado
                                texto.isNotBlank() -> p.combinaCom(texto)
                                else -> doLocal || contado
                            }
                        }
                        .sortedBy { normalizar(it.nome) }
                        .map { p ->
                            val salvo = inventario.contagens[p.id]?.toString().orEmpty()
                            ItemContagem(p, digitos[p.id] ?: salvo)
                        }
                    UiState.Sucesso(Contagem(inventario, itens, dados.itens.produtos))
                }
            }
            else -> UiState.Carregando
        }
        return ContagemUiState(tela, texto)
    }

    private fun contagemAberta(): Contagem? =
        (estado.value.tela as? UiState.Sucesso)?.itens?.takeIf { it.inventario.aberto }

    private fun lojaAtual() = (sessao.estado.value as? EstadoSessao.ComLoja)?.takeIf { it.papel.podeGerirCatalogo() }

    fun onBuscaChange(texto: String) {
        busca.value = texto
    }

    // Guarda o que foi digitado e agenda a gravação.
    fun onContadoChange(produtoId: String, texto: String) {
        if (contagemAberta() == null || !texto.all { it.isDigit() }) return
        digitado.update { it + (produtoId to texto) }
        aGravar[produtoId] = texto.toIntOrNull()
        gravacao?.cancel()
        gravacao = viewModelScope.launch {
            delay(ESPERA_PARA_GRAVAR_MS)
            gravarAgora()
        }
    }

    // Cada leitura soma 1 ao produto lido.
    fun onCodigoLido(codigo: String) {
        val atual = contagemAberta() ?: return
        // Procura em todos os produtos, não só nos que estão na tela.
        val produto = atual.todos.firstOrNull { it.codigoBarras == codigo }
        if (produto == null) {
            mensagem.value = R.string.inventario_codigo_desconhecido
            return
        }
        val antes = digitado.value[produto.id]?.toIntOrNull() ?: atual.inventario.contagens[produto.id] ?: 0
        onContadoChange(produto.id, (antes + 1).toString())
    }

    // Também usado ao sair da tela, para não perder as últimas teclas.
    fun gravarAgora() {
        val loja = lojaAtual() ?: return
        if (aGravar.isEmpty()) return
        inventarios.salvarContagens(loja.lojaId, inventarioId, aGravar.toMap())
        aGravar.clear()
    }

    // Monta a lista de divergências com o que acabou de ser digitado.
    fun abrirRevisao() {
        val atual = contagemAberta() ?: return
        revisao.value = revisarInventario(comDigitados(atual.inventario), atual.todos)
    }

    fun fecharRevisao() {
        revisao.value = null
    }

    // Aplica os ajustes usando o saldo mais recente.
    fun concluir() {
        val loja = lojaAtual() ?: return
        val atual = contagemAberta() ?: return
        gravacao?.cancel()
        gravarAgora()
        val inventario = comDigitados(atual.inventario)
        val divergencias = revisarInventario(inventario, atual.todos).divergencias
        val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
        val resultado = concluirInventario(loja.lojaId, autor, inventario, divergencias)
        fecharRevisao()
        mensagem.value = when (resultado) {
            is Resultado.Sucesso -> R.string.inventario_concluido_aviso
            is Resultado.Falha -> resultado.erro.mensagemRes()
        }
    }

    // Junta o que está salvo com o que acabou de ser digitado.
    private fun comDigitados(inventario: Inventario): Inventario {
        val contagens = inventario.contagens.toMutableMap()
        digitado.value.forEach { (id, texto) ->
            val quantidade = texto.toIntOrNull()
            if (quantidade == null) contagens.remove(id) else contagens[id] = quantidade
        }
        return inventario.copy(contagens = contagens)
    }

    fun mensagemConsumida() {
        mensagem.value = null
    }

    fun tentarDeNovo() {
        tentativa.value++
    }

    override fun onCleared() {
        gravarAgora()
    }
}
