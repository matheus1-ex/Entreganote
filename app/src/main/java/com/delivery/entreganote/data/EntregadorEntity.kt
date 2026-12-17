package com.delivery.entreganote.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.delivery.entreganote.model.StatusEntrega

@Entity(tableName = "entregadores")
data class EntregadorEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val Nome: String,
    val Telefone: String,
    val Senha: String,
    val Observacao: String,
    val status: StatusEntrega = StatusEntrega.PENDENTE,
    val ultimaSincronizacaoMillis: Long = System.currentTimeMillis()
)