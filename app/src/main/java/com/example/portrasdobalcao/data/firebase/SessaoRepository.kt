package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.model.UsuarioAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn

private const val ESPERA_BASE_MS = 3_000L
private const val ESPERA_MAXIMA_EM_PASSOS = 10L

/*
 * O que faz: junta o login, o documento do usuário e o de membro em um único estado de sessão.
 * Por que existe: o app inteiro reage quando a pessoa entra, sai, ganha ou perde uma loja.
 * O que quebra se sumir: a navegação não sabe para onde ir.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SessaoRepository(
    private val auth: GoogleAuthRepository,
    private val firestore: FirebaseFirestore,
    private val erros: MutableSharedFlow<ErroApp>,
    escopo: CoroutineScope,
) {
    val estado: StateFlow<EstadoSessao> = auth.usuario
        .flatMapLatest { usuario ->
            if (usuario == null) flowOf(EstadoSessao.Deslogado) else lojaDe(usuario.uid)
        }
        .stateIn(escopo, SharingStarted.Eagerly, EstadoSessao.Carregando)

    // Cria ou atualiza usuarios/{uid} com os dados da conta Google.
    fun salvarPerfil(usuario: UsuarioAuth) {
        val dados = mapOf("nome" to usuario.nome, "email" to usuario.email, "fotoUrl" to usuario.fotoUrl)
        val referencia = firestore.collection("usuarios").document(usuario.uid)
        firestore.batch().set(referencia, dados, SetOptions.merge()).enviar(erros)
    }

    // Descobre qual é a loja atual do usuário.
    private fun lojaDe(uid: String): Flow<EstadoSessao> =
        firestore.collection("usuarios").document(uid).comoFlow()
            .map { it.getString("lojaAtualId").orEmpty() }
            .distinctUntilChanged()
            .flatMapLatest { lojaId ->
                if (lojaId.isEmpty()) flowOf(EstadoSessao.SemLoja(uid)) else membroDe(uid, lojaId)
            }
            .catch { emit(EstadoSessao.SemLoja(uid)) }

    // O papel vem do documento de membro. Se o membro foi removido, o servidor nega a leitura:
    // mostramos "sem loja" e tentamos de novo depois, caso a pessoa volte a ser membro.
    private fun membroDe(uid: String, lojaId: String): Flow<EstadoSessao> =
        firestore.collection("lojas").document(lojaId).collection("membros").document(uid).comoFlow()
            .map { documento ->
                val papel = Papel.de(documento.getString("papel"))
                if (papel == null) EstadoSessao.SemLoja(uid) else EstadoSessao.ComLoja(uid, lojaId, papel)
            }
            .retryWhen { _, tentativa ->
                emit(EstadoSessao.SemLoja(uid))
                delay(minOf(tentativa + 1, ESPERA_MAXIMA_EM_PASSOS) * ESPERA_BASE_MS)
                true
            }
            .distinctUntilChanged()
}
