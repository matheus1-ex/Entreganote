package com.delivery.entreganote.model

data class Pedido (
    val IdPedido: Long,
    val nomeCliente: String,
    val TipoPagamento: TipoPagamento,
    val endereco: String,
    val observacao: String,
){
    fun mostrar(){
        println("""
            Id: ${IdPedido}
            Nome: ${nomeCliente},
            Forma de Pagamento: $TipoPagamento,
            Endereço: ${endereco},
            Observação: $observacao
        """.trimIndent())
    }
}