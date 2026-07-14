package com.mirocare.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mirocare.app.MiroCareApp
import kotlinx.coroutines.launch

/**
 * Reagenda todos os alarmes de medicamentos ativos apos reinicio do dispositivo
 * ou atualizacao do aplicativo, ja que o AlarmManager perde os alarmes agendados
 * quando o dispositivo e' desligado.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val app = context.applicationContext as MiroCareApp
        val scheduler = AlarmScheduler(context)

        app.applicationScope.launch {
            val medicamentosAtivos = app.medicamentoRepository.listarAtivos()
            medicamentosAtivos.forEach { medicamento ->
                scheduler.agendarProximo(medicamento)
            }
        }
    }
}
