package com.mirocare.app.data.local.entity

/**
 * Tipos de frequencia de administracao de um medicamento.
 */
enum class FrequenciaTipo {
    DIARIO,
    A_CADA_12H,
    A_CADA_24H,
    A_CADA_48H,
    SEMANAL,
    PERSONALIZADO;

    fun horasDeIntervalo(intervaloPersonalizado: Int? = null): Int = when (this) {
        DIARIO -> 24
        A_CADA_12H -> 12
        A_CADA_24H -> 24
        A_CADA_48H -> 48
        SEMANAL -> 24 * 7
        PERSONALIZADO -> intervaloPersonalizado ?: 24
    }
}
