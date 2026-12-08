package com.example.portrasdobalcao.domain.repository

import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.Autor
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.domain.model.ProdutoAtualizadoImportado
import com.example.portrasdobalcao.domain.model.ProdutoNovoImportado
import com.example.portrasdobalcao.domain.model.RegistroCusto
import kotlinx.coroutines.flow.Flow

/*
 * O que faz: descreve como o app lê e grava produtos.
 * Por que existe: telas e regras não conhecem o Firestore.
 * O que quebra se sumir: o catálogo não tem de onde ler.
 */
interface ProdutoRepository {
    fun observarAtivos(lojaId: String): Flow<List<Produto>>

    fun observarArquivados(lojaId: String): Flow<List<Produto>>

    fun observar(lojaId: String, id: String): Flow<Produto?>

    // Reserva o id de um produto novo, mesmo sem internet.
    fun novoId(lojaId: String): String

    // Cria ou edita o cadastro. Nunca muda quantidades: isso é papel do AplicarMovimento.
    // Com custoMudou, grava também um registro no histórico de custo, no mesmo lote.
    suspend fun salvar(
        lojaId: String,
        autor: Autor,
        produto: Produto,
        novo: Boolean,
        custoMudou: Boolean = false,
    ): Resultado<Unit>

    // Do mais novo para o mais antigo.
    fun observarHistoricoCusto(lojaId: String, produtoId: String): Flow<List<RegistroCusto>>

    // Altera só o alerta de estoque mínimo.
    fun definirQuantidadeMinima(lojaId: String, produtoId: String, minima: Int)

    // Grava um lote da importação de CSV, sem esperar o servidor.
    fun gravarImportados(
        lojaId: String,
        autor: Autor,
        novos: List<ProdutoNovoImportado>,
        atualizados: List<ProdutoAtualizadoImportado>,
    )

    // Exclusão lógica: o documento continua existindo para o histórico.
    suspend fun arquivar(lojaId: String, autor: Autor, id: String): Resultado<Unit>

    suspend fun restaurar(lojaId: String, autor: Autor, id: String): Resultado<Unit>
}
