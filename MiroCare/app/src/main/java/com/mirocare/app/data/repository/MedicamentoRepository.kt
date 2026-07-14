package com.mirocare.app.data.repository

import com.mirocare.app.data.local.dao.MedicamentoDao
import com.mirocare.app.data.local.entity.Medicamento
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de acesso aos dados de medicamentos.
 * Camada intermediaria entre o Room (DAO) e as ViewModels, seguindo o Repository Pattern.
 */
class MedicamentoRepository(private val dao: MedicamentoDao) {

    fun observarAtivos(): Flow<List<Medicamento>> = dao.observarAtivos()

    fun observarTodos(): Flow<List<Medicamento>> = dao.observarTodos()

    fun contarAtivos(): Flow<Int> = dao.contarAtivos()

    suspend fun listarAtivos(): List<Medicamento> = dao.listarAtivos()

    suspend fun buscarPorId(id: Long): Medicamento? = dao.buscarPorId(id)

    suspend fun salvar(medicamento: Medicamento): Long = dao.inserir(medicamento)

    suspend fun atualizar(medicamento: Medicamento) = dao.atualizar(medicamento)

    suspend fun excluir(medicamento: Medicamento) = dao.excluir(medicamento)
}
