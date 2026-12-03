package com.example.portrasdobalcao.domain.repository

import com.example.portrasdobalcao.domain.Resultado

/*
 * O que faz: descreve como a foto de um produto é guardada e enviada.
 * Por que existe: a tela não conhece o Storage nem o WorkManager.
 * O que quebra se sumir: o formulário não consegue salvar fotos.
 */
interface FotoRepository {
    // Reduz a imagem, guarda no aparelho e agenda o envio para quando houver internet.
    suspend fun guardarEEnviar(lojaId: String, produtoId: String, origem: String): Resultado<Unit>

    // Caminho do arquivo que ainda não subiu, ou null.
    fun arquivoPendente(produtoId: String): String?
}
