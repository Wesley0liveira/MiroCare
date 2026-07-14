package com.mirocare.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa um medicamento cadastrado para o Miro.
 *
 * @param horario horario base no formato "HH:mm" usado para calcular a proxima dose
 * @param dataInicio epoch millis do inicio do tratamento
 * @param dataFim epoch millis do fim do tratamento, nulo se indeterminado
 * @param diasSemana dias da semana (1=domingo .. 7=sabado) separados por virgula, usado quando frequencia == SEMANAL
 * @param intervaloPersonalizadoHoras usado quando frequencia == PERSONALIZADO
 */
@Entity(tableName = "medicamentos")
data class Medicamento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val dose: String,
    val observacoes: String? = null,
    val horario: String,
    val dataInicio: Long,
    val dataFim: Long? = null,
    val frequencia: FrequenciaTipo,
    val diasSemana: String? = null,
    val intervaloPersonalizadoHoras: Int? = null,
    val ativo: Boolean = true
)
