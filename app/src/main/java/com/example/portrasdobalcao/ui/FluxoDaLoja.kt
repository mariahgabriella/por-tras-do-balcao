package com.example.portrasdobalcao.ui

import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.model.EstadoSessao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.transformLatest

// Quanto esperamos a sessão trazer a loja antes de mostrar erro.
private const val PRAZO_DA_SESSAO_MS = 10_000L

// Entrega a loja assim que a sessão a tiver; se passar 10 s sem loja, entrega null.
// Por que: depois que o Android mata o processo, a sessão demora a voltar e a tela ficava carregando para sempre.
@OptIn(ExperimentalCoroutinesApi::class)
fun SessaoRepository.lojaOuNulo(): Flow<EstadoSessao.ComLoja?> =
    estado.transformLatest { sessao ->
        if (sessao is EstadoSessao.ComLoja) {
            emit(sessao)
        } else {
            delay(PRAZO_DA_SESSAO_MS)
            emit(null)
        }
    }.distinctUntilChanged()

// Espera a loja uma vez (até 10 s). Os ViewModels chamam de novo quando a pessoa toca em "Tentar de novo".
suspend fun SessaoRepository.esperarLoja(): EstadoSessao.ComLoja? = lojaOuNulo().first()

/*
 * O que faz: observa os dados da loja atual e entrega um UiState.
 * Por que existe: quase toda tela precisa recomeçar quando a loja muda ou ao tentar de novo.
 * O que quebra se sumir: os ViewModels repetiriam essa montagem.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> SessaoRepository.observarDaLoja(
    tentativa: MutableStateFlow<Int>,
    dados: (EstadoSessao.ComLoja) -> Flow<T>,
): Flow<UiState<T>> =
    combine(lojaOuNulo(), tentativa) { loja, vez -> loja to vez }
        .flatMapLatest { (loja, _) ->
            if (loja == null) return@flatMapLatest flow<UiState<T>> { emit(UiState.Erro(ErroApp.SemConexao)) }
            dados(loja)
                .map<T, UiState<T>> { UiState.Sucesso(it) }
                .onStart { emit(UiState.Carregando) }
                .catch { emit(UiState.Erro(erroDeLeitura(it))) }
        }
