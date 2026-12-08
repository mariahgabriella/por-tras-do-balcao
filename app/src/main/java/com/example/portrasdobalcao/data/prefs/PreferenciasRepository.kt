package com.example.portrasdobalcao.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import com.example.portrasdobalcao.domain.model.ResumoEstoqueBaixo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

/*
 * O que faz: guarda as preferências do aparelho (tema, biometria e tempo de bloqueio).
 * Por que existe: reúne as preferências no DataStore, sem bloquear a thread principal.
 * O que quebra se sumir: o app esquece o tema escolhido.
 */
enum class TemaApp { CLARO, ESCURO, SISTEMA }

// A migração traz o tema que a v1.0 guardava em SharedPreferences.
private val Context.dataStorePreferencias: DataStore<Preferences> by preferencesDataStore(
    name = "preferencias",
    produceMigrations = { contexto -> listOf(SharedPreferencesMigration(contexto, "preferencias_app")) },
)

class PreferenciasRepository(context: Context) {
    private val dataStore = context.applicationContext.dataStorePreferencias

    // Se o arquivo não puder ser lido, usa os valores padrão em vez de fechar o app.
    private val preferencias: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    val tema: Flow<TemaApp> = preferencias
        .map { p -> TemaApp.entries.firstOrNull { it.name == p[CHAVE_TEMA] } ?: TemaApp.SISTEMA }
        .distinctUntilChanged()

    val biometriaAtiva: Flow<Boolean> = preferencias
        .map { it[CHAVE_BIOMETRIA] ?: false }
        .distinctUntilChanged()

    // 0 significa "bloquear imediatamente".
    val bloqueioMinutos: Flow<Int> = preferencias
        .map { it[CHAVE_BLOQUEIO] ?: 0 }
        .distinctUntilChanged()

    // Fica verdadeiro depois que os dados da v1.0 foram importados.
    val importacaoLegadoConcluida: Flow<Boolean> = preferencias
        .map { it[CHAVE_IMPORTACAO] ?: false }
        .distinctUntilChanged()

    // Loja aberta por último; o trabalho em segundo plano não tem a sessão da tela.
    val lojaAtualId: Flow<String?> = preferencias
        .map { it[CHAVE_LOJA_ATUAL] }
        .distinctUntilChanged()

    // Nulo apaga: acontece quando a pessoa sai da conta ou da loja.
    suspend fun salvarLojaAtual(lojaId: String?) = gravar {
        if (lojaId == null) it.remove(CHAVE_LOJA_ATUAL) else it[CHAVE_LOJA_ATUAL] = lojaId
    }

    // Ids dos produtos em estoque baixo que já geraram aviso.
    val produtosJaAvisados: Flow<Set<String>> = preferencias
        .map { it[CHAVE_AVISADOS] ?: emptySet() }
        .distinctUntilChanged()

    suspend fun salvarProdutosAvisados(ids: Set<String>) = gravar { it[CHAVE_AVISADOS] = ids }

    // Desligado até a pessoa pedir no Perfil.
    val avisoEstoqueBaixo: Flow<Boolean> = preferencias
        .map { it[CHAVE_AVISO] ?: false }
        .distinctUntilChanged()

    // Ao desligar, esquece o que já foi avisado: religar avisa a situação atual.
    suspend fun salvarAvisoEstoqueBaixo(ligado: Boolean) = gravar {
        it[CHAVE_AVISO] = ligado
        if (!ligado) it.remove(CHAVE_AVISADOS)
    }

    // O que o widget mostra, gravado pelo trabalho em segundo plano.
    val resumoWidget: Flow<ResumoEstoqueBaixo?> = preferencias
        .map { p ->
            val quantidade = p[CHAVE_WIDGET_QUANTIDADE] ?: return@map null
            ResumoEstoqueBaixo(quantidade, p[CHAVE_WIDGET_NOMES].orEmpty().split('\n').filter { it.isNotEmpty() })
        }
        .distinctUntilChanged()

    // Nulo apaga, para o widget não mostrar dados de uma loja da qual se saiu.
    suspend fun salvarResumoWidget(resumo: ResumoEstoqueBaixo?) = gravar {
        if (resumo == null) {
            it.remove(CHAVE_WIDGET_QUANTIDADE)
            it.remove(CHAVE_WIDGET_NOMES)
        } else {
            it[CHAVE_WIDGET_QUANTIDADE] = resumo.quantidade
            it[CHAVE_WIDGET_NOMES] = resumo.primeirosNomes.joinToString("\n") { nome -> nome.replace('\n', ' ') }
        }
    }

    // Salva o tema escolhido no Perfil.
    // Marca que a importação da v1.0 já foi feita.
    suspend fun concluirImportacaoLegado() = gravar { it[CHAVE_IMPORTACAO] = true }

    suspend fun salvarTema(tema: TemaApp) = gravar { it[CHAVE_TEMA] = tema.name }

    // Liga ou desliga o bloqueio do app.
    suspend fun salvarBiometriaAtiva(ativa: Boolean) = gravar { it[CHAVE_BIOMETRIA] = ativa }

    // Salva depois de quantos minutos o app bloqueia.
    suspend fun salvarBloqueioMinutos(minutos: Int) = gravar { it[CHAVE_BLOQUEIO] = minutos }

    // Ponto único de escrita: transforma falha de disco em Resultado.
    private suspend fun gravar(alterar: (MutablePreferences) -> Unit): Resultado<Unit> = try {
        dataStore.edit { alterar(it) }
        Resultado.Sucesso(Unit)
    } catch (e: IOException) {
        Resultado.Falha(ErroApp.Desconhecido)
    }

    private companion object {
        val CHAVE_TEMA = stringPreferencesKey("tema")
        val CHAVE_IMPORTACAO = booleanPreferencesKey("importacaoLegadoConcluida")
        val CHAVE_LOJA_ATUAL = stringPreferencesKey("lojaAtualId")
        val CHAVE_AVISO = booleanPreferencesKey("avisoEstoqueBaixo")
        val CHAVE_WIDGET_QUANTIDADE = intPreferencesKey("widgetQuantidade")
        val CHAVE_WIDGET_NOMES = stringPreferencesKey("widgetNomes")
        val CHAVE_AVISADOS = stringSetPreferencesKey("produtosJaAvisados")
        val CHAVE_BIOMETRIA = booleanPreferencesKey("biometriaAtiva")
        val CHAVE_BLOQUEIO = intPreferencesKey("bloqueioMinutos")
    }
}
