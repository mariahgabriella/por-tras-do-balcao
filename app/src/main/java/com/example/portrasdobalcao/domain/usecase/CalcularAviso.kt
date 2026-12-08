package com.example.portrasdobalcao.domain.usecase

// Quem precisa de aviso agora e o conjunto que fica guardado para a próxima vez.
data class AvisoEstoque(val novos: Set<String>, val guardar: Set<String>)

/*
 * O que faz: compara o estoque baixo de agora com o que já foi avisado.
 * Por que existe: o mesmo produto não pode avisar a cada 12 horas.
 * O que quebra se sumir: a notificação se repete para sempre.
 */
fun calcularAviso(baixosAgora: Set<String>, jaAvisados: Set<String>): AvisoEstoque =
    // Quem saiu do estoque baixo sai do conjunto e pode avisar de novo no futuro.
    AvisoEstoque(novos = baixosAgora - jaAvisados, guardar = baixosAgora)
