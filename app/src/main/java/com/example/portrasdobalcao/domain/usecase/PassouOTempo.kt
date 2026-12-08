package com.example.portrasdobalcao.domain.usecase

private const val UM_MINUTO_MS = 60_000L

/*
 * O que faz: diz se já passou o tempo escolhido desde um instante.
 * Por que existe: a volta do segundo plano e a inatividade usam a mesma conta.
 * O que quebra se sumir: o app não sabe quando bloquear.
 */
// Os instantes vêm de um relógio que a pessoa não consegue alterar.
fun passouOTempo(desdeMs: Long, agoraMs: Long, minutos: Int): Boolean =
    agoraMs - desdeMs >= minutos * UM_MINUTO_MS
