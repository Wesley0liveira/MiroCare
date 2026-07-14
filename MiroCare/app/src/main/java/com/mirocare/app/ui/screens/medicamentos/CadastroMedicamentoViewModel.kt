package com.mirocare.app.ui.screens.medicamentos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.alarm.AlarmScheduler
import com.mirocare.app.data.local.entity.FrequenciaTipo
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.utils.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CadastroMedicamentoUiState(
    val nome: String = "",
    val dose: String = "",
    val observacoes: String = "",
    val horario: String = "08:00",
    val dataInicio: Long = DateTimeUtils.inicioDoDia(DateTimeUtils.agora()),
    val dataFim: Long? = null,
    val frequencia: FrequenciaTipo = FrequenciaTipo.DIARIO,
    val intervaloPersonalizadoHoras: String = "",
    val salvando: Boolean = false,
    val salvo: Boolean = false
) {
    val nomeValido: Boolean get() = nome.isNotBlank()
    val doseValida: Boolean get() = dose.isNotBlank()
    val formularioValido: Boolean get() = nomeValido && doseValida
}

class CadastroMedicamentoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp
    private val scheduler = AlarmScheduler(application)

    private val _uiState = MutableStateFlow(CadastroMedicamentoUiState())
    val uiState: StateFlow<CadastroMedicamentoUiState> = _uiState.asStateFlow()

    private var medicamentoIdEmEdicao: Long? = null

    fun carregarParaEdicao(id: Long) {
        medicamentoIdEmEdicao = id
        viewModelScope.launch {
            app.medicamentoRepository.buscarPorId(id)?.let { med ->
                _uiState.value = CadastroMedicamentoUiState(
                    nome = med.nome,
                    dose = med.dose,
                    observacoes = med.observacoes.orEmpty(),
                    horario = med.horario,
                    dataInicio = med.dataInicio,
                    dataFim = med.dataFim,
                    frequencia = med.frequencia,
                    intervaloPersonalizadoHoras = med.intervaloPersonalizadoHoras?.toString().orEmpty()
                )
            }
        }
    }

    fun atualizarNome(valor: String) = atualizar { it.copy(nome = valor) }
    fun atualizarDose(valor: String) = atualizar { it.copy(dose = valor) }
    fun atualizarObservacoes(valor: String) = atualizar { it.copy(observacoes = valor) }
    fun atualizarHorario(valor: String) = atualizar { it.copy(horario = valor) }
    fun atualizarDataInicio(valor: Long) = atualizar { it.copy(dataInicio = valor) }
    fun atualizarDataFim(valor: Long?) = atualizar { it.copy(dataFim = valor) }
    fun atualizarFrequencia(valor: FrequenciaTipo) = atualizar { it.copy(frequencia = valor) }
    fun atualizarIntervaloPersonalizado(valor: String) = atualizar { it.copy(intervaloPersonalizadoHoras = valor) }

    private fun atualizar(transformacao: (CadastroMedicamentoUiState) -> CadastroMedicamentoUiState) {
        _uiState.value = transformacao(_uiState.value)
    }

    fun salvar() {
        val estado = _uiState.value
        if (!estado.formularioValido) return

        viewModelScope.launch {
            _uiState.value = estado.copy(salvando = true)

            val medicamento = Medicamento(
                id = medicamentoIdEmEdicao ?: 0,
                nome = estado.nome.trim(),
                dose = estado.dose.trim(),
                observacoes = estado.observacoes.trim().ifBlank { null },
                horario = estado.horario,
                dataInicio = estado.dataInicio,
                dataFim = estado.dataFim,
                frequencia = estado.frequencia,
                intervaloPersonalizadoHoras = estado.intervaloPersonalizadoHoras.toIntOrNull(),
                ativo = true
            )

            val id = if (medicamentoIdEmEdicao != null) {
                app.medicamentoRepository.atualizar(medicamento)
                medicamentoIdEmEdicao!!
            } else {
                app.medicamentoRepository.salvar(medicamento)
            }

            scheduler.agendarProximo(medicamento.copy(id = id))
            com.mirocare.app.widget.WidgetUpdater.atualizar(getApplication())

            _uiState.value = estado.copy(salvando = false, salvo = true)
        }
    }
}
