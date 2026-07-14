package com.mirocare.app.ui.screens.perfil

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.mirocare.app.utils.DateTimeUtils

@Composable
fun PerfilScreen(viewModel: PerfilViewModel = viewModel()) {
    val perfil by viewModel.perfil.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_miro_photo_placeholder),
            contentDescription = perfil.nome,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
        )
        Text(perfil.nome, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = perfil.nome,
            onValueChange = { novo -> viewModel.atualizarCampo { it.copy(nome = novo) } },
            label = { Text(stringResource(R.string.perfil_nome)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = perfil.pesoKg?.toString().orEmpty(),
            onValueChange = { novo -> viewModel.atualizarCampo { it.copy(pesoKg = novo.toFloatOrNull()) } },
            label = { Text(stringResource(R.string.perfil_peso)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = perfil.dataNascimento?.let { DateTimeUtils.formatarData(it) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.perfil_nascimento)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = perfil.veterinario.orEmpty(),
            onValueChange = { novo -> viewModel.atualizarCampo { it.copy(veterinario = novo) } },
            label = { Text(stringResource(R.string.perfil_veterinario)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = perfil.observacoes.orEmpty(),
            onValueChange = { novo -> viewModel.atualizarCampo { it.copy(observacoes = novo) } },
            label = { Text(stringResource(R.string.perfil_observacoes)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Button(onClick = viewModel::salvar, modifier = Modifier.fillMaxWidth()) {
            Text("Salvar perfil")
        }
    }
}
