package com.mirocare.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.utils.Constants
import com.mirocare.app.utils.FrequenciaCalculator

/**
 * Responsavel por agendar e cancelar os alarmes exatos de cada medicamento
 * usando AlarmManager.setExactAndAllowWhileIdle, garantindo disparo mesmo
 * com o aplicativo fechado ou o dispositivo em Doze mode.
 */
class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun podeAgendarAlarmesExatos(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true
    }

    /** Agenda o proximo alarme para o medicamento a partir de agora. */
    fun agendarProximo(medicamento: Medicamento) {
        val proximo = FrequenciaCalculator.proximoHorario(medicamento) ?: return
        agendarEm(medicamento, proximo)
    }

    fun agendarEm(medicamento: Medicamento, dataHoraAgendadaMillis: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(Constants.EXTRA_MEDICAMENTO_ID, medicamento.id)
            putExtra(Constants.EXTRA_DATA_HORA_AGENDADA, dataHoraAgendadaMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeParaMedicamento(medicamento.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (podeAgendarAlarmesExatos()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                dataHoraAgendadaMillis,
                pendingIntent
            )
        } else {
            // Fallback caso a permissao de alarme exato nao tenha sido concedida (Android 12+)
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                dataHoraAgendadaMillis,
                pendingIntent
            )
        }
    }

    fun reagendarComSnooze(medicamento: Medicamento) {
        val novoHorario = System.currentTimeMillis() + Constants.SNOOZE_MINUTOS * 60 * 1000L
        agendarEm(medicamento, novoHorario)
    }

    fun cancelar(medicamentoId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeParaMedicamento(medicamentoId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun requestCodeParaMedicamento(medicamentoId: Long): Int = medicamentoId.toInt()
}
