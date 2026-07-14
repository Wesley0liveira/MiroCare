package com.mirocare.app.ui.screens.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mirocare.app.R
import com.mirocare.app.ui.components.CountdownTimer
import com.mirocare.app.ui.components.DogIllustration
import com.mirocare.app.ui.components.EstadoMiro
import com.mirocare.app.ui.components.EstatisticaCard
import com.mirocare.app.utils.DateTimeUtils

@Composable
fun DashboardScreen(
    onAdministrarAgora: () -> Unit,
    onVerHistorico: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CabecalhoMiro(nomePerfil = uiState.perfil?.nome ?: "Miro")
        }

        item {
            ProximoMedicamentoCard(
                uiState = uiState,
                onAdministrarAgora = {
                    uiState.proximo?.let { viewModel.administrarAgora(it) }
                    onAdministrarAgora()
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EstatisticaCard(
                    titulo = stringResource(R.string.dashboard_medicamentos_ativos),
                    valor = uiState.medicamentosAtivos.toString(),
                    icone = Icons.Filled.Medication,
                    modifier = Modifier.weight(1f)
                )
                EstatisticaCard(
                    titulo = stringResource(R.string.dashboard_adesao),
                    valor = "${uiState.adesaoPercentual.toInt()}%",
                    icone = Icons.Filled.CheckCircle,
                    cor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            EstatisticaCard(
                titulo = stringResource(R.string.dashboard_dias_restantes),
                valor = uiState.diasRestantesTratamento?.toString() ?: "—",
                icone = Icons.Filled.DateRange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = stringResource(R.string.historico_titulo),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                onClick = onVerHistorico
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ver histórico completo", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun CabecalhoMiro(nomePerfil: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = R.drawable.ic_miro_photo_placeholder),
            contentDescription = nomePerfil,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.size(16.dp))
        Column {
            Text(text = "Olá! 🐾", style = MaterialTheme.typography.bodyMedium)
            Text(text = nomePerfil, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ProximoMedicamentoCard(
    uiState: DashboardUiState,
    onAdministrarAgora: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val proximo = uiState.proximo

            if (proximo == null) {
                DogIllustration(estado = EstadoMiro.DEITADO)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.dashboard_nenhum_pendente),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                val faltamMenosDeUmaHora = proximo.horarioMillis - DateTimeUtils.agora() <= 60 * 60 * 1000
                DogIllustration(estado = if (faltamMenosDeUmaHora) EstadoMiro.ANDANDO else EstadoMiro.SENTADO)

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.dashboard_proximo_medicamento),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = proximo.medicamento.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${proximo.medicamento.dose} • ${DateTimeUtils.formatarHora(proximo.horarioMillis)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(12.dp))
                CountdownTimer(horarioAlvoMillis = proximo.horarioMillis)

                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onAdministrarAgora, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.dashboard_administrar_agora))
                }
            }
        }
    }
}
