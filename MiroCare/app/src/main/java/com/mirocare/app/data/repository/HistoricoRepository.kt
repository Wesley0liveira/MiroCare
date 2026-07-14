package com.mirocare.app.data.repository

import com.mirocare.app.data.local.dao.HistoricoDao
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.StatusRegistro
import kotlinx.coroutines.flow.Flow

class HistoricoRepository(private val dao: HistoricoDao) {

    fun observarTodos(): Flow<List<HistoricoRegistro>> = dao.observarTodos()

    fun observarPorMedicamento(medicamentoId: Long): Flow<List<HistoricoRegistro>> =
        dao.observarPorMedicamento(medicamentoId)

    fun observarUltimoAdministrado(): Flow<HistoricoRegistro?> = dao.observarUltimoAdministrado()

    suspend fun registrar(registro: HistoricoRegistro): Long = dao.inserir(registro)

    suspend fun atualizar(registro: HistoricoRegistro) = dao.atualizar(registro)

    suspend fun buscarPorMedicamentoEHorario(medicamentoId: Long, dataHoraAgendada: Long): HistoricoRegistro? =
        dao.buscarPorMedicamentoEHorario(medicamentoId, dataHoraAgendada)

    /** Calcula a taxa de adesao (%) no periodo informado, considerando doses administradas / total agendado. */
    suspend fun calcularTaxaAdesao(inicio: Long, fim: Long): Float {
        val total = dao.contarTotalPeriodo(inicio, fim)
        if (total == 0) return 100f
        val administrados = dao.contarPorStatusEPeriodo(StatusRegistro.ADMINISTRADO, inicio, fim)
        return (administrados.toFloat() / total.toFloat()) * 100f
    }
}
