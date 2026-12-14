package com.delivery.entreganote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delivery.entreganote.R
import com.delivery.entreganote.model.Pedido

private val FundoCinza = Color(0xFFE5E5E5)
private val VermelhoTitulo = Color(0xFFA51E1E)

@Composable
fun TelaNotificacoes(
    pedidos: List<Pedido> = emptyList(),
    onVoltar: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoCinza)
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoltar) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_setanotify),
                    contentDescription = "Voltar",
                    tint = VermelhoTitulo
                )
            }
            Text(
                text = "notificações",
                color = VermelhoTitulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = pedidos,
                key = { pedido -> pedido.IdPedido }
            ) { pedido ->
                CardPedidoNotificacao(pedido = pedido)
            }
        }
    }
}

@Composable
private fun CardPedidoNotificacao(pedido: Pedido) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CampoNegrito("Id do pedido: ", pedido.IdPedido.toString())
            CampoNegrito("cliente: ", pedido.nomeCliente)
            CampoNegrito("pagamento: ", pedido.TipoPagamento.toString())
            CampoNegrito("endereço: ", pedido.endereco)
            Spacer(modifier = Modifier.height(2.dp))
            CampoNegrito("observação: ", pedido.observacao)
        }
    }
}

@Composable
fun CampoNegrito(rotulo: String, valor: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(rotulo)
            }
            append(valor)
        },
        fontSize = 14.sp,
        color = Color(0xFF222222)
    )
}

@Preview(showBackground = true)
@Composable
fun CampoNegritoPreview() {
    CampoNegrito(
        rotulo = "cliente: ",
        valor = "eduarda"
    )
}