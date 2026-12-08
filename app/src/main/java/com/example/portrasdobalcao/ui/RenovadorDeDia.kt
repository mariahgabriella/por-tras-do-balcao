// O que faz: avisa quando o dia virou, para telas com "Hoje" e "Últimos 7 dias" calcularem o período de novo.
// Por que existe: o período era calculado uma vez e ficava velho se a tela passasse da meia-noite aberta.
// O que quebra se sumir: Resumo, Curva ABC, Rapidez de venda e Produtos parados voltam a mostrar o dia antigo.

package com.example.portrasdobalcao.ui

import com.example.portrasdobalcao.util.inicioDoDia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RenovadorDeDia {
    private val _versao = MutableStateFlow(0)

    // Sobe de número a cada virada de dia; o ViewModel combina com isto para recalcular.
    val versao: StateFlow<Int> = _versao
    private var diaDoCalculo = inicioDoDia(System.currentTimeMillis())

    // Chamado cada vez que o período é calculado.
    fun marcar() {
        diaDoCalculo = inicioDoDia(System.currentTimeMillis())
    }

    // Chamado quando a tela volta: se passou da meia-noite, pede novo cálculo.
    fun verificar() {
        if (inicioDoDia(System.currentTimeMillis()) != diaDoCalculo) _versao.value++
    }
}
