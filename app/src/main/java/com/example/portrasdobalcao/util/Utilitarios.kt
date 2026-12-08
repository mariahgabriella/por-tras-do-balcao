package com.example.portrasdobalcao.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.text.NumberFormat
import java.text.Normalizer
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException

/** Cria uma ViewModelProvider.Factory a partir de uma lambda (sem Hilt). */
fun <VM : ViewModel> fabrica(criar: () -> VM): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = criar() as T
    }
