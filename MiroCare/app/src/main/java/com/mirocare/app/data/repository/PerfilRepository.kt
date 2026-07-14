package com.mirocare.app.data.repository

import com.mirocare.app.data.local.dao.PerfilDao
import com.mirocare.app.data.local.entity.PerfilMiro
import kotlinx.coroutines.flow.Flow

class PerfilRepository(private val dao: PerfilDao) {

    fun observarPerfil(): Flow<PerfilMiro?> = dao.observarPerfil()

    suspend fun buscarPerfil(): PerfilMiro? = dao.buscarPerfil()

    suspend fun salvar(perfil: PerfilMiro) = dao.salvar(perfil)
}
