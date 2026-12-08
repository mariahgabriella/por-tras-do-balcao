package com.example.portrasdobalcao

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.portrasdobalcao.data.arquivos.ArquivosNoCache
import com.example.portrasdobalcao.data.arquivos.PdfRelatorio
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.EquipeRepository
import com.example.portrasdobalcao.data.firebase.FirestoreCategoriaRepository
import com.example.portrasdobalcao.data.firebase.FirestoreFornecedorRepository
import com.example.portrasdobalcao.data.firebase.FirestoreImportacaoRepository
import com.example.portrasdobalcao.data.firebase.FirestoreInventarioRepository
import com.example.portrasdobalcao.data.firebase.FirestoreLocalRepository
import com.example.portrasdobalcao.data.firebase.FirestoreMovimentoRepository
import com.example.portrasdobalcao.data.firebase.FirestorePedidoCompraRepository
import com.example.portrasdobalcao.data.firebase.FirestoreProdutoRepository
import com.example.portrasdobalcao.data.firebase.FirestoreVendaRepository
import com.example.portrasdobalcao.data.firebase.LojaRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.data.legado.AppDatabase
import com.example.portrasdobalcao.data.legado.LegadoRoomRepository
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.data.storage.AparelhoFotoRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.repository.ArquivoRepository
import com.example.portrasdobalcao.domain.repository.CategoriaRepository
import com.example.portrasdobalcao.domain.repository.FornecedorRepository
import com.example.portrasdobalcao.domain.repository.FotoRepository
import com.example.portrasdobalcao.domain.repository.InventarioRepository
import com.example.portrasdobalcao.domain.repository.LocalRepository
import com.example.portrasdobalcao.domain.repository.PedidoCompraRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.repository.ProdutoRepository as CatalogoRepository
import com.example.portrasdobalcao.domain.repository.VendaRepository
import com.example.portrasdobalcao.domain.usecase.AplicarMovimento
import com.example.portrasdobalcao.domain.usecase.ConcluirInventario
import com.example.portrasdobalcao.domain.usecase.FinalizarVenda
import com.example.portrasdobalcao.domain.usecase.ImportarCsv
import com.example.portrasdobalcao.domain.usecase.ImportarLegado
import com.example.portrasdobalcao.domain.usecase.ReceberPedido
import com.example.portrasdobalcao.ui.bloqueio.ControleDeBloqueio
import com.example.portrasdobalcao.widget.EstoqueBaixoWidget
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * Cria uma vez os repositórios usados pelos ViewModels (sem biblioteca nova).
 * Acessado por AppContainer.getInstance(context).
 */
class AppContainer private constructor(context: Context) {
    private val app = context.applicationContext
    val preferenciasRepository = PreferenciasRepository(app)
    val legadoRepository = LegadoRoomRepository(app, preferenciasRepository) { AppDatabase.getInstance(app) }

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
    private val produtosFirestore = FirestoreProdutoRepository(firestore, _errosDeSincronizacao)
    val catalogoRepository: ProdutoRepository = produtosFirestore
    val fotoRepository: FotoRepository = AparelhoFotoRepository(app)
    val categoriaRepository: CategoriaRepository =
        FirestoreCategoriaRepository(firestore, _errosDeSincronizacao)
    val localRepository: LocalRepository = FirestoreLocalRepository(firestore, _errosDeSincronizacao)
    val inventarioRepository: InventarioRepository =
        FirestoreInventarioRepository(firestore, _errosDeSincronizacao)
    val fornecedorRepository: FornecedorRepository =
        FirestoreFornecedorRepository(firestore, _errosDeSincronizacao)
    val pedidoCompraRepository: PedidoCompraRepository =
        FirestorePedidoCompraRepository(firestore, _errosDeSincronizacao)
    val importarCsv by lazy { ImportarCsv(catalogoRepository, categoriaRepository, aplicarMovimento) }
    val movimentoRepository = FirestoreMovimentoRepository(firestore, _errosDeSincronizacao)
    val concluirInventario by lazy { ConcluirInventario(aplicarMovimento, inventarioRepository) }
    val receberPedido by lazy { ReceberPedido(aplicarMovimento, pedidoCompraRepository) }
    val vendaRepository: VendaRepository = FirestoreVendaRepository(firestore, _errosDeSincronizacao)
    val finalizarVenda by lazy { FinalizarVenda(aplicarMovimento, vendaRepository) }
    val arquivoRepository: ArquivoRepository = ArquivosNoCache(app)
    val pdfRelatorio = PdfRelatorio(app)
    val controleDeBloqueio = ControleDeBloqueio(preferenciasRepository, escopo)
    val aplicarMovimento = AplicarMovimento(movimentoRepository)
    val importarLegado = ImportarLegado(
        legadoRepository,
        FirestoreImportacaoRepository(firestore, _errosDeSincronizacao),
    )

    // Usado pelo envio de fotos em segundo plano.
    fun gravarFotoDoProduto(lojaId: String, produtoId: String, uid: String, caminho: String, link: String) =
        produtosFirestore.gravarFoto(lojaId, produtoId, uid, caminho, link)

    companion object {
        @Volatile
        private var instancia: AppContainer? = null

        fun getInstance(context: Context): AppContainer =
            instancia ?: synchronized(this) {
                instancia ?: AppContainer(context).also { instancia = it }
            }
    }
}
