package com.mirocare.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mirocare.app.utils.DateTimeUtils
import kotlinx.coroutines.delay

/**
 * Exibe uma contagem regressiva ate [horarioAlvoMillis], atualizando a cada segundo.
 */
@Composable
fun CountdownTimer(
    horarioAlvoMillis: Long,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium
) {
    var restante by remember(horarioAlvoMillis) {
        mutableLongStateOf(horarioAlvoMillis - DateTimeUtils.agora())
    }

    LaunchedEffect(horarioAlvoMillis) {
        while (true) {
            restante = horarioAlvoMillis - DateTimeUtils.agora()
            delay(1000L)
        }
    }

    Text(
        text = DateTimeUtils.formatarContagemRegressiva(restante),
        style = style,
        modifier = modifier
    )
}
