package com.example.portrasdobalcao.data.arquivos
import androidx.compose.material.icons.automirrored.outlined.List

/*
 * O que faz: monta o texto de um CSV que o Excel em português abre direto.
 * Por que existe: separador, aspas e proteção contra fórmula ficam em um lugar só.
 * O que quebra se sumir: nenhuma exportação é gerada.
 */

const val SEPARADOR_CSV = ';'

// Marca no começo do arquivo para o Excel reconhecer os acentos.
private const val BOM = "\uFEFF"

// Começos que a planilha trataria como fórmula.
private const val INICIO_DE_FORMULA = "=+-@"

// Texto digitado por alguém: ganha um apóstrofo se parecer fórmula.
fun textoSeguro(texto: String): String =
    if (texto.isNotEmpty() && texto.first() in INICIO_DE_FORMULA) "'$texto" else texto

// Coloca aspas quando o campo tem separador, aspas ou quebra de linha.
private fun escapar(campo: String): String {
    val precisa = campo.any { it == SEPARADOR_CSV || it == '"' || it == '\n' || it == '\r' }
    return if (precisa) "\"${campo.replace("\"", "\"\"")}\"" else campo
}

fun montarCsv(cabecalho: List<String>, linhas: List<List<String>>): String =
    (listOf(cabecalho) + linhas).joinToString(separator = "\r\n", prefix = BOM, postfix = "\r\n") { linha ->
        linha.joinToString(SEPARADOR_CSV.toString()) { escapar(it) }
    }
