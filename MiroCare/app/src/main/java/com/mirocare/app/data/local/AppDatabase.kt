package com.mirocare.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mirocare.app.data.local.dao.HistoricoDao
import com.mirocare.app.data.local.dao.MedicamentoDao
import com.mirocare.app.data.local.dao.PerfilDao
import com.mirocare.app.data.local.entity.FrequenciaTipo
import com.mirocare.app.data.local.entity.HistoricoRegistro
import com.mirocare.app.data.local.entity.Medicamento
import com.mirocare.app.data.local.entity.PerfilMiro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [Medicamento::class, HistoricoRegistro::class, PerfilMiro::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicamentoDao(): MedicamentoDao
    abstract fun historicoDao(): HistoricoDao
    abstract fun perfilDao(): PerfilDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mirocare_database"
                )
                    .addCallback(SeedCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Popula o banco com os 3 medicamentos pre-cadastrados do Miro
     * na primeira criacao do banco de dados, e cria o perfil inicial.
     */
    private class SeedCallback(private val context: Context) : Callback() {
        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(SupervisorJob()).launch {
                val database = getInstance(context)

                val hoje = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                database.medicamentoDao().inserir(
                    Medicamento(
                        nome = "SAME 215 mg",
                        dose = "1 cápsula",
                        observacoes = "Em jejum. 30 minutos antes da primeira refeição.",
                        horario = "07:00",
                        dataInicio = hoje,
                        frequencia = FrequenciaTipo.DIARIO
                    )
                )
                database.medicamentoDao().inserir(
                    Medicamento(
                        nome = "Bezafibrato 40 mg",
                        dose = "1 cápsula",
                        observacoes = null,
                        horario = "08:00",
                        dataInicio = hoje,
                        frequencia = FrequenciaTipo.DIARIO
                    )
                )
                database.medicamentoDao().inserir(
                    Medicamento(
                        nome = "Manipulado Renal",
                        dose = "1 ml",
                        observacoes = null,
                        horario = "09:00",
                        dataInicio = hoje,
                        frequencia = FrequenciaTipo.A_CADA_48H
                    )
                )

                database.perfilDao().salvar(PerfilMiro(id = 1, nome = "Miro"))
            }
        }
    }
}
