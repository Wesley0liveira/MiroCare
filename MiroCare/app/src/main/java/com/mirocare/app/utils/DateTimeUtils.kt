package com.mirocare.app.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Funcoes utilitarias de data/hora usadas em toda a aplicacao.
 * Evitamos trazer java.time para manter minSdk 26 simples sem desugaring extra,
 * mas java.time tambem funciona a partir da API 26 - usamos Calendar por clareza didatica.
 */
object DateTimeUtils {

    private val formatoHora = SimpleDateFormat("HH:mm", Locale("pt", "BR"))
    private val formatoDataHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
    private val formatoData = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

    fun formatarHora(millis: Long): String = formatoHora.format(Date(millis))

    fun formatarDataHora(millis: Long): String = formatoDataHora.format(Date(millis))

    fun formatarData(millis: Long): String = formatoData.format(Date(millis))

    fun agora(): Long = System.currentTimeMillis()

    /** Combina uma data (apenas dia/mes/ano) com um horario "HH:mm", retornando epoch millis. */
    fun combinarDataEHora(dataBaseMillis: Long, horario: String): Long {
        val partes = horario.split(":")
        val hora = partes.getOrNull(0)?.toIntOrNull() ?: 0
        val minuto = partes.getOrNull(1)?.toIntOrNull() ?: 0
        return Calendar.getInstance().apply {
            timeInMillis = dataBaseMillis
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, minuto)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Formata um intervalo de milissegundos restante como "Xh Ymin" ou "Ymin" ou "faltam segundos". */
    fun formatarContagemRegressiva(millisRestante: Long): String {
        if (millisRestante <= 0) return "Agora"
        val totalMinutos = millisRestante / 60000
        val horas = totalMinutos / 60
        val minutos = totalMinutos % 60
        return when {
            horas > 0 -> "${horas}h ${minutos}min"
            minutos > 0 -> "${minutos} min"
            else -> "menos de 1 min"
        }
    }

    fun inicioDoDia(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun fimDoDia(millis: Long): Long = inicioDoDia(millis) + 24 * 60 * 60 * 1000L - 1
}
