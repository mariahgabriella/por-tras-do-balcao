package com.example.portrasdobalcao.domain.usecase

// Mudança em porcentagem de um custo para o seguinte; nula quando o anterior era zero.
fun variacaoPercentual(anteriorCentavos: Long, novoCentavos: Long): Double? =
    if (anteriorCentavos == 0L) null else (novoCentavos - anteriorCentavos) * 100.0 / anteriorCentavos
