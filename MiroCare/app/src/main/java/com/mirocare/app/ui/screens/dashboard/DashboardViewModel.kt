package com.mirocare.app.ui.screens.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.alarm.AlarmScheduler
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.data.local.entity.PerfilMiro
import com.mirocare.app.data.local.entity.StatusRegistro
import com.mirocare.app.utils.DateTimeUtils
import com.mirocare.app.utils.FrequenciaCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProximoMedicamentoUi(
    val medicamento: Medicamento,
    val horarioMillis: Long
)

data class DashboardUiState(
    val perfil: PerfilMiro? = null,
    val proximo: ProximoMedicamentoUi? = null,
    val medicamentosAtivos: Int = 0,
    val adesaoPercentual: Float = 100f,
    val diasRestantesTratamento: Int? = null,
    val carregando: Boolean = true
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp
    private val scheduler = AlarmScheduler(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        carregar()
    }

    private fun carregar() {
        viewModelScope.launch {
            combine(
                app.perfilRepository.observarPerfil(),
                app.medicamentoRepository.observarAtivos()
            ) { perfil, ativos -> perfil to ativos }
                .collect { (perfil, ativos) ->
                    val proximo = calcularProximo(ativos)
                    val diasRestantes = calcularDiasRestantes(ativos)
                    val agora = DateTimeUtils.agora()
                    val inicioMes = DateTimeUtils.inicioDoDia(agora) - 29L * 24 * 60 * 60 * 1000
                    val adesao = app.historicoRepository.calcularTaxaAdesao(inicioMes, agora)

                    _uiState.value = DashboardUiState(
                        perfil = perfil,
                        proximo = proximo,
                        medicamentosAtivos = ativos.size,
                        adesaoPercentual = adesao,
                        diasRestantesTratamento = diasRestantes,
                        carregando = false
                    )
                }
        }
    }

    private fun calcularProximo(ativos: List<Medicamento>): ProximoMedicamentoUi? {
        return ativos
            .mapNotNull { med ->
                FrequenciaCalculator.proximoHorario(med)?.let { horario -> ProximoMedicamentoUi(med, horario) }
            }
            .minByOrNull { it.horarioMillis }
    }

    private fun calcularDiasRestantes(ativos: List<Medicamento>): Int? {
        val comDataFim = ativos.mapNotNull { it.dataFim }
        if (comDataFim.isEmpty()) return null
        val maiorData = comDataFim.max()
        val dias = ((maiorData - DateTimeUtils.agora()) / (24 * 60 * 60 * 1000)).toInt()
        return dias.coerceAtLeast(0)
    }

    fun administrarAgora(proximo: ProximoMedicamentoUi) {
        viewModelScope.launch {
            val existente = app.historicoRepository.buscarPorMedicamentoEHorario(
                proximo.medicamento.id, proximo.horarioMillis
            )
            if (existente != null) {
                app.historicoRepository.atualizar(
                    existente.copy(status = StatusRegistro.ADMINISTRADO, dataHoraRegistro = DateTimeUtils.agora())
                )
            } else {
                app.historicoRepository.registrar(
                    HistoricoRegistro(
                        medicamentoId = proximo.medicamento.id,
                        medicamentoNome = proximo.medicamento.nome,
                        dose = proximo.medicamento.dose,
                        dataHoraAgendada = proximo.horarioMillis,
                        dataHoraRegistro = DateTimeUtils.agora(),
                        status = StatusRegistro.ADMINISTRADO
                    )
                )
            }
            com.mirocare.app.widget.WidgetUpdater.atualizar(getApplication())
        }
    }
}
