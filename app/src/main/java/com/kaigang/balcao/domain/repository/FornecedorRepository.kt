package com.kaigang.balcao.domain.repository

import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.model.Fornecedor
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app lê e grava fornecedores.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: não há cadastro de fornecedores.
 */
interface FornecedorRepository {
    // Inclui os arquivados, para pedidos antigos continuarem mostrando o nome.
    fun observarTodos(lojaId: String): Flow<List<Fornecedor>>

    // Id vazio cria um novo.
    fun salvar(lojaId: String, fornecedor: Fornecedor)

    fun arquivar(lojaId: String, id: String)
}
