package com.mirocare.app.ui.screens.medicamentos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.alarm.AlarmScheduler
import com.mirocare.app.data.local.entity.FrequenciaTipo
import com.mirocare.app.data.local.entity.Medicamento
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicamentosViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp
    private val scheduler = AlarmScheduler(application)

    val medicamentos: StateFlow<List<Medicamento>> = app.medicamentoRepository.observarTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun alternarAtivo(medicamento: Medicamento) {
        viewModelScope.launch {
            val atualizado = medicamento.copy(ativo = !medicamento.ativo)
            app.medicamentoRepository.atualizar(atualizado)
            if (atualizado.ativo) {
                scheduler.agendarProximo(atualizado)
            } else {
                scheduler.cancelar(atualizado.id)
            }
        }
    }

    fun excluir(medicamento: Medicamento) {
        viewModelScope.launch {
            scheduler.cancelar(medicamento.id)
            app.medicamentoRepository.excluir(medicamento)
        }
    }
}
