package com.delivery.entreganote.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.delivery.entreganote.model.Entrega
import com.delivery.entreganote.model.StatusEntrega
import com.delivery.entreganote.model.TipoEncomenda

@Entity(tableName = "entregas")
data class EntregaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val titulo: String,
    val descricao: String,
    val tipoEncomenda: TipoEncomenda,
    val status: StatusEntrega,
    val valor: Double
) {
    fun toModel(): Entrega = Entrega(
        id = id,
        titulo = titulo,
        descricao = descricao,
        tipoEncomenda = tipoEncomenda,
        status = status,
        valor = valor
    )

    companion object {
        fun fromModel(entrega: Entrega): EntregaEntity = EntregaEntity(
            id = entrega.id,
            titulo = entrega.titulo,
            descricao = entrega.descricao,
            tipoEncomenda = entrega.tipoEncomenda,
            status = entrega.status,
            valor = entrega.valor
        )
    }
}
