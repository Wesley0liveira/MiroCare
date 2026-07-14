package com.mirocare.app.ui.screens.estatisticas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.utils.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class EstatisticasUiState(
    val taxaAdesao: Float = 100f,
    val diasRestantes: Int? = null,
    val medicamentosAtivos: Int = 0,
    val ultimoAdministrado: HistoricoRegistro? = null,
    val carregando: Boolean = true
)

class EstatisticasViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp

    private val _uiState = MutableStateFlow(EstatisticasUiState())
    val uiState: StateFlow<EstatisticasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                app.medicamentoRepository.observarAtivos(),
                app.historicoRepository.observarUltimoAdministrado()
            ) { ativos, ultimo -> ativos to ultimo }
                .collect { (ativos, ultimo) ->
                    val agora = DateTimeUtils.agora()
                    val inicioMes = DateTimeUtils.inicioDoDia(agora) - 29L * 24 * 60 * 60 * 1000
                    val adesao = app.historicoRepository.calcularTaxaAdesao(inicioMes, agora)

                    val comDataFim = ativos.mapNotNull { it.dataFim }
                    val diasRestantes = if (comDataFim.isEmpty()) null else {
                        ((comDataFim.max() - agora) / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(0)
                    }

                    _uiState.value = EstatisticasUiState(
                        taxaAdesao = adesao,
                        diasRestantes = diasRestantes,
                        medicamentosAtivos = ativos.size,
                        ultimoAdministrado = ultimo,
                        carregando = false
                    )
                }
        }
    }
}
