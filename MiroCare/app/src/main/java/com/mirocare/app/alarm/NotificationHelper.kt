package com.mirocare.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.mirocare.app.MiroCareApp
import com.mirocare.app.R
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.ui.screens.alarm.AlarmFullScreenActivity
import com.mirocare.app.utils.Constants

/**
 * Constroi e dispara a notificacao de alta prioridade com fullScreenIntent
 * que abre a tela de alarme em tela cheia, mesmo com o dispositivo bloqueado.
 */
object NotificationHelper {

    fun exibirNotificacaoAlarme(context: Context, medicamento: Medicamento, dataHoraAgendada: Long) {
        val fullScreenIntent = Intent(context, AlarmFullScreenActivity::class.java).apply {
            putExtra(Constants.EXTRA_MEDICAMENTO_ID, medicamento.id)
            putExtra(Constants.EXTRA_DATA_HORA_AGENDADA, dataHoraAgendada)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_NO_USER_ACTION
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            medicamento.id.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, MiroCareApp.CANAL_ALARMES)
            .setSmallIcon(R.drawable.ic_notification_pill)
            .setContentTitle(context.getString(R.string.alarm_hora_do_remedio))
            .setContentText("${medicamento.nome} • ${medicamento.dose}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setAutoCancel(true)
            .setOngoing(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(medicamento.id.toInt(), notification)
    }

    fun cancelarNotificacao(context: Context, medicamentoId: Long) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(medicamentoId.toInt())
    }
}
