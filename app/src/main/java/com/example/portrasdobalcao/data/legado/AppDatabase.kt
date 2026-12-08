package com.example.portrasdobalcao.data.legado

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Nome do arquivo que a v1.0 criou. Não pode mudar.
const val NOME_BANCO_LEGADO = "por_tras_do_balcao.db"

@Database(
    entities = [Produto::class, Usuario::class, Estoque::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun produtoDao(): ProdutoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun estoqueDao(): EstoqueDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        // Abre o banco da v1.0. Sem migração destrutiva: um erro de versão não pode apagar os dados.
        fun getInstance(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOME_BANCO_LEGADO
                )
                    .build()
                    .also { instancia = it }
            }
    }
}