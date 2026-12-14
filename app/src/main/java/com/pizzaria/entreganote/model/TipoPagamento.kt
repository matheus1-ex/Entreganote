package com.pizzaria.entreganote.model

enum class TipoPagamento(val exibicao: String) {
    PIX("Pix"),
    CATAO_CREDITO("Cartão de Crédito"),
    CARTAO_DEBITO("Cartão de Débito"),
}