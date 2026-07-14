package com.mirocare.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import com.mirocare.app.data.local.AppDatabase
import com.mirocare.app.data.repository.HistoricoRepository
import com.mirocare.app.data.repository.MedicamentoRepository
import com.mirocare.app.data.repository.PerfilRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Application class do MiroCare.
 * Cria o banco Room, os repositorios (usados como um service-locator simples,
 * sem framework de DI) e o canal de notificacao de alarmes.
 */
class MiroCareApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob())

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val medicamentoRepository: MedicamentoRepository by lazy {
        MedicamentoRepository(database.medicamentoDao())
    }
    val historicoRepository: HistoricoRepository by lazy {
        HistoricoRepository(database.historicoDao())
    }
    val perfilRepository: PerfilRepository by lazy {
        PerfilRepository(database.perfilDao())
    }

    override fun onCreate() {
        super.onCreate()
        criarCanalNotificacao()
    }

    private fun criarCanalNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val somAlarme: Uri = Uri.parse("android.resource://$packageName/${R.raw.alarm_sound}")
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CANAL_ALARMES,
                getString(R.string.notification_channel_alarmes),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.notification_channel_alarmes_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500)
                setSound(somAlarme, audioAttributes)
                lockscreenVisibility = NotificationManager.IMPORTANCE_HIGH
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CANAL_ALARMES = "mirocare_alarmes"
    }
}
