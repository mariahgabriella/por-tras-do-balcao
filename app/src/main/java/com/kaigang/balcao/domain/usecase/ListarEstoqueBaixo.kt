package com.kaigang.balcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.model.Produto
import com.kaigang.balcao.util.normalizar

/*
 * O que faz: lista, em ordem alfabética, os produtos que estão em estoque baixo.
 * Por que existe: o aviso e o widget usam a mesma lista.
 * O que quebra se sumir: o app não sabe o que avisar.
 */
fun listarEstoqueBaixo(produtos: List<Produto>): List<Produto> = semAgrupadores(produtos)
    .filter { it.ativo && it.estoqueBaixo }
    .sortedBy { normalizar(it.nome) }
