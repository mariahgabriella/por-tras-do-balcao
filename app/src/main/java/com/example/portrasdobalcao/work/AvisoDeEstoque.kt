package com.example.portrasdobalcao.work

import androidx.compose.material.icons.automirrored.outlined.List
import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Produto
import com.example.portrasdobalcao.ui.navigation.NavTarget
import com.example.portrasdobalcao.ui.navigation.intentParaDestino

private const val CANAL_ESTOQUE_BAIXO = "estoque_baixo"
private const val ID_DO_AVISO = 1

/*
 * O que faz: cria o canal e mostra uma única notificação com os produtos que entraram em estoque baixo.
 * Por que existe: é o que a pessoa vê quando o app está fechado.
 * O que quebra se sumir: o estoque baixo deixa de avisar.
 */

// Obrigatório a partir do Android 8; nas versões antigas a biblioteca ignora.
fun criarCanalDeEstoque(context: Context) {
    val canal = NotificationChannelCompat
        .Builder(CANAL_ESTOQUE_BAIXO, NotificationManagerCompat.IMPORTANCE_DEFAULT)
        .setName(context.getString(R.string.aviso_canal))
        .build()
    NotificationManagerCompat.from(context).createNotificationChannel(canal)
}

// Devolve falso se o Android não deixa avisar.
fun avisarEstoqueBaixo(context: Context, novos: List<Produto>): Boolean {
    val gerente = NotificationManagerCompat.from(context)
    val semPermissao = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    if (semPermissao || !gerente.areNotificationsEnabled()) return false

    val abrir = PendingIntent.getActivity(
        context,
        ID_DO_AVISO,
        intentParaDestino(context, NavTarget.EstoqueBaixo),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val nomes = novos.joinToString { it.nome }
    val aviso = NotificationCompat.Builder(context, CANAL_ESTOQUE_BAIXO)
        .setSmallIcon(R.drawable.ic_notificacao)
        .setContentTitle(
            context.resources.getQuantityString(R.plurals.aviso_estoque_baixo, novos.size, novos.size)
        )
        .setContentText(nomes)
        .setStyle(NotificationCompat.BigTextStyle().bigText(nomes))
        .setContentIntent(abrir)
        .setAutoCancel(true)
        .build()
    gerente.notify(ID_DO_AVISO, aviso)
    return true
}
