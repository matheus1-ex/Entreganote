package com.delivery.entreganote.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.delivery.entreganote.model.Disponivel
import com.delivery.entreganote.model.StatusPedido
import com.delivery.entreganote.model.TipoVeiculo

@Entity(tableName = "entregadores")
data class EntregadorEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val Nome: String,
    val Telefone: String,
    val Observacao: String = "",
    val veiculo: TipoVeiculo = TipoVeiculo.MOTO,
    val disponibilidade: Disponivel = Disponivel.DISPONIVEL,
    val statusPedido: StatusPedido = StatusPedido.NENHUMA_ENTREGA,
    val ultimaSincronizacaoMillis: Long = System.currentTimeMillis()
)