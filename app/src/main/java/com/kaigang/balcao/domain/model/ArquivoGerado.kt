package com.kaigang.balcao.domain.model

// Um arquivo pronto no cache do app, esperando ser compartilhado ou salvo.
data class ArquivoGerado(
    val nome: String,
    val caminho: String,
    val mime: String,
)

const val MIME_CSV = "text/csv"
const val MIME_PDF = "application/pdf"
