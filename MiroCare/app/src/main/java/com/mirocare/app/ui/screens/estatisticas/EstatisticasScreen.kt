package com.mirocare.app.ui.screens.estatisticas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mirocare.app.ui.components.EstatisticaCard
import com.mirocare.app.utils.DateTimeUtils

@Composable
fun EstatisticasScreen(viewModel: EstatisticasViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Estatísticas", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        EstatisticaCard(
            titulo = "Adesão ao tratamento (30 dias)",
            valor = "${uiState.taxaAdesao.toInt()}%",
            icone = Icons.Filled.CheckCircle,
            cor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.fillMaxWidth()
        )
        LinearProgressIndicator(
            progress = { uiState.taxaAdesao / 100f },
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EstatisticaCard(
                titulo = "Medicamentos ativos",
                valor = uiState.medicamentosAtivos.toString(),
                icone = Icons.Filled.Medication,
                modifier = Modifier.weight(1f)
            )
            EstatisticaCard(
                titulo = "Dias restantes",
                valor = uiState.diasRestantes?.toString() ?: "—",
                icone = Icons.Filled.DateRange,
                modifier = Modifier.weight(1f)
            )
        }

        EstatisticaCard(
            titulo = "Último medicamento administrado",
            valor = uiState.ultimoAdministrado?.let {
                "${it.medicamentoNome} — ${it.dataHoraRegistro?.let { t -> DateTimeUtils.formatarDataHora(t) } ?: ""}"
            } ?: "Nenhum registro ainda",
            icone = Icons.Filled.Schedule,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
