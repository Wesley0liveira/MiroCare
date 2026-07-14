package com.mirocare.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Registro de historico de uma dose (administrada, atrasada, pulada, etc).
 * O nome do medicamento e' desnormalizado para que o historico continue legivel
 * mesmo se o medicamento original for excluido.
 */
@Entity(tableName = "historico")
data class HistoricoRegistro(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicamentoId: Long,
    val medicamentoNome: String,
    val dose: String,
    val dataHoraAgendada: Long,
    val dataHoraRegistro: Long? = null,
    val status: StatusRegistro
)
