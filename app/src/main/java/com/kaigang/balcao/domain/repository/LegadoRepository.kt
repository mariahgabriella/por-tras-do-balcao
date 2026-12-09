package com.kaigang.balcao.domain.repository
import androidx.compose.material.icons.automirrored.outlined.List
import com.kaigang.balcao.domain.Resultado
import com.kaigang.balcao.domain.model.LojaLegada
import com.kaigang.balcao.domain.model.ProdutoLegado

/*
 * O que faz: descreve o acesso aos dados que a v1.0 deixou no aparelho.
 * Por que existe: o domínio importa esses dados sem conhecer o Room.
 * O que quebra se sumir: a importação da versão anterior deixa de compilar.
 */
interface LegadoRepository {
    // Diz se há banco da v1.0 no aparelho e se ele ainda não foi importado.
    suspend fun podeImportar(): Boolean

    // Produtos ativos da v1.0, já com o estoque.
    suspend fun listarProdutos(): Resultado<List<ProdutoLegado>>

    // Dados da loja da v1.0, ou null se não houver.
    suspend fun buscarLoja(): LojaLegada?

    // Grava que a importação terminou. O arquivo antigo continua no aparelho.
    suspend fun marcarImportacaoConcluida()
}
