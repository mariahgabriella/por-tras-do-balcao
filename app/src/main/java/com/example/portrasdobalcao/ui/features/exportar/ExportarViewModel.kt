package com.example.portrasdobalcao.ui.features.exportar

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.data.arquivos.CsvExportador
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.ArquivoGerado
import com.example.portrasdobalcao.domain.model.EscolhaPeriodo
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.MIME_CSV
import com.example.portrasdobalcao.domain.model.OpcaoPeriodo
import com.example.portrasdobalcao.domain.model.Periodo
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.domain.repository.ArquivoRepository
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.MovimentoRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.example.portrasdobalcao.domain.usecase.calcularPeriodo
import com.example.portrasdobalcao.domain.usecase.resumirVendas
import com.example.portrasdobalcao.domain.usecase.totalInvestido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

enum class Exportacao { PRODUTOS_CSV, MOVIMENTOS_CSV, VENDAS_CSV, RELATORIO_CSV }

data class ExportarUiState(
    val periodo: EscolhaPeriodo = EscolhaPeriodo(OpcaoPeriodo.TRINTA_DIAS),
    val gerando: Boolean = false,
    val arquivo: ArquivoGerado? = null,
    @StringRes val erro: Int? = null,
)

/*
 * O que faz: junta os dados e gera o arquivo escolhido.
 * Por que existe: é a lógica da tela Exportar.
 * O que quebra se sumir: não há como exportar.
 */
class ExportarViewModel(
    private val sessao: SessaoRepository,
    private val produtos: ProdutoRepository,
    private val categorias: CategoriaRepository,
    private val locais: LocalRepository,
    private val movimentos: MovimentoRepository,
    private val vendas: VendaRepository,
    private val equipe: EquipeRepository,
    private val arquivos: ArquivoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(ExportarUiState())
    val estado: StateFlow<ExportarUiState> = _estado.asStateFlow()

    fun onPeriodoChange(periodo: EscolhaPeriodo) = _estado.update { it.copy(periodo = periodo) }

    fun fecharArquivo() = _estado.update { it.copy(arquivo = null) }

    // Os arquivos têm custo, então só quem vê custo exporta.
    fun gerar(tipo: Exportacao) {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return
        if (!loja.papel.podeVerCusto() || _estado.value.gerando) return
        val periodo = calcularPeriodo(_estado.value.periodo)
        _estado.update { it.copy(gerando = true, erro = null) }
        viewModelScope.launch {
            val resultado = try {
                val (nome, csv) = montar(loja.lojaId, tipo, periodo)
                arquivos.gravar(nome, MIME_CSV, csv.toByteArray(Charsets.UTF_8))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _estado.update {
                val pronto = (resultado as? Resultado.Sucesso)?.valor
                val erro = if (pronto == null) R.string.arquivo_erro else null
                it.copy(gerando = false, arquivo = pronto, erro = erro)
            }
        }
    }

    // Lê o estado atual (do cache, se estiver offline) e monta o texto.
    private suspend fun montar(lojaId: String, tipo: Exportacao, periodo: Periodo): Pair<String, String> =
        when (tipo) {
            Exportacao.PRODUTOS_CSV -> {
                val nomes = categorias.observar(lojaId).first().associate { it.id to it.nome }
                "produtos.csv" to CsvExportador.produtos(produtos.observarAtivos(lojaId).first(), nomes)
            }
            Exportacao.MOVIMENTOS_CSV -> {
                val lidos = movimentos.observarDesde(lojaId, periodo.inicio ?: 0).first()
                    .filter { periodo.fim == null || it.criadoEm < periodo.fim }
                "movimentacoes.csv" to CsvExportador.movimentos(lidos, locais.observar(lojaId).first())
            }
            Exportacao.VENDAS_CSV -> {
                val nomes = equipe.observarMembros(lojaId).first().associate { it.uid to it.nome }
                val lidas = vendas.observarDoPeriodo(lojaId, periodo).first().sortedBy { it.criadoEm }
                "vendas.csv" to CsvExportador.vendas(lidas, nomes)
            }
            Exportacao.RELATORIO_CSV -> {
                val investido = totalInvestido(produtos.observarAtivos(lojaId).first())
                val resumo = resumirVendas(vendas.observarDoPeriodo(lojaId, periodo).first())
                "relatorio.csv" to CsvExportador.relatorio(investido, resumo)
            }
        }
}
