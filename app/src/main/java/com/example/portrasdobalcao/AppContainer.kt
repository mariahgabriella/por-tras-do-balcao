package com.example.portrasdobalcao

import com.example.portrasdobalcao.data.arquivos.PdfRelatorio
import com.example.portrasdobalcao.domain.usecase.ImportarCsv
import com.example.portrasdobalcao.data.arquivos.ArquivosNoCache
import com.example.portrasdobalcao.domain.repository.ArquivoRepository
import kotlinx.coroutines.launch
import android.content.Context
import com.example.portrasdobalcao.data.legado.AppDatabase
import com.example.portrasdobalcao.data.legado.LegadoRoomRepository
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.example.portrasdobalcao.data.prefs.PreferenciasRepository
import com.example.portrasdobalcao.data.storage.AparelhoFotoRepository
import com.example.portrasdobalcao.domain.repository.FotoRepository
import com.example.portrasdobalcao.data.repository.ProdutoRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/*
 * O que faz: cria uma vez o Firestore e os repositórios usados pelos ViewModels (sem biblioteca nova).
 * Por que existe: é a injeção de dependência manual do app.
 * O que quebra se sumir: nenhuma tela consegue criar o seu ViewModel.
 */
class AppContainer private constructor(context: Context) {
    private val app = context.applicationContext
    // O Room da v1.0 só é criado quando alguém pede (lazy).
    private val db by lazy { AppDatabase.getInstance(app) }

    val produtoRepository by lazy { ProdutoRepository(db) }
    val preferenciasRepository = PreferenciasRepository(app)
    val legadoRepository = LegadoRoomRepository(app, preferenciasRepository)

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
    val catalogoRepository: CatalogoRepository = produtosFirestore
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
    val movimentoRepository = FirestoreMovimentoRepository(firestore, _errosDeSincronizacao)
    val concluirInventario by lazy { ConcluirInventario(aplicarMovimento, inventarioRepository) }
    val receberPedido by lazy { ReceberPedido(aplicarMovimento, pedidoCompraRepository) }
    val vendaRepository: VendaRepository = FirestoreVendaRepository(firestore, _errosDeSincronizacao)
    val finalizarVenda by lazy { FinalizarVenda(aplicarMovimento, vendaRepository) }
    val arquivoRepository: ArquivoRepository = ArquivosNoCache(app)
    val pdfRelatorio = PdfRelatorio(app)
    val aplicarMovimento = AplicarMovimento(movimentoRepository)
    val importarCsv by lazy { ImportarCsv(catalogoRepository, categoriaRepository, aplicarMovimento) }
    val importarLegado = ImportarLegado(
        legadoRepository,
        FirestoreImportacaoRepository(firestore, _errosDeSincronizacao),
    )

    init {
        // Ao abrir o app, some com as exportações antigas.
        escopo.launch { arquivoRepository.limparAntigos() }
        // Guarda a loja para o trabalho em segundo plano.
        escopo.launch {
            sessaoRepository.estado.collect { sessao ->
                when (sessao) {
                    EstadoSessao.Carregando, is EstadoSessao.Erro -> Unit
                    is EstadoSessao.ComLoja -> preferenciasRepository.salvarLojaAtual(sessao.lojaId)
                    else -> {
                        preferenciasRepository.salvarLojaAtual(null)
                        // O widget não fica com os dados da loja de quem saiu.
                        preferenciasRepository.salvarResumoWidget(null)
                        EstoqueBaixoWidget().updateAll(app)
                    }
                }
            }
        }
    }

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
