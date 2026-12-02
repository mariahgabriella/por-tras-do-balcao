package com.example.portrasdobalcao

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
import com.example.portrasdobalcao.data.repository.EstoqueRepository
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
    val estoqueRepository by lazy { EstoqueRepository(db.estoqueDao()) }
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

    companion object {
        @Volatile
        private var instancia: AppContainer? = null

        fun getInstance(context: Context): AppContainer =
            instancia ?: synchronized(this) {
                instancia ?: AppContainer(context).also { instancia = it }
            }
    }
}
