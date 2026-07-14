package com.mirocare.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mirocare.app.R

/**
 * Estados de humor/situacao do Miro, cada um associado a uma ilustracao.
 * As imagens em drawable/ic_dog_*.xml sao placeholders: substitua pelos
 * arquivos de ilustracao reais fornecidos pelo usuario (mesmos nomes).
 */
enum class EstadoMiro(val drawableRes: Int) {
    SENTADO(R.drawable.ic_dog_sitting),          // tela inicial
    ANDANDO(R.drawable.ic_dog_walking),           // proximo medicamento se aproximando
    SORRINDO(R.drawable.ic_dog_smiling),          // medicamento administrado
    LAMBENDO_PATA(R.drawable.ic_dog_licking_paw), // lembrete de alimentacao / jejum
    DEITADO(R.drawable.ic_dog_lying)              // nenhum medicamento pendente
}

@Composable
fun DogIllustration(
    estado: EstadoMiro,
    modifier: Modifier = Modifier,
    tamanho: androidx.compose.ui.unit.Dp = 160.dp
) {
    Image(
        painter = painterResource(id = estado.drawableRes),
        contentDescription = estado.name,
        modifier = modifier.size(tamanho)
    )
}
