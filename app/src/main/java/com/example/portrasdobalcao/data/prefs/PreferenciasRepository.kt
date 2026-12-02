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
import androidx.datastore.preferences.preferencesDataStore
import com.example.portrasdobalcao.domain.ErroApp
import com.example.portrasdobalcao.domain.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

/*
 * O que faz: guarda as preferências do aparelho (tema, biometria, bloqueio e importação).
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

    // Salva o tema escolhido no Perfil.
    suspend fun salvarTema(tema: TemaApp) = gravar { it[CHAVE_TEMA] = tema.name }

    // Liga ou desliga o bloqueio do app.
    suspend fun salvarBiometriaAtiva(ativa: Boolean) = gravar { it[CHAVE_BIOMETRIA] = ativa }

    // Salva depois de quantos minutos o app bloqueia.
    suspend fun salvarBloqueioMinutos(minutos: Int) = gravar { it[CHAVE_BLOQUEIO] = minutos }

    // Marca que a importação da v1.0 já foi feita.
    suspend fun concluirImportacaoLegado() = gravar { it[CHAVE_IMPORTACAO] = true }

    // Ponto único de escrita: transforma falha de disco em Resultado.
    private suspend fun gravar(alterar: (MutablePreferences) -> Unit): Resultado<Unit> = try {
        dataStore.edit { alterar(it) }
        Resultado.Sucesso(Unit)
    } catch (e: IOException) {
        Resultado.Falha(ErroApp.Desconhecido)
    }

    private companion object {
        val CHAVE_TEMA = stringPreferencesKey("tema")
        val CHAVE_BIOMETRIA = booleanPreferencesKey("biometriaAtiva")
        val CHAVE_BLOQUEIO = intPreferencesKey("bloqueioMinutos")
        val CHAVE_IMPORTACAO = booleanPreferencesKey("importacaoLegadoConcluida")
    }
}
