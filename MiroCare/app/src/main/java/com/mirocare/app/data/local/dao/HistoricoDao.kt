package com.mirocare.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.StatusRegistro
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoricoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(registro: HistoricoRegistro): Long

    @Update
    suspend fun atualizar(registro: HistoricoRegistro)

    @Query("SELECT * FROM historico ORDER BY dataHoraAgendada DESC")
    fun observarTodos(): Flow<List<HistoricoRegistro>>

    @Query("SELECT * FROM historico WHERE medicamentoId = :medicamentoId ORDER BY dataHoraAgendada DESC")
    fun observarPorMedicamento(medicamentoId: Long): Flow<List<HistoricoRegistro>>

    @Query("SELECT * FROM historico WHERE dataHoraAgendada BETWEEN :inicio AND :fim ORDER BY dataHoraAgendada DESC")
    suspend fun listarPorPeriodo(inicio: Long, fim: Long): List<HistoricoRegistro>

    @Query(
        "SELECT COUNT(*) FROM historico WHERE status = :status AND dataHoraAgendada BETWEEN :inicio AND :fim"
    )
    suspend fun contarPorStatusEPeriodo(status: StatusRegistro, inicio: Long, fim: Long): Int

    @Query("SELECT COUNT(*) FROM historico WHERE dataHoraAgendada BETWEEN :inicio AND :fim")
    suspend fun contarTotalPeriodo(inicio: Long, fim: Long): Int

    @Query("SELECT * FROM historico WHERE status = 'ADMINISTRADO' ORDER BY dataHoraRegistro DESC LIMIT 1")
    fun observarUltimoAdministrado(): Flow<HistoricoRegistro?>

    @Query("SELECT * FROM historico WHERE medicamentoId = :medicamentoId AND dataHoraAgendada = :dataHoraAgendada LIMIT 1")
    suspend fun buscarPorMedicamentoEHorario(medicamentoId: Long, dataHoraAgendada: Long): HistoricoRegistro?
}
