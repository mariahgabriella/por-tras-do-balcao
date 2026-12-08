package com.example.portrasdobalcao.domain.usecase

import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Fornecedor

enum class CampoFornecedor { NOME, TELEFONE, EMAIL }

private val FORMATO_EMAIL = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

// DDD mais número; com o código do país chega a 13 dígitos.
private val TAMANHO_TELEFONE = 10..13

// Devolve a mensagem de cada campo com problema.
fun validarFornecedor(fornecedor: Fornecedor): Map<CampoFornecedor, Int> = buildMap {
    if (fornecedor.nome.isBlank()) put(CampoFornecedor.NOME, R.string.comum_campo_vazio)
    val telefone = fornecedor.telefone
    if (telefone.length !in TAMANHO_TELEFONE || !telefone.all { it.isDigit() }) {
        put(CampoFornecedor.TELEFONE, R.string.fornecedor_erro_telefone)
    }
    if (fornecedor.email.isNotEmpty() && !FORMATO_EMAIL.matches(fornecedor.email)) {
        put(CampoFornecedor.EMAIL, R.string.fornecedor_erro_email)
    }
}
