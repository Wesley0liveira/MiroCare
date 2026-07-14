package com.mirocare.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.mirocare.app.MiroCareApp
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.StatusRegistro
import com.mirocare.app.utils.Constants
import kotlinx.coroutines.launch

/**
 * Recebe o disparo do AlarmManager. Acorda o dispositivo por um curto periodo
 * (wake lock), registra um HistoricoRegistro como PENDENTE/ATRASADO e
 * exibe a notificacao de alta prioridade com tela cheia.
 * Tambem reagenda o proximo ciclo do medicamento (para que a recorrencia continue).
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicamentoId = intent.getLongExtra(Constants.EXTRA_MEDICAMENTO_ID, -1L)
        val dataHoraAgendada = intent.getLongExtra(Constants.EXTRA_DATA_HORA_AGENDADA, System.currentTimeMillis())
        if (medicamentoId == -1L) return

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "MiroCare:AlarmWakeLock"
        )
        wakeLock.acquire(60_000L)

        val app = context.applicationContext as MiroCareApp

        app.applicationScope.launch {
            try {
                val medicamento = app.medicamentoRepository.buscarPorId(medicamentoId) ?: return@launch

                val existente = app.historicoRepository.buscarPorMedicamentoEHorario(medicamentoId, dataHoraAgendada)
                if (existente == null) {
                    app.historicoRepository.registrar(
                        HistoricoRegistro(
                            medicamentoId = medicamento.id,
                            medicamentoNome = medicamento.nome,
                            dose = medicamento.dose,
                            dataHoraAgendada = dataHoraAgendada,
                            status = StatusRegistro.PENDENTE
                        )
                    )
                }

                NotificationHelper.exibirNotificacaoAlarme(context, medicamento, dataHoraAgendada)

                // Reagenda o proximo ciclo (ex.: proximo dia, proximas 12h, etc.)
                val scheduler = AlarmScheduler(context)
                val proximoMedicamento = medicamento.copy()
                val proximoHorario = com.mirocare.app.utils.FrequenciaCalculator.proximoHorario(
                    proximoMedicamento,
                    apartirDe = dataHoraAgendada + 60_000L
                )
                if (proximoMedicamento.ativo && proximoHorario != null) {
                    scheduler.agendarEm(proximoMedicamento, proximoHorario)
                }
            } finally {
                if (wakeLock.isHeld) wakeLock.release()
            }
        }
    }
}
