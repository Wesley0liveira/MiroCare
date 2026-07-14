package com.mirocare.app.ui.screens.medicamentos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.ui.components.MedicamentoCard

@Composable
fun MedicamentosScreen(
    onNovoMedicamento: () -> Unit,
    onEditarMedicamento: (Long) -> Unit,
    viewModel: MedicamentosViewModel = viewModel()
) {
    val medicamentos by viewModel.medicamentos.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNovoMedicamento) {
                Icon(Icons.Filled.Add, contentDescription = "Novo medicamento")
            }
        }
    ) { padding ->
        if (medicamentos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Nenhum medicamento cadastrado ainda.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(medicamentos, key = { it.id }) { medicamento ->
                    MedicamentoListItem(
                        medicamento = medicamento,
                        onClick = { onEditarMedicamento(medicamento.id) },
                        onToggleAtivo = { viewModel.alternarAtivo(medicamento) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicamentoListItem(
    medicamento: Medicamento,
    onClick: () -> Unit,
    onToggleAtivo: () -> Unit
) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) {
            MedicamentoCard(
                medicamento = medicamento,
                corIndicador = if (medicamento.ativo) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                aoClicar = onClick
            )
        }
        Switch(checked = medicamento.ativo, onCheckedChange = { onToggleAtivo() })
    }
}
