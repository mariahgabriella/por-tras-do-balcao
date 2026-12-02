package com.example.portrasdobalcao

import android.content.Context
import com.example.portrasdobalcao.data.legado.AppDatabase
import com.example.portrasdobalcao.data.legado.LegadoRoomRepository
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import com.example.portrasdobalcao.data.firebase.FirestoreImportacaoRepository
import com.example.portrasdobalcao.data.firebase.FirestoreMovimentoRepository
import com.example.portrasdobalcao.data.firebase.FirestoreProdutoRepository
import com.example.portrasdobalcao.domain.usecase.AplicarMovimento
import com.example.portrasdobalcao.data.firebase.FirestoreVendaRepository
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.example.portrasdobalcao.domain.usecase.ConcluirInventario
import com.example.portrasdobalcao.domain.usecase.FinalizarVenda
import com.example.portrasdobalcao.domain.usecase.ReceberPedido
import com.example.portrasdobalcao.domain.usecase.ImportarLegado
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.data.repository.EstoqueRepository
import com.example.portrasdobalcao.data.repository.ProdutoRepository
import com.example.portrasdobalcao.data.repository.UsuarioRepository

/**
 * Cria uma vez os repositórios usados pelos ViewModels (sem biblioteca nova).
 * Acessado por AppContainer.getInstance(context), no mesmo estilo do AppDatabase.getInstance.
 */
class AppContainer private constructor(context: Context) {
    private val app = context.applicationContext
    private val db = AppDatabase.getInstance(app)

    val produtoRepository by lazy { ProdutoRepository(db) }
    val estoqueRepository by lazy { EstoqueRepository(db.estoqueDao()) }
    val preferenciasRepository = PreferenciasRepository(app)
    val legadoRepository = LegadoRoomRepository(app, preferenciasRepository) { db }

    // Cache persistente explícito: o app lê e grava mesmo sem internet.
    val firestore = Firebase.firestore.apply {
        firestoreSettings = firestoreSettings {
            setLocalCacheSettings(persistentCacheSettings {})
        }
    }

    // Erros de escritas que o servidor recusou depois. A MainActivity mostra num Snackbar.
    private val _errosDeSincronizacao = MutableSharedFlow<ErroApp>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val errosDeSincronizacao: SharedFlow<ErroApp> = _errosDeSincronizacao.asSharedFlow()

    // Vive enquanto o app estiver aberto; usado pelo estado da sessão.
    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // O id do cliente Web é gerado a partir do google-services.json.
    val authRepository = GoogleAuthRepository(app, Firebase.auth, app.getString(R.string.default_web_client_id))
    val sessaoRepository = SessaoRepository(authRepository, firestore, _errosDeSincronizacao, escopo)
    val lojaRepository = LojaRepository(firestore, _errosDeSincronizacao)
    val equipeRepository = EquipeRepository(firestore, _errosDeSincronizacao)
    val catalogoRepository: CatalogoRepository =
        FirestoreProdutoRepository(firestore, _errosDeSincronizacao)
    val movimentoRepository = FirestoreMovimentoRepository(firestore, _errosDeSincronizacao)
    val concluirInventario by lazy { ConcluirInventario(aplicarMovimento, inventarioRepository) }
    val receberPedido by lazy { ReceberPedido(aplicarMovimento, pedidoCompraRepository) }
    val vendaRepository: VendaRepository = FirestoreVendaRepository(firestore, _errosDeSincronizacao)
    val finalizarVenda by lazy { FinalizarVenda(aplicarMovimento, vendaRepository) }
    val aplicarMovimento = AplicarMovimento(movimentoRepository)
    val importarLegado = ImportarLegado(
        legadoRepository,
        FirestoreImportacaoRepository(firestore, _errosDeSincronizacao),
    )

    companion object {
        @Volatile
        private var instancia: AppContainer? = null

        fun getInstance(context: Context): AppContainer =
            instancia ?: synchronized(this) {
                instancia ?: AppContainer(context).also { instancia = it }
            }
    }
}
