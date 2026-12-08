package com.example.portrasdobalcao.ui.features.importarcsv

import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.ModoImportacao
import com.example.portrasdobalcao.domain.model.ResumoImportacao
import com.example.portrasdobalcao.domain.podeGerirCatalogo
import com.example.portrasdobalcao.domain.usecase.ImportarCsv
import kotlin.coroutines.cancellation.CancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portrasdobalcao.data.arquivos.CsvImportador
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.ArquivoGerado
import com.example.portrasdobalcao.domain.model.LeituraCsv
import com.example.portrasdobalcao.domain.model.MIME_CSV
import com.example.portrasdobalcao.domain.model.ProblemaArquivo
import com.example.portrasdobalcao.domain.repository.ArquivoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ImportarCsvUiState(
    val lendo: Boolean = false,
    // Resultado da prévia; nulo enquanto nenhum arquivo foi escolhido.
    val leitura: LeituraCsv? = null,
    val modelo: ArquivoGerado? = null,
    val modo: ModoImportacao = ModoImportacao.SO_NOVOS,
    val gravando: Boolean = false,
    // Preenchido depois do botão Importar.
    val resumo: ResumoImportacao? = null,
    val falhou: Boolean = false,
)

/*
 * O que faz: lê o arquivo escolhido e prepara a prévia.
 * Por que existe: é a lógica da tela de importar produtos.
 * O que quebra se sumir: a tela de importação não funciona.
 */
class ImportarCsvViewModel(
    private val sessao: SessaoRepository,
    private val arquivos: ArquivoRepository,
    private val importarCsv: ImportarCsv,
    private val auth: GoogleAuthRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(ImportarCsvUiState())
    val estado: StateFlow<ImportarCsvUiState> = _estado.asStateFlow()

    // Primeira etapa: só lê e valida, sem gravar.
    fun escolher(origem: String) {
        _estado.update { it.copy(lendo = true, leitura = null, resumo = null, falhou = false) }
        viewModelScope.launch {
            val leitura = when (val lido = arquivos.ler(origem)) {
                is Resultado.Sucesso -> withContext(Dispatchers.Default) { CsvImportador.ler(lido.valor) }
                is Resultado.Falha -> LeituraCsv.Recusado(ProblemaArquivo.ILEGIVEL)
            }
            _estado.update { it.copy(lendo = false, leitura = leitura) }
        }
    }

    fun onModoChange(modo: ModoImportacao) = _estado.update { it.copy(modo = modo) }

    // Segunda etapa: grava só as linhas válidas da prévia.
    fun importar() {
        val loja = sessao.estado.value as? EstadoSessao.ComLoja ?: return
        val lido = _estado.value.leitura as? LeituraCsv.Lido ?: return
        if (!loja.papel.podeGerirCatalogo() || _estado.value.gravando) return
        _estado.update { it.copy(gravando = true, falhou = false) }
        viewModelScope.launch {
            val resumo = try {
                val autor = Autor(loja.uid, auth.usuarioAtual?.nome.orEmpty())
                importarCsv(loja.lojaId, autor, lido.validas, _estado.value.modo)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            // Sem a prévia, o mesmo arquivo não é importado duas vezes por engano.
            _estado.update {
                it.copy(
                    gravando = false,
                    resumo = resumo,
                    falhou = resumo == null,
                    leitura = if (resumo == null) it.leitura else null,
                )
            }
        }
    }

    fun baixarModelo() {
        viewModelScope.launch {
            val conteudo = CsvImportador.modelo().toByteArray(Charsets.UTF_8)
            val gravado = arquivos.gravar("modelo_produtos.csv", MIME_CSV, conteudo)
            if (gravado is Resultado.Sucesso) _estado.update { it.copy(modelo = gravado.valor) }
        }
    }

    fun fecharModelo() = _estado.update { it.copy(modelo = null) }
}
