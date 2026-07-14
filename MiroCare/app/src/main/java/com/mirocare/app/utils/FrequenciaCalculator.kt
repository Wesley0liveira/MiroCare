package com.mirocare.app.utils

import com.mirocare.app.data.local.entity.FrequenciaTipo
import com.mirocare.app.data.local.entity.Medicamento
import java.util.Calendar

/**
 * Calcula os proximos horarios de administracao de um medicamento
 * de acordo com a sua frequencia, usados tanto pelo Dashboard quanto
 * pelo AlarmScheduler para agendar o proximo alarme.
 */
object FrequenciaCalculator {

    /**
     * Retorna o proximo horario agendado (epoch millis) igual ou posterior a [apartirDe].
     * Retorna null se o medicamento ja tiver ultrapassado a dataFim.
     */
    fun proximoHorario(medicamento: Medicamento, apartirDe: Long = DateTimeUtils.agora()): Long? {
        if (medicamento.dataFim != null && apartirDe > medicamento.dataFim) return null

        if (medicamento.frequencia == FrequenciaTipo.SEMANAL) {
            return proximoHorarioSemanal(medicamento, apartirDe)
        }

        val intervaloHoras = medicamento.frequencia.horasDeIntervalo(medicamento.intervaloPersonalizadoHoras)
        val intervaloMillis = intervaloHoras * 60 * 60 * 1000L

        var candidato = DateTimeUtils.combinarDataEHora(
            maxOf(medicamento.dataInicio, DateTimeUtils.inicioDoDia(apartirDe)),
            medicamento.horario
        )

        // Garante que o candidato comeca no ponto de partida correto (dataInicio) e avanca em passos de intervalo.
        if (candidato < medicamento.dataInicio) {
            candidato = medicamento.dataInicio
        }

        while (candidato < apartirDe) {
            candidato += intervaloMillis
        }

        if (medicamento.dataFim != null && candidato > medicamento.dataFim) return null
        return candidato
    }

    private fun proximoHorarioSemanal(medicamento: Medicamento, apartirDe: Long): Long? {
        val diasPermitidos = medicamento.diasSemana
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toSet()
            ?: setOf(Calendar.getInstance().apply { timeInMillis = medicamento.dataInicio }.get(Calendar.DAY_OF_WEEK))

        val calendar = Calendar.getInstance().apply { timeInMillis = apartirDe }
        for (i in 0..14) {
            val candidatoDia = Calendar.getInstance().apply {
                timeInMillis = apartirDe
                add(Calendar.DAY_OF_YEAR, i)
            }
            if (candidatoDia.get(Calendar.DAY_OF_WEEK) in diasPermitidos) {
                val candidato = DateTimeUtils.combinarDataEHora(candidatoDia.timeInMillis, medicamento.horario)
                if (candidato >= apartirDe && candidato >= medicamento.dataInicio) {
                    if (medicamento.dataFim != null && candidato > medicamento.dataFim) return null
                    return candidato
                }
            }
        }
        return null
    }
}
