package com.example.portrasdobalcao.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val LARGURA_MAXIMA = 640.dp

/*
 * O que faz: limita a largura de um formulário e o centraliza.
 * Por que existe: em tablet, campos esticados de ponta a ponta são ruins de ler.
 * O que quebra se sumir: os formulários ocupam a tela inteira.
 */
fun Modifier.larguraDeFormulario(): Modifier =
    wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = LARGURA_MAXIMA).fillMaxWidth()
