package com.mirocare.app.ui.screens.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mirocare.app.MiroCareApp
import com.mirocare.app.data.local.entity.PerfilMiro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MiroCareApp

    private val _perfil = MutableStateFlow(PerfilMiro())
    val perfil: StateFlow<PerfilMiro> = _perfil.asStateFlow()

    init {
        viewModelScope.launch {
            app.perfilRepository.observarPerfil().collect { salvo ->
                if (salvo != null) _perfil.value = salvo
            }
        }
    }

    fun atualizarCampo(transformacao: (PerfilMiro) -> PerfilMiro) {
        _perfil.value = transformacao(_perfil.value)
    }

    fun salvar() {
        viewModelScope.launch {
            app.perfilRepository.salvar(_perfil.value.copy(id = 1))
        }
    }
}
