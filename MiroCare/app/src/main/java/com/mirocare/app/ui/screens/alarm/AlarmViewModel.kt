package com.mirocare.app.ui.screens.alarm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.alarm.AlarmScheduler
import com.mirocare.app.alarm.NotificationHelper
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.data.local.entity.StatusRegistro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp
    private val scheduler = AlarmScheduler(application)

    private val _medicamento = MutableStateFlow<Medicamento?>(null)
    val medicamento: StateFlow<Medicamento?> = _medicamento.asStateFlow()

    fun carregar(medicamentoId: Long) {
        viewModelScope.launch {
            _medicamento.value = app.medicamentoRepository.buscarPorId(medicamentoId)
        }
    }

    fun marcarComoAdministrado(medicamentoId: Long, dataHoraAgendada: Long, onConcluido: () -> Unit) {
        viewModelScope.launch {
            val medicamento = app.medicamentoRepository.buscarPorId(medicamentoId)
            val registroExistente = app.historicoRepository.buscarPorMedicamentoEHorario(medicamentoId, dataHoraAgendada)

            if (registroExistente != null) {
                app.historicoRepository.atualizar(
                    registroExistente.copy(
                        status = StatusRegistro.ADMINISTRADO,
                        dataHoraRegistro = System.currentTimeMillis()
                    )
                )
            } else if (medicamento != null) {
                app.historicoRepository.registrar(
                    HistoricoRegistro(
                        medicamentoId = medicamento.id,
                        medicamentoNome = medicamento.nome,
                        dose = medicamento.dose,
                        dataHoraAgendada = dataHoraAgendada,
                        dataHoraRegistro = System.currentTimeMillis(),
                        status = StatusRegistro.ADMINISTRADO
                    )
                )
            }

            NotificationHelper.cancelarNotificacao(getApplication(), medicamentoId)
            com.mirocare.app.widget.WidgetUpdater.atualizar(getApplication())
            onConcluido()
        }
    }

    fun lembrarEm10Minutos(medicamentoId: Long, dataHoraAgendada: Long, onConcluido: () -> Unit) {
        viewModelScope.launch {
            val medicamento = app.medicamentoRepository.buscarPorId(medicamentoId) ?: return@launch

            val registroExistente = app.historicoRepository.buscarPorMedicamentoEHorario(medicamentoId, dataHoraAgendada)
            if (registroExistente != null) {
                app.historicoRepository.atualizar(registroExistente.copy(status = StatusRegistro.LEMBRAR_DEPOIS))
            }

            scheduler.reagendarComSnooze(medicamento)
            NotificationHelper.cancelarNotificacao(getApplication(), medicamentoId)
            com.mirocare.app.widget.WidgetUpdater.atualizar(getApplication())
            onConcluido()
        }
    }
}
