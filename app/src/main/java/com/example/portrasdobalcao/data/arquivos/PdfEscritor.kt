package com.example.portrasdobalcao.data.arquivos

import androidx.compose.material.icons.automirrored.outlined.List
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream

// A4 em pontos.
private const val LARGURA = 595
private const val ALTURA = 842
private const val MARGEM = 40f
private const val ESPACO_ENTRE_COLUNAS = 8f

/*
 * O que faz: escreve textos e tabelas em páginas A4, abrindo outra página quando a atual enche.
 * Por que existe: os três PDFs do app usam a mesma quebra de linha e de página.
 * O que quebra se sumir: nenhum PDF é gerado.
 */
class PdfEscritor {
    private val documento = PdfDocument()
    private var pagina: PdfDocument.Page? = null
    private var numero = 0
    // Altura já ocupada na página atual.
    private var y = MARGEM

    private val normal = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f }
    private val negrito = Paint(normal).apply { typeface = Typeface.DEFAULT_BOLD }
    private val grande = Paint(negrito).apply { textSize = 18f }

    fun titulo(texto: String) = paragrafo(texto, grande)

    fun subtitulo(texto: String) {
        espaco()
        paragrafo(texto, negrito)
    }

    fun texto(texto: String) = paragrafo(texto, normal)

    fun espaco() {
        y += 12f
    }

    // A primeira coluna é a mais larga; o cabeçalho se repete em cada página nova.
    fun tabela(cabecalho: List<String>, linhas: List<List<String>>) {
        val util = LARGURA - 2 * MARGEM
        val parte = util / (cabecalho.size + 1)
        val larguras = List(cabecalho.size) { if (it == 0) parte * 2 else parte }
        linha(cabecalho, larguras, negrito, cabecalho = null)
        linhas.forEach { linha(it, larguras, normal, cabecalho) }
    }

    // Fecha o documento e devolve o arquivo. Só pode ser chamada uma vez.
    fun finalizar(): ByteArray {
        if (pagina == null) novaPagina()
        pagina?.let(documento::finishPage)
        val saida = ByteArrayOutputStream()
        documento.writeTo(saida)
        documento.close()
        return saida.toByteArray()
    }

    private fun paragrafo(texto: String, tinta: Paint) {
        quebrar(texto, LARGURA - 2 * MARGEM, tinta).forEach { parte ->
            reservar(altura(tinta))
            escrever(parte, MARGEM, tinta)
            y += altura(tinta)
        }
    }

    private fun linha(
        celulas: List<String>,
        larguras: List<Float>,
        tinta: Paint,
        cabecalho: List<String>?,
    ) {
        val quebradas = celulas.mapIndexed { i, celula ->
            quebrar(celula, larguras[i] - ESPACO_ENTRE_COLUNAS, tinta)
        }
        val total = quebradas.maxOf { it.size } * altura(tinta)
        if (reservar(total) && cabecalho != null) linha(cabecalho, larguras, negrito, cabecalho = null)
        var x = MARGEM
        val topo = y
        quebradas.forEachIndexed { i, partes ->
            y = topo
            partes.forEach { parte ->
                escrever(parte, x, tinta)
                y += altura(tinta)
            }
            x += larguras[i]
        }
        y = topo + total
    }

    // Garante espaço para o que vem; devolve verdadeiro se abriu uma página.
    private fun reservar(altura: Float): Boolean {
        if (pagina != null && y + altura <= ALTURA - MARGEM) return false
        novaPagina()
        return true
    }

    private fun novaPagina() {
        pagina?.let(documento::finishPage)
        numero++
        pagina = documento.startPage(PdfDocument.PageInfo.Builder(LARGURA, ALTURA, numero).create())
        y = MARGEM
    }

    private fun altura(tinta: Paint) = tinta.textSize * 1.4f

    private fun escrever(texto: String, x: Float, tinta: Paint) {
        // O y do Canvas é a base da letra.
        pagina?.canvas?.drawText(texto, x, y + tinta.textSize, tinta)
    }

    // Divide o texto nas linhas que cabem na largura, de preferência nos espaços.
    private fun quebrar(texto: String, largura: Float, tinta: Paint): List<String> {
        val linhas = mutableListOf<String>()
        var resto = texto.replace('\n', ' ')
        while (resto.isNotEmpty()) {
            var cabem = tinta.breakText(resto, true, largura, null).coerceAtLeast(1)
            if (cabem < resto.length) {
                val ultimoEspaco = resto.lastIndexOf(' ', cabem)
                if (ultimoEspaco > 0) cabem = ultimoEspaco
            }
            linhas += resto.take(cabem).trimEnd()
            resto = resto.drop(cabem).trimStart()
        }
        return linhas.ifEmpty { listOf("") }
    }
}
