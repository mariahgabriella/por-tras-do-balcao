package com.example.portrasdobalcao.domain.usecase

import androidx.compose.material.icons.automirrored.outlined.List
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.util.normalizar

/*
 * O que faz: lista, em ordem alfabética, os produtos que estão em estoque baixo.
 * Por que existe: o aviso e o widget usam a mesma lista.
 * O que quebra se sumir: o app não sabe o que avisar.
 */
fun listarEstoqueBaixo(produtos: List<Produto>): List<Produto> = semAgrupadores(produtos)
    .filter { it.ativo && it.estoqueBaixo }
    .sortedBy { normalizar(it.nome) }
