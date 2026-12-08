package com.example.portrasdobalcao.domain.model
import androidx.compose.material.icons.automirrored.outlined.List

/*
 * O que faz: representa um movimento já gravado, como aparece no histórico.
 * Por que existe: o registro tem quem fez e quando; o movimento a gravar ainda não tem.
 * O que quebra se sumir: o histórico e os relatórios deixam de compilar.
 */
data class RegistroMovimento(
    val id: String,
    val produtoId: String,
    val produtoNome: String,
    val tipo: TipoMovimento,
    // Efeito no total, com sinal. Transferência vale 0.
    val delta: Int,
    val quantidade: Int,
    val localOrigemId: String?,
    val localDestinoId: String?,
    val lote: String?,
    val validade: Long?,
    val usuarioNome: String,
    val criadoEm: Long,
    // Compra que gerou a entrada.
    val pedidoId: String? = null,
)

data class FiltroMovimentos(
    val produtoId: String? = null,
    val tipo: TipoMovimento? = null,
    val periodo: Periodo = Periodo(),
)

// "proxima" marca onde a próxima página começa; nulo quando acabou.
data class PaginaMovimentos(
    val itens: List<RegistroMovimento>,
    val proxima: Any?,
)
