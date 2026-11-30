package com.example.portrasdobalcao

import android.app.Application

/*
 * O que faz: é a classe Application, criada pelo Android antes de qualquer tela.
 * Por que existe: o plano v2 precisa de um ponto de partida único para o app
 * (nas próximas fases ela cria o AppContainer).
 * O que quebra se sumir: o app não abre, porque o manifest aponta para ela.
 */
class App : Application()
