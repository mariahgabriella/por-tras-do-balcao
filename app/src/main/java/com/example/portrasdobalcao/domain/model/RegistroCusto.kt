package com.example.portrasdobalcao.domain.model

// Um custo que o produto passou a ter, quem registrou e quando.
data class RegistroCusto(
    val id: String,
    val custoCentavos: Long,
    val uid: String,
    val criadoEm: Long,
)
