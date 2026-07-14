package com.mirocare.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mirocare.app.data.local.entity.PerfilMiro
import kotlinx.coroutines.flow.Flow

@Dao
interface PerfilDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(perfil: PerfilMiro)

    @Query("SELECT * FROM perfil WHERE id = 1 LIMIT 1")
    fun observarPerfil(): Flow<PerfilMiro?>

    @Query("SELECT * FROM perfil WHERE id = 1 LIMIT 1")
    suspend fun buscarPerfil(): PerfilMiro?
}
