package com.mirocare.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mirocare.app.data.local.entity.Medicamento
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicamentoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(medicamento: Medicamento): Long

    @Update
    suspend fun atualizar(medicamento: Medicamento)

    @Delete
    suspend fun excluir(medicamento: Medicamento)

    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun buscarPorId(id: Long): Medicamento?

    @Query("SELECT * FROM medicamentos ORDER BY horario ASC")
    fun observarTodos(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE ativo = 1 ORDER BY horario ASC")
    fun observarAtivos(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE ativo = 1 ORDER BY horario ASC")
    suspend fun listarAtivos(): List<Medicamento>

    @Query("SELECT COUNT(*) FROM medicamentos WHERE ativo = 1")
    fun contarAtivos(): Flow<Int>
}
