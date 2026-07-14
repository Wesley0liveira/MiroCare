package com.mirocare.app.ui.screens.historico

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.utils.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HistoricoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp

    val registrosAgrupadosPorDia: StateFlow<Map<String, List<HistoricoRegistro>>> =
        app.historicoRepository.observarTodos()
            .map { lista -> lista.groupBy { DateTimeUtils.formatarData(it.dataHoraAgendada) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}
