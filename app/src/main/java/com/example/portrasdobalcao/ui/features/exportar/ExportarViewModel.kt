package com.example.portrasdobalcao.ui.features.exportar

import com.example.portrasdobalcao.util.normalizar
import com.example.portrasdobalcao.data.arquivos.PdfRelatorio
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.domain.model.DadosPdfRelatorio
import com.example.portrasdobalcao.domain.model.MIME_PDF
import com.example.portrasdobalcao.domain.usecase.relatorioPorCategoria
import com.example.portrasdobalcao.domain.usecase.semAgrupadores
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

enum class Exportacao { PRODUTOS_CSV, MOVIMENTOS_CSV, VENDAS_CSV, RELATORIO_CSV, RELATORIO_PDF, PRODUTOS_PDF }

data class ExportarUiState(
    val periodo: EscolhaPeriodo = EscolhaPeriodo(OpcaoPeriodo.TRINTA_DIAS),
    val gerando: Boolean = false,
    val arquivo: ArquivoGerado? = null,
    @StringRes val erro: Int? = null,
)

// O arquivo antes de ir para o cache.
private class Conteudo(val nome: String, val mime: String, val conteudo: ByteArray)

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
    private val lojas: LojaRepository,
    private val pdf: PdfRelatorio,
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
                val pronto = montar(loja.lojaId, tipo, periodo)
                arquivos.gravar(pronto.nome, pronto.mime, pronto.conteudo)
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
    private suspend fun montar(lojaId: String, tipo: Exportacao, periodo: Periodo): Conteudo =
        when (tipo) {
            Exportacao.PRODUTOS_CSV -> {
                val nomes = categorias.observar(lojaId).first().associate { it.id to it.nome }
                csv("produtos.csv", CsvExportador.produtos(produtos.observarAtivos(lojaId).first(), nomes))
            }
            Exportacao.MOVIMENTOS_CSV -> {
                val lidos = movimentos.observarDesde(lojaId, periodo.inicio ?: 0).first()
                    .filter { periodo.fim == null || it.criadoEm < periodo.fim }
                csv("movimentacoes.csv", CsvExportador.movimentos(lidos, locais.observar(lojaId).first()))
            }
            Exportacao.VENDAS_CSV -> {
                val nomes = equipe.observarMembros(lojaId).first().associate { it.uid to it.nome }
                val lidas = vendas.observarDoPeriodo(lojaId, periodo).first().sortedBy { it.criadoEm }
                csv("vendas.csv", CsvExportador.vendas(lidas, nomes))
            }
            Exportacao.RELATORIO_CSV -> {
                val investido = totalInvestido(produtos.observarAtivos(lojaId).first())
                val resumo = resumirVendas(vendas.observarDoPeriodo(lojaId, periodo).first())
                csv("relatorio.csv", CsvExportador.relatorio(investido, resumo))
            }
            Exportacao.RELATORIO_PDF -> Conteudo("relatorio.pdf", MIME_PDF, pdf.relatorio(dados(lojaId, periodo)))
            Exportacao.PRODUTOS_PDF -> {
                val nomes = categorias.observar(lojaId).first().associate { it.id to it.nome }
                val lista = semAgrupadores(produtos.observarAtivos(lojaId).first())
                    .sortedBy { normalizar(it.nome) }
                Conteudo("produtos.pdf", MIME_PDF, pdf.listaDeProdutos(nomeDaLoja(lojaId), lista, nomes))
            }
        }

    private fun csv(nome: String, texto: String) = Conteudo(nome, MIME_CSV, texto.toByteArray(Charsets.UTF_8))

    private suspend fun nomeDaLoja(lojaId: String) = lojas.observar(lojaId).first()?.nome.orEmpty()

    private suspend fun dados(lojaId: String, periodo: Periodo): DadosPdfRelatorio {
        val ativos = produtos.observarAtivos(lojaId).first()
        val arquivados = produtos.observarArquivados(lojaId).first()
        val nomes = categorias.observar(lojaId).first().associate { it.id to it.nome }
        val doPeriodo = vendas.observarDoPeriodo(lojaId, periodo).first()
        return DadosPdfRelatorio(
            loja = nomeDaLoja(lojaId),
            periodo = periodo,
            investidoCentavos = totalInvestido(ativos),
            resumo = resumirVendas(doPeriodo),
            categorias = relatorioPorCategoria(ativos + arquivados, doPeriodo)
                .map { nomes[it.categoriaId].orEmpty() to it },
            produtos = semAgrupadores(ativos).sortedByDescending { it.valorInvestidoCentavos },
        )
    }
}
