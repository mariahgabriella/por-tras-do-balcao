package com.example.portrasdobalcao.data.legado

import androidx.compose.material.icons.automirrored.outlined.List
import android.content.Context
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.LojaLegada
import com.example.portrasdobalcao.domain.model.ProdutoLegado
import com.example.portrasdobalcao.domain.repository.LegadoRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/*
 * O que faz: lê o banco Room da v1.0, abrindo o arquivo só quando ele existe.
 * Por que existe: quem instala o app do zero nunca deve criar nem abrir o Room.
 * O que quebra se sumir: os produtos da versão anterior não podem ser importados.
 */
class LegadoRoomRepository(
    private val context: Context,
    private val preferencias: PreferenciasRepository,
    // Abre o banco só na primeira leitura.
    private val banco: () -> AppDatabase,
) : LegadoRepository {

    // Olha só o arquivo: perguntar ao Room criaria um banco vazio.
    private suspend fun existeBanco(): Boolean = withContext(Dispatchers.IO) {
        context.getDatabasePath(NOME_BANCO_LEGADO).exists()
    }

    override suspend fun podeImportar(): Boolean =
        !preferencias.importacaoLegadoConcluida.first() && existeBanco()

    override suspend fun listarProdutos(): Resultado<List<ProdutoLegado>> {
        if (!existeBanco()) return Resultado.Sucesso(emptyList())
        return ler {
            val estoques = banco().estoqueDao().listarTodos().first().associateBy { it.produtoId }
            banco().produtoDao().listarTodos().filter { it.ativo }.map { p ->
                val estoque = estoques[p.id]
                ProdutoLegado(
                    id = p.id,
                    nome = p.nome,
                    categoria = p.categoria,
                    precoCusto = p.precoCusto,
                    // Sem linha na tabela de estoque, vale a quantidade guardada no produto.
                    quantidade = estoque?.quantidade ?: p.quantidadeEstoque,
                    quantidadeMinima = estoque?.quantidadeMinima ?: 0,
                )
            }
        }
    }

    override suspend fun buscarLoja(): LojaLegada? {
        if (!existeBanco()) return null
        val resultado = ler { banco().usuarioDao().buscarPrimeiroUsuario() }
        val usuario = (resultado as? Resultado.Sucesso)?.valor ?: return null
        return LojaLegada(usuario.nomeLoja, usuario.categoriaLoja)
    }

    // Um banco antigo com problema vira falha, sem fechar o app.
    private suspend fun <T> ler(bloco: suspend () -> T): Resultado<T> = try {
        Resultado.Sucesso(bloco())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Falha(ErroApp.Desconhecido)
    }

    override suspend fun marcarImportacaoConcluida() {
        preferencias.concluirImportacaoLegado()
    }
}
