package com.example.portrasdobalcao.ui.components

import androidx.annotation.StringRes
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Papel

/*
 * O que faz: dá o nome de cada papel para mostrar na tela.
 * Por que existe: Equipe e Perfil usam os mesmos nomes.
 * O que quebra se sumir: as telas ficam sem o texto do papel.
 */

// Texto de cada papel.
@get:StringRes
val Papel.rotulo: Int
    get() = when (this) {
        Papel.DONO -> R.string.papel_dono
        Papel.GERENTE -> R.string.papel_gerente
        Papel.FUNCIONARIO -> R.string.papel_funcionario
    }
