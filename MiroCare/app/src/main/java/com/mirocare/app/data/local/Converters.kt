package com.mirocare.app.data.local

import androidx.room.TypeConverter
import com.mirocare.app.data.local.entity.FrequenciaTipo
import com.mirocare.app.data.local.entity.StatusRegistro

class Converters {

    @TypeConverter
    fun fromFrequenciaTipo(valor: FrequenciaTipo): String = valor.name

    @TypeConverter
    fun toFrequenciaTipo(valor: String): FrequenciaTipo = FrequenciaTipo.valueOf(valor)

    @TypeConverter
    fun fromStatusRegistro(valor: StatusRegistro): String = valor.name

    @TypeConverter
    fun toStatusRegistro(valor: String): StatusRegistro = StatusRegistro.valueOf(valor)
}
