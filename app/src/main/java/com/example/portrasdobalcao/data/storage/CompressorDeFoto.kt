package com.example.portrasdobalcao.data.storage

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.IOException

private const val LADO_MAXIMO_PX = 1024
private const val QUALIDADE_JPEG = 80

/*
 * O que faz: grava uma cópia menor da foto, em JPEG e já na posição certa.
 * Por que existe: a regra do Storage aceita no máximo 2 MB e a câmera gera fotos grandes.
 * O que quebra se sumir: o envio das fotos é recusado.
 */
fun comprimirFoto(resolver: ContentResolver, origem: Uri, destino: File) {
    fun abrir() = resolver.openInputStream(origem) ?: throw IOException("Imagem indisponível")

    // Primeiro só mede, para não carregar a imagem inteira na memória.
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    abrir().use { BitmapFactory.decodeStream(it, null, medidas) }
    val maior = maxOf(medidas.outWidth, medidas.outHeight)

    var amostra = 1
    while (maior / (amostra * 2) >= LADO_MAXIMO_PX) amostra *= 2
    val opcoes = BitmapFactory.Options().apply { inSampleSize = amostra }
    val imagem = abrir().use { BitmapFactory.decodeStream(it, null, opcoes) }
        ?: throw IOException("Imagem inválida")

    // A câmera costuma salvar deitado e anotar a rotação no EXIF.
    val orientacao = abrir().use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    }
    val graus = when (orientacao) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    val escala = minOf(1f, LADO_MAXIMO_PX.toFloat() / maxOf(imagem.width, imagem.height))
    val ajuste = Matrix().apply {
        postScale(escala, escala)
        postRotate(graus)
    }
    val pronta = Bitmap.createBitmap(imagem, 0, 0, imagem.width, imagem.height, ajuste, true)
    destino.outputStream().use { pronta.compress(Bitmap.CompressFormat.JPEG, QUALIDADE_JPEG, it) }
}
