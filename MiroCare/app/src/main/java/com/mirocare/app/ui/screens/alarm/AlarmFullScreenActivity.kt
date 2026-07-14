package com.mirocare.app.ui.screens.alarm

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mirocare.app.R
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.ui.theme.MiroCareTheme
import com.mirocare.app.utils.Constants

/**
 * Tela de alarme em tela cheia, exibida sobre a tela de bloqueio quando um
 * medicamento esta na hora. Contem as acoes "JA DEI" e "LEMBRAR EM 10 MIN".
 */
class AlarmFullScreenActivity : ComponentActivity() {

    private val viewModel: AlarmViewModel by viewModels()
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configurarTelaSobreBloqueio()

        val medicamentoId = intent.getLongExtra(Constants.EXTRA_MEDICAMENTO_ID, -1L)
        val dataHoraAgendada = intent.getLongExtra(Constants.EXTRA_DATA_HORA_AGENDADA, System.currentTimeMillis())
        viewModel.carregar(medicamentoId)

        iniciarAlertaSonoroEVibracao()

        setContent {
            MiroCareTheme {
                val medicamento by viewModel.medicamento.collectAsState()
                AlarmScreenContent(
                    medicamento = medicamento,
                    onJaDei = {
                        pararAlerta()
                        viewModel.marcarComoAdministrado(medicamentoId, dataHoraAgendada) { finish() }
                    },
                    onLembrarDepois = {
                        pararAlerta()
                        viewModel.lembrarEm10Minutos(medicamentoId, dataHoraAgendada) { finish() }
                    }
                )
            }
        }
    }

    private fun configurarTelaSobreBloqueio() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }

    private fun iniciarAlertaSonoroEVibracao() {
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                val uri = android.net.Uri.parse("android.resource://$packageName/${R.raw.alarm_sound}")
                setDataSource(this@AlarmFullScreenActivity, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            // Falha silenciosa se o arquivo de som placeholder estiver vazio;
            // a notificacao do canal ja possui som/vibracao proprios como fallback.
        }

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
        }
        val padrao = longArrayOf(0, 500, 250, 500)
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(android.os.VibrationEffect.createWaveform(padrao, 0))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(padrao, 0)
            }
        }
    }

    private fun pararAlerta() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
        vibrator?.cancel()
    }

    override fun onDestroy() {
        pararAlerta()
        super.onDestroy()
    }
}

@Composable
private fun AlarmScreenContent(
    medicamento: Medicamento?,
    onJaDei: () -> Unit,
    onLembrarDepois: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_miro_photo_placeholder),
                contentDescription = null,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.alarm_hora_do_remedio),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = medicamento?.nome ?: "",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = medicamento?.dose ?: "",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (!medicamento?.observacoes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = medicamento?.observacoes.orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onJaDei,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(stringResource(R.string.alarm_ja_dei), style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onLembrarDepois,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(stringResource(R.string.alarm_lembrar_10), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
