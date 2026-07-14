package com.mirocare.app.ui.screens.medicamentos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mirocare.app.R
import com.mirocare.app.data.local.entity.FrequenciaTipo
import com.mirocare.app.utils.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroMedicamentoScreen(
    medicamentoId: Long?,
    onSalvarConcluido: () -> Unit,
    onVoltar: () -> Unit,
    viewModel: CadastroMedicamentoViewModel = viewModel()
) {
    LaunchedEffect(medicamentoId) {
        medicamentoId?.let { viewModel.carregarParaEdicao(it) }
    }

    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(estado.salvo) {
        if (estado.salvo) onSalvarConcluido()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.med_novo)) },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = estado.nome,
                onValueChange = viewModel::atualizarNome,
                label = { Text(stringResource(R.string.med_nome)) },
                modifier = Modifier.fillMaxWidth(),
                isError = !estado.nomeValido && estado.nome.isNotEmpty()
            )

            OutlinedTextField(
                value = estado.dose,
                onValueChange = viewModel::atualizarDose,
                label = { Text(stringResource(R.string.med_dose)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.observacoes,
                onValueChange = viewModel::atualizarObservacoes,
                label = { Text(stringResource(R.string.med_observacoes)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = estado.horario,
                onValueChange = viewModel::atualizarHorario,
                label = { Text(stringResource(R.string.med_horario) + " (HH:mm)") },
                placeholder = { Text("08:00") },
                modifier = Modifier.fillMaxWidth()
            )

            FrequenciaDropdown(
                selecionada = estado.frequencia,
                onSelecionar = viewModel::atualizarFrequencia
            )

            if (estado.frequencia == FrequenciaTipo.PERSONALIZADO) {
                OutlinedTextField(
                    value = estado.intervaloPersonalizadoHoras,
                    onValueChange = viewModel::atualizarIntervaloPersonalizado,
                    label = { Text("Intervalo personalizado (horas)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SeletorData(
                titulo = stringResource(R.string.med_data_inicio),
                dataMillis = estado.dataInicio,
                onDataSelecionada = viewModel::atualizarDataInicio
            )

            SeletorDataOpcional(
                titulo = stringResource(R.string.med_data_fim),
                dataMillis = estado.dataFim,
                onDataSelecionada = viewModel::atualizarDataFim
            )

            Button(
                onClick = viewModel::salvar,
                enabled = estado.formularioValido && !estado.salvando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.med_salvar))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrequenciaDropdown(
    selecionada: FrequenciaTipo,
    onSelecionar: (FrequenciaTipo) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    val opcoes = FrequenciaTipo.values()

    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
        OutlinedTextField(
            value = rotuloFrequencia(selecionada),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.med_frequencia)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
        )
        androidx.compose.material3.ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(rotuloFrequencia(opcao)) },
                    onClick = {
                        onSelecionar(opcao)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun rotuloFrequencia(tipo: FrequenciaTipo): String = when (tipo) {
    FrequenciaTipo.DIARIO -> stringResource(R.string.freq_diario)
    FrequenciaTipo.A_CADA_12H -> stringResource(R.string.freq_12h)
    FrequenciaTipo.A_CADA_24H -> stringResource(R.string.freq_24h)
    FrequenciaTipo.A_CADA_48H -> stringResource(R.string.freq_48h)
    FrequenciaTipo.SEMANAL -> stringResource(R.string.freq_semanal)
    FrequenciaTipo.PERSONALIZADO -> stringResource(R.string.freq_personalizado)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorData(
    titulo: String,
    dataMillis: Long,
    onDataSelecionada: (Long) -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = DateTimeUtils.formatarData(dataMillis),
        onValueChange = {},
        readOnly = true,
        label = { Text(titulo) },
        modifier = Modifier
            .fillMaxWidth()
            .clickableSemToque { mostrarDialogo = true }
    )

    if (mostrarDialogo) {
        val estadoPicker = rememberDatePickerState(initialSelectedDateMillis = dataMillis)
        DatePickerDialog(
            onDismissRequest = { mostrarDialogo = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoPicker.selectedDateMillis?.let { onDataSelecionada(it) }
                    mostrarDialogo = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoPicker)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorDataOpcional(
    titulo: String,
    dataMillis: Long?,
    onDataSelecionada: (Long?) -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = dataMillis?.let { DateTimeUtils.formatarData(it) } ?: "Indeterminado",
        onValueChange = {},
        readOnly = true,
        label = { Text(titulo) },
        trailingIcon = {
            if (dataMillis != null) {
                IconButton(onClick = { onDataSelecionada(null) }) {
                    Text("×", style = MaterialTheme.typography.titleLarge)
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickableSemToque { mostrarDialogo = true }
    )

    if (mostrarDialogo) {
        val estadoPicker = rememberDatePickerState(initialSelectedDateMillis = dataMillis)
        DatePickerDialog(
            onDismissRequest = { mostrarDialogo = false },
            confirmButton = {
                TextButton(onClick = {
                    onDataSelecionada(estadoPicker.selectedDateMillis)
                    mostrarDialogo = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoPicker)
        }
    }
}

@Composable
private fun Modifier.clickableSemToque(onClick: () -> Unit): Modifier =
    this.then(androidx.compose.foundation.clickable(onClick = onClick))
