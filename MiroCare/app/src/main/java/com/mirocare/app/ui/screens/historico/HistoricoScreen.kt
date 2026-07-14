package com.mirocare.app.ui.screens.historico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mirocare.app.R
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.StatusRegistro
import com.mirocare.app.utils.DateTimeUtils

@Composable
fun HistoricoScreen(
    onVoltar: () -> Unit,
    viewModel: HistoricoViewModel = viewModel()
) {
    val agrupado by viewModel.registrosAgrupadosPorDia.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResourceCompat()) },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            agrupado.forEach { (dia, registros) ->
                item {
                    Text(
                        text = dia,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                    )
                }
                items(registros) { registro -> LinhaHistorico(registro) }
            }
        }
    }
}

@Composable
private fun stringResourceCompat(): String = androidx.compose.ui.res.stringResource(R.string.historico_titulo)

@Composable
private fun LinhaHistorico(registro: HistoricoRegistro) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = DateTimeUtils.formatarHora(registro.dataHoraAgendada))
            Text(text = registro.medicamentoNome, fontWeight = FontWeight.Medium)
        }
        Text(
            text = rotuloStatus(registro.status),
            color = corStatus(registro.status)
        )
    }
}

@Composable
private fun rotuloStatus(status: StatusRegistro): String = when (status) {
    StatusRegistro.ADMINISTRADO -> "✅ " + androidx.compose.ui.res.stringResource(R.string.status_administrado)
    StatusRegistro.ATRASADO -> "⚠️ " + androidx.compose.ui.res.stringResource(R.string.status_atrasado)
    StatusRegistro.PENDENTE -> "⏳ " + androidx.compose.ui.res.stringResource(R.string.status_pendente)
    StatusRegistro.PULADO -> "⛔ " + androidx.compose.ui.res.stringResource(R.string.status_pulado)
    StatusRegistro.LEMBRAR_DEPOIS -> "⏰ lembrete adiado"
}

@Composable
private fun corStatus(status: StatusRegistro): Color = when (status) {
    StatusRegistro.ADMINISTRADO -> MaterialTheme.colorScheme.secondary
    StatusRegistro.ATRASADO -> MaterialTheme.colorScheme.error
    StatusRegistro.PENDENTE -> MaterialTheme.colorScheme.tertiary
    StatusRegistro.PULADO -> MaterialTheme.colorScheme.error
    StatusRegistro.LEMBRAR_DEPOIS -> MaterialTheme.colorScheme.tertiary
}
