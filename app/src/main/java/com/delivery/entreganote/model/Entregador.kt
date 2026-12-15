package com.delivery.entreganote.model

data class Entregador(
    val Nome: String,
    val Telefone: String,
    val Observacao: String,
    val Senha: String,
    var veiculo: TipoVeiculo = TipoVeiculo.MOTO,
    var disponibilidade: Disponivel = Disponivel.DISPONIVEL
) {

    fun exibir(): String {
        return "Nome: $Nome\nObservação: $Observacao\nVeiculo: ${veiculo.exibicao}\nDisponibilidade: ${disponibilidade.name}"
    }
}