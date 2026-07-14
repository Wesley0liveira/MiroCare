package com.mirocare.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.mirocare.app.MiroCareApp
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.utils.DateTimeUtils
import com.mirocare.app.utils.FrequenciaCalculator
import androidx.compose.ui.graphics.Color as ComposeColor

/**
 * Widget do MiroCare (Jetpack Glance, baseado em Compose).
 * Suporta tamanhos pequeno/medio/grande via resizeMode no mirocare_widget_info.xml
 * e muda de cor automaticamente conforme o status do proximo medicamento:
 * verde (em dia) / amarelo (proximo) / vermelho (atrasado).
 */
class MiroCareWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as MiroCareApp
        val ativos = app.medicamentoRepository.listarAtivos()
        val proximo = ativos
            .mapNotNull { med -> FrequenciaCalculator.proximoHorario(med)?.let { med to it } }
            .minByOrNull { it.second }

        provideContent {
            WidgetContent(proximo?.first, proximo?.second)
        }
    }
}

@Composable
private fun WidgetContent(medicamento: Medicamento?, horarioMillis: Long?) {
    val agora = DateTimeUtils.agora()
    val corFundo = when {
        medicamento == null || horarioMillis == null -> ComposeColor(0xFF4FA26D) // verde: em dia
        horarioMillis < agora -> ComposeColor(0xFFD64545) // vermelho: atrasado
        horarioMillis - agora <= 60 * 60 * 1000 -> ComposeColor(0xFFF2B705) // amarelo: proximo (<=1h)
        else -> ComposeColor(0xFF4FA26D) // verde: em dia
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(corFundo))
            .padding(16.dp)
    ) {
        Row {
            Text(
                text = "🐶 MIRO",
                style = TextStyle(fontWeight = FontWeight.Bold, color = ColorProvider(ComposeColor.White))
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = "Próximo remédio:",
            style = TextStyle(color = ColorProvider(ComposeColor.White))
        )

        if (medicamento != null && horarioMillis != null) {
            Text(
                text = medicamento.nome,
                style = TextStyle(fontWeight = FontWeight.Bold, color = ColorProvider(ComposeColor.White))
            )
            Text(
                text = DateTimeUtils.formatarHora(horarioMillis),
                style = TextStyle(fontWeight = FontWeight.Bold, color = ColorProvider(ComposeColor.White))
            )

            val restanteMin = ((horarioMillis - agora) / 60000).coerceAtLeast(0)
            Text(
                text = if (horarioMillis < agora) "Atrasado!" else "Faltam $restanteMin min",
                style = TextStyle(color = ColorProvider(ComposeColor.White))
            )
        } else {
            Text(
                text = "Nenhum pendente 🎉",
                style = TextStyle(fontWeight = FontWeight.Bold, color = ColorProvider(ComposeColor.White))
            )
        }
    }
}
