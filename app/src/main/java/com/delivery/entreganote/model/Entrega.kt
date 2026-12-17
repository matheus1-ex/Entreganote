package com.delivery.entreganote.model

enum class StatusEntrega(val rotulo: String) {
    PENDENTE("Pendente"),
    CONCLUIDA("Concluída")
}

data class Entrega(
    val id: Long = 0L,
    val titulo: String,
    val descricao: String = "",
    val tipoEncomenda: TipoEncomenda = TipoEncomenda.ENCOMENDA,
    val status: StatusEntrega = StatusEntrega.PENDENTE,
    val valor: Double = 0.0
)

