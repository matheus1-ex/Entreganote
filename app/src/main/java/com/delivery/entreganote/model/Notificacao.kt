package com.delivery.entreganote.model


enum class Notificacao (
    val IdPedido: Long,
    val Nomecliente: String,
    val Observacao: String
) {
    Notificar(
        1,
        "Matheus",
        "Em frente a rua do leo design"
    )
}