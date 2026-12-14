package com.delivery.entreganote.model

enum class StatusPedido(val exibicao: String) {
    NENHUMA_ENTREGA("Nenhuma Entrega"),
    SAIU_PARA_ENTREGAR("Saiu para entregar"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado")
}