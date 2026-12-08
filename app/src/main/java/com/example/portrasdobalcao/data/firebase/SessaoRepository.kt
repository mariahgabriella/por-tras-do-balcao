package com.example.portrasdobalcao.data.firebase

import com.example.portrasdobalcao.domain.model.UsuarioAuth
import com.example.portrasdobalcao.data.auth.GoogleAuthRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.EstadoSessao
import com.example.portrasdobalcao.domain.model.Papel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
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
    // Sobe a cada "Tentar de novo" para a leitura recomeçar.
    private val tentativa = MutableStateFlow(0)

    val estado: StateFlow<EstadoSessao> = combine(auth.usuario, tentativa) { usuario, _ -> usuario }
        .flatMapLatest { usuario ->
            if (usuario == null) {
                flowOf(EstadoSessao.Deslogado)
            } else {
                lojaDe(usuario.uid).onStart { emit(EstadoSessao.Carregando) }
            }
        }
        .stateIn(escopo, SharingStarted.Eagerly, EstadoSessao.Carregando)

    // Lê a sessão de novo depois de um erro.
    fun tentarDeNovo() {
        tentativa.value++
    }

    // Cria ou atualiza usuarios/{uid} com os dados da conta Google.
    fun salvarPerfil(usuario: UsuarioAuth) {
        val dados = mapOf("nome" to usuario.nome, "email" to usuario.email, "fotoUrl" to usuario.fotoUrl)
        val referencia = firestore.collection("usuarios").document(usuario.uid)
        firestore.batch().set(referencia, dados, SetOptions.merge()).enviar(erros)
    }

    // Descobre qual é a loja atual do usuário.
    private fun lojaDe(uid: String): Flow<EstadoSessao> =
        firestore.collection("usuarios").document(uid).comoFlow()
            // Documento ausente só no cache: ainda não sabemos se a pessoa tem loja; espera o servidor.
            .filterNot { !it.exists() && it.metadata.isFromCache }
            .map { it.getString("lojaAtualId").orEmpty() }
            .distinctUntilChanged()
            .flatMapLatest { lojaId ->
                if (lojaId.isEmpty()) flowOf(EstadoSessao.SemLoja(uid)) else membroDe(uid, lojaId)
            }
            // Falha de leitura não quer dizer "sem loja": a pessoa pode ter e só não conseguimos ver.
            .catch { emit(EstadoSessao.Erro(uid)) }

    // O papel vem do documento de membro. Se o membro foi removido, o servidor nega a leitura:
    // mostramos "sem loja" e tentamos de novo depois, caso a pessoa volte a ser membro.
    // Qualquer outra falha (rede, servidor) vira Erro, para a pessoa poder tentar de novo.
    private fun membroDe(uid: String, lojaId: String): Flow<EstadoSessao> =
        firestore.collection("lojas").document(lojaId).collection("membros").document(uid).comoFlow()
            .map { documento ->
                val papel = Papel.de(documento.getString("papel"))
                if (papel == null) EstadoSessao.SemLoja(uid) else EstadoSessao.ComLoja(uid, lojaId, papel)
            }
            .retryWhen { causa, tentativa ->
                val negado = causa is FirebaseFirestoreException && causa.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                emit(if (negado) EstadoSessao.SemLoja(uid) else EstadoSessao.Erro(uid))
                delay(minOf(tentativa + 1, ESPERA_MAXIMA_EM_PASSOS) * ESPERA_BASE_MS)
                true
            }
            .distinctUntilChanged()
}
