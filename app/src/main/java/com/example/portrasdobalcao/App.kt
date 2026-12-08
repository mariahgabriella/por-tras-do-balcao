package com.example.portrasdobalcao

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.portrasdobalcao.work.agendarConferenciaDeEstoque
import com.example.portrasdobalcao.work.criarCanalDeEstoque

/*
 * O que faz: é a classe Application, criada pelo Android antes de qualquer tela.
 * Por que existe: é o ponto de partida do app: cria o canal de avisos, agenda o trabalho e liga o bloqueio.
 * O que quebra se sumir: o app não abre, porque o manifest aponta para ela.
 */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        criarCanalDeEstoque(this)
        agendarConferenciaDeEstoque(this)
        // Avisa o bloqueio quando o app inteiro sai e volta.
        ProcessLifecycleOwner.get().lifecycle.addObserver(AppContainer.getInstance(this).controleDeBloqueio)
    }
}
