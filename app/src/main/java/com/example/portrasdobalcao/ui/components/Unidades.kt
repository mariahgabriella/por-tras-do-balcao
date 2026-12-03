package com.example.portrasdobalcao.ui.components

import androidx.annotation.StringRes
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Unidade

/*
 * O que faz: dá o nome curto de cada unidade para mostrar na tela.
 * Por que existe: o domínio não conhece textos de tela.
 * O que quebra se sumir: as quantidades ficam sem unidade na tela.
 */

// Texto de cada unidade.
@get:StringRes
val Unidade.rotulo: Int
    get() = when (this) {
        Unidade.UN -> R.string.unidade_un
        Unidade.KG -> R.string.unidade_kg
        Unidade.G -> R.string.unidade_g
        Unidade.L -> R.string.unidade_l
        Unidade.ML -> R.string.unidade_ml
        Unidade.CX -> R.string.unidade_cx
        Unidade.PCT -> R.string.unidade_pct
        Unidade.M -> R.string.unidade_m
    }
