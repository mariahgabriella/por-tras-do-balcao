package com.example.portrasdobalcao.data.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.UsuarioAuth
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

/*
 * O que faz: entra e sai com a conta Google, usando Credential Manager e Firebase Auth.
 * Por que existe: o app não tem mais senha própria.
 * O que quebra se sumir: ninguém consegue entrar.
 */
class GoogleAuthRepository(
    context: Context,
    private val auth: FirebaseAuth,
    private val clientIdWeb: String,
) {
    private val gerenciador = CredentialManager.create(context)

    // Avisa sempre que alguém entra ou sai.
    val usuario: Flow<UsuarioAuth?> = callbackFlow {
        val ouvinte = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.paraModelo()) }
        auth.addAuthStateListener(ouvinte)
        awaitClose { auth.removeAuthStateListener(ouvinte) }
    }.distinctUntilChanged()

    // Quem está logado agora, ou null.
    val usuarioAtual: UsuarioAuth?
        get() = auth.currentUser?.paraModelo()

    // Abre a janela do Google e devolve o token da conta escolhida, ou null se a credencial não for do Google.
    private suspend fun tokenDoGoogle(activity: Activity): String? {
        val opcao = GetSignInWithGoogleOption.Builder(clientIdWeb).build()
        val pedido = GetCredentialRequest.Builder().addCredentialOption(opcao).build()
        val credencial = gerenciador.getCredential(activity, pedido).credential
        if (credencial !is CustomCredential ||
            credencial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return null
        }
        return GoogleIdTokenCredential.createFrom(credencial.data).idToken
    }

    // Abre a janela do botão "Entrar com Google" e entra no Firebase com o token recebido.
    suspend fun entrar(activity: Activity): Resultado<Unit> = try {
        val token = tokenDoGoogle(activity)
        if (token != null) {
            auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
            Resultado.Sucesso(Unit)
        } else {
            Resultado.Falha(ErroApp.Desconhecido)
        }
    } catch (e: GetCredentialCancellationException) {
        Resultado.Falha(ErroApp.Cancelado)
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseNetworkException) {
        Resultado.Falha(ErroApp.SemConexao)
    } catch (e: Exception) {
        Resultado.Falha(ErroApp.Desconhecido)
    }

    // Pede a conta do Google de novo: o Firebase só exclui a conta de um login recente.
    // Devolve falha se a pessoa escolher uma conta diferente da que está logada.
    suspend fun confirmarIdentidade(activity: Activity): Resultado<Unit> = try {
        val usuario = auth.currentUser
        val token = tokenDoGoogle(activity)
        if (usuario == null || token == null) {
            Resultado.Falha(ErroApp.Desconhecido)
        } else {
            usuario.reauthenticate(GoogleAuthProvider.getCredential(token, null)).await()
            Resultado.Sucesso(Unit)
        }
    } catch (e: GetCredentialCancellationException) {
        Resultado.Falha(ErroApp.Cancelado)
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseNetworkException) {
        Resultado.Falha(ErroApp.SemConexao)
    } catch (e: Exception) {
        Resultado.Falha(ErroApp.Desconhecido)
    }

    // Exclui a conta do Firebase Authentication. Chamar depois de confirmarIdentidade e de apagar os dados.
    suspend fun excluirConta(): Resultado<Unit> = try {
        auth.currentUser?.delete()?.await()
        // Limpa a credencial para o Google não reentrar sozinho.
        gerenciador.clearCredentialState(ClearCredentialStateRequest())
        Resultado.Sucesso(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseNetworkException) {
        Resultado.Falha(ErroApp.SemConexao)
    } catch (e: Exception) {
        Resultado.Falha(ErroApp.Desconhecido)
    }

    // Sai do Firebase e limpa a credencial; sem o segundo passo o Google pode relogar sozinho.
    suspend fun sair(): Resultado<Unit> {
        auth.signOut()
        return try {
            gerenciador.clearCredentialState(ClearCredentialStateRequest())
            Resultado.Sucesso(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resultado.Falha(ErroApp.Desconhecido)
        }
    }

    // Copia do usuário do Firebase só o que o app usa.
    private fun FirebaseUser.paraModelo() =
        UsuarioAuth(uid, displayName.orEmpty(), email.orEmpty(), photoUrl?.toString())
}
