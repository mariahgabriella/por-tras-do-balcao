package com.example.portrasdobalcao.domain.model

/*
 * O que faz: representa um intervalo de tempo. O início conta e o fim não.
 * Por que existe: histórico e relatórios filtram por período.
 * O que quebra se sumir: os filtros de data deixam de compilar.
 */
data class Periodo(
    val inicio: Long? = null,
    val fim: Long? = null,
)

enum class OpcaoPeriodo { TUDO, HOJE, SETE_DIAS, TRINTA_DIAS, MES_ATUAL, PERSONALIZADO }

// O que foi escolhido na tela. As datas vêm do calendário, em meia-noite UTC.
data class EscolhaPeriodo(
    val opcao: OpcaoPeriodo = OpcaoPeriodo.TUDO,
    val de: Long? = null,
    val ate: Long? = null,
)
