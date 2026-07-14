package com.mirocare.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Perfil do Miro. Tabela com uma unica linha (id fixo = 1).
 */
@Entity(tableName = "perfil")
data class PerfilMiro(
    @PrimaryKey val id: Int = 1,
    val nome: String = "Miro",
    val fotoUri: String? = null,
    val pesoKg: Float? = null,
    val dataNascimento: Long? = null,
    val veterinario: String? = null,
    val observacoes: String? = null
)
