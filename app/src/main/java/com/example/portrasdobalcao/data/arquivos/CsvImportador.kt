package com.example.portrasdobalcao.data.arquivos

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.LeituraCsv
import com.example.portrasdobalcao.domain.model.LinhaComErro
import com.example.portrasdobalcao.domain.model.LinhaImportada
import com.example.portrasdobalcao.domain.model.MotivoErro
import com.example.portrasdobalcao.domain.model.ProblemaArquivo
import com.example.portrasdobalcao.domain.model.Unidade
import com.example.portrasdobalcao.util.normalizar
import com.example.portrasdobalcao.util.parseCentavos
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException

const val LINHAS_MAXIMAS_CSV = 2000

/*
 * O que faz: lê e valida um CSV de produtos, sem gravar nada.
 * Por que existe: erro de planilha precisa aparecer antes da importação.
 * O que quebra se sumir: não há como trazer produtos de uma planilha.
 */
object CsvImportador {

    // Um registro do arquivo e a linha em que ele começa.
    private data class Registro(val linha: Int, val campos: List<String>)

    // Cabeçalho e uma linha de exemplo, no formato que a leitura aceita.
    fun modelo(): String = montarCsv(
        ColunaProduto.todas,
        listOf(
            listOf("CAF-500", "7891000000000", "Café 500 g", "Mercearia", "PCT", "12,50", "18,90", "10", "3"),
        ),
    )

    fun ler(bytes: ByteArray): LeituraCsv {
        val texto = decodificar(bytes) ?: return recusar(ProblemaArquivo.NAO_UTF8)
        val cabecalho = texto.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
        // O separador é o que mais aparece no cabeçalho.
        val separador = if (cabecalho.count { it == ';' } >= cabecalho.count { it == ',' }) ';' else ','
        val registros = separar(texto, separador).filter { r -> r.campos.any { it.isNotBlank() } }
        if (registros.isEmpty()) return recusar(ProblemaArquivo.VAZIO)

        val colunas = registros.first().campos.map { normalizar(it) }
        if (ColunaProduto.NOME !in colunas || ColunaProduto.CUSTO !in colunas) {
            return recusar(ProblemaArquivo.SEM_COLUNAS)
        }
        val dados = registros.drop(1)
        if (dados.isEmpty()) return recusar(ProblemaArquivo.VAZIO)
        if (dados.size > LINHAS_MAXIMAS_CSV) return recusar(ProblemaArquivo.GRANDE_DEMAIS)

        val validas = mutableListOf<LinhaImportada>()
        val erros = mutableListOf<LinhaComErro>()
        val codigos = mutableSetOf<String>()
        val skus = mutableSetOf<String>()
        dados.forEach { registro ->
            val valores = colunas.zip(registro.campos.map { limpar(it) }).toMap()
            val codigo = valores[ColunaProduto.CODIGO].orEmpty()
            val sku = normalizar(valores[ColunaProduto.SKU].orEmpty())
            val motivo = motivoDeErro(valores)
                ?: MotivoErro.CODIGO_REPETIDO.takeIf { codigo.isNotEmpty() && codigo in codigos }
                ?: MotivoErro.SKU_REPETIDO.takeIf { sku.isNotEmpty() && sku in skus }
            if (motivo != null) {
                erros += LinhaComErro(registro.linha, motivo)
            } else {
                codigos += codigo
                skus += sku
                validas += converter(registro.linha, valores)
            }
        }
        return LeituraCsv.Lido(validas, erros)
    }

    private fun recusar(problema: ProblemaArquivo) = LeituraCsv.Recusado(problema)

    // Só UTF-8: outro formato trocaria os acentos sem avisar.
    private fun decodificar(bytes: ByteArray): String? = try {
        Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString().removePrefix("\uFEFF")
    } catch (e: CharacterCodingException) {
        null
    }

    // Quebra o texto em registros, respeitando campos entre aspas.
    private fun separar(texto: String, separador: Char): List<Registro> {
        val registros = mutableListOf<Registro>()
        var campos = mutableListOf<String>()
        val campo = StringBuilder()
        var entreAspas = false
        var linha = 1
        var inicio = 1
        var i = 0

        fun fecharRegistro() {
            campos.add(campo.toString())
            campo.clear()
            registros.add(Registro(inicio, campos))
            campos = mutableListOf()
        }
        while (i < texto.length) {
            val c = texto[i]
            if (c == '\n') linha++
            when {
                // Duas aspas dentro de um campo viram uma.
                entreAspas && c == '"' && texto.getOrNull(i + 1) == '"' -> {
                    campo.append('"')
                    i++
                }
                c == '"' && (entreAspas || campo.isEmpty()) -> entreAspas = !entreAspas
                entreAspas -> campo.append(c)
                c == separador -> {
                    campos.add(campo.toString())
                    campo.clear()
                }
                c == '\n' -> {
                    fecharRegistro()
                    inicio = linha
                }
                c != '\r' -> campo.append(c)
            }
            i++
        }
        if (campo.isNotEmpty() || campos.isNotEmpty()) fecharRegistro()
        return registros
    }

    // Tira espaços e o apóstrofo que a nossa exportação põe em textos com cara de fórmula.
    private fun limpar(campo: String): String {
        val texto = campo.trim()
        val protegido = texto.length > 1 && texto[0] == '\'' && texto[1] in "=+-@"
        return if (protegido) texto.drop(1) else texto
    }

    // O primeiro problema da linha, ou nulo se ela é válida.
    private fun motivoDeErro(v: Map<String, String>): MotivoErro? {
        fun texto(coluna: String) = v[coluna].orEmpty()
        fun inteiroInvalido(coluna: String) =
            texto(coluna).isNotEmpty() && (texto(coluna).toIntOrNull() ?: -1) < 0
        val unidade = texto(ColunaProduto.UNIDADE)
        val venda = texto(ColunaProduto.VENDA)
        return when {
            texto(ColunaProduto.NOME).isEmpty() -> MotivoErro.NOME_VAZIO
            parseCentavos(texto(ColunaProduto.CUSTO)) == null -> MotivoErro.CUSTO_INVALIDO
            venda.isNotEmpty() && parseCentavos(venda) == null -> MotivoErro.PRECO_INVALIDO
            unidade.isNotEmpty() && unidadeDe(unidade) == null -> MotivoErro.UNIDADE_DESCONHECIDA
            inteiroInvalido(ColunaProduto.QUANTIDADE) -> MotivoErro.QUANTIDADE_INVALIDA
            inteiroInvalido(ColunaProduto.MINIMO) -> MotivoErro.MINIMO_INVALIDO
            else -> null
        }
    }

    private fun unidadeDe(texto: String): Unidade? =
        Unidade.entries.firstOrNull { it.name.equals(texto, ignoreCase = true) }

    // Só é chamada para linhas já validadas.
    private fun converter(linha: Int, v: Map<String, String>) = LinhaImportada(
        linha = linha,
        nome = v[ColunaProduto.NOME].orEmpty(),
        sku = v[ColunaProduto.SKU].orEmpty(),
        codigoBarras = v[ColunaProduto.CODIGO].orEmpty(),
        categoria = v[ColunaProduto.CATEGORIA].orEmpty(),
        unidade = unidadeDe(v[ColunaProduto.UNIDADE].orEmpty()),
        precoCustoCentavos = parseCentavos(v[ColunaProduto.CUSTO].orEmpty()) ?: 0,
        precoVendaCentavos = parseCentavos(v[ColunaProduto.VENDA].orEmpty()),
        quantidade = v[ColunaProduto.QUANTIDADE]?.toIntOrNull() ?: 0,
        quantidadeMinima = v[ColunaProduto.MINIMO]?.toIntOrNull(),
    )
}
