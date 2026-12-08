package com.kaigang.balcao.domain.repository

import com.kaigang.balcao.domain.Resultado
import com.kaigang.balcao.domain.model.ArquivoGerado

/*
 * O que faz: descreve como o app guarda os arquivos que gera.
 * Por que existe: os ViewModels não lidam com pastas do Android.
 * O que quebra se sumir: nada pode ser exportado.
 */
interface ArquivoRepository {
    suspend fun gravar(nome: String, mime: String, conteudo: ByteArray): Resultado<ArquivoGerado>

    // Lê um arquivo escolhido pelo usuário. Recusa os grandes demais.
    suspend fun ler(origem: String): Resultado<ByteArray>

    // Apaga o que tem mais de um dia.
    suspend fun limparAntigos()
}
