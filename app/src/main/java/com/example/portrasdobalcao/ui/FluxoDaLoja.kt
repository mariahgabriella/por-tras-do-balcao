package com.example.portrasdobalcao.ui

import com.example.portrasdobalcao.data.firebase.SessaoRepository
import com.example.portrasdobalcao.domain.model.EstadoSessao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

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
    combine(estado.filterIsInstance<EstadoSessao.ComLoja>(), tentativa) { loja, vez -> loja to vez }
        .flatMapLatest { (loja, _) ->
            dados(loja)
                .map<T, UiState<T>> { UiState.Sucesso(it) }
                .onStart { emit(UiState.Carregando) }
                .catch { emit(UiState.Erro(erroDeLeitura(it))) }
        }
