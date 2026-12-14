package com.pizzaria.entreganote.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pizzaria.entreganote.R
import com.pizzaria.entreganote.SituacaoEntregador
import com.pizzaria.entreganote.model.Disponivel
import com.pizzaria.entreganote.model.StatusPedido

private val FundoCinza = Color(0xFFECECEC)
private val VermelhoTexto = Color(0xFF8B1A1A)
private val VermelhoTriangulo = Color(0xFFD00000)

@Composable
fun TelaAtualizacao(
    situacaoAtual: SituacaoEntregador = SituacaoEntregador(),
    onVoltar: () -> Unit = {},
    onAtualizar: (SituacaoEntregador) -> Unit = {}
) {
    var idPedido by remember {
        mutableStateOf(if (situacaoAtual.idPedido == "0") "" else situacaoAtual.idPedido)
    }
    var aviso by remember {
        mutableStateOf(if (situacaoAtual.aviso == "nulo") "" else situacaoAtual.aviso)
    }
    var statusSelecionado by remember { mutableStateOf<StatusPedido?>(null) }
    var disponibilidadeSelecionada by remember { mutableStateOf<Disponivel?>(null) }

    var menuStatusAberto by remember { mutableStateOf(false) }
    var menuDisponivelAberto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoCinza)
            .padding(top = 16.dp)
    ) {
        // Barra superior "< sua atualização"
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
                    tint = VermelhoTexto
                )
            }
            Text(
                text = "sua atualização",
                color = VermelhoTexto,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Campo 1: Id do pedido
            CampoFormulario(rotulo = "Id do pedido") {
                TextField(
                    value = idPedido,
                    onValueChange = { idPedido = it },
                    placeholder = {
                        Text("ex: 10", color = Color(0xFFB0B0B0), fontSize = 13.sp)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Campo 2: aviso (a sua observação)
            CampoFormulario(rotulo = "aviso (a sua observação)") {
                TextField(
                    value = aviso,
                    onValueChange = { aviso = it },
                    placeholder = {
                        Text(
                            "ex: saindo pra entregar na casa da cliente x",
                            color = Color(0xFFB0B0B0),
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Campo 3: Dropdown seu status
            CampoFormulario(rotulo = "seu status:") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SeletorPill(
                        texto = statusSelecionado?.exibicao ?: "Seu status agora...",
                        selecionado = statusSelecionado != null,
                        onClick = { menuStatusAberto = true }
                    )

                    DropdownMenu(
                        expanded = menuStatusAberto,
                        onDismissRequest = { menuStatusAberto = false },
                        modifier = Modifier
                            .background(Color.White)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        StatusPedido.entries.forEach { status ->
                            ItemEnumColorido(
                                texto = status.exibicao,
                                corFundo = corDoStatus(status),
                                onClick = {
                                    statusSelecionado = status
                                    menuStatusAberto = false
                                }
                            )
                        }
                    }
                }
            }

            // Campo 4: Dropdown você está disponível?
            CampoFormulario(rotulo = "você está disponível?") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SeletorPill(
                        texto = disponibilidadeSelecionada?.let { textoDisponivel(it) }
                            ?: "Você está disponível?",
                        selecionado = disponibilidadeSelecionada != null,
                        onClick = { menuDisponivelAberto = true }
                    )

                    DropdownMenu(
                        expanded = menuDisponivelAberto,
                        onDismissRequest = { menuDisponivelAberto = false },
                        modifier = Modifier
                            .background(Color.White)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Disponivel.entries.forEach { disp ->
                            ItemEnumColorido(
                                texto = textoDisponivel(disp),
                                corFundo = corDaDisponibilidade(disp),
                                onClick = {
                                    disponibilidadeSelecionada = disp
                                    menuDisponivelAberto = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botão "Atualizar"
            Button(
                onClick = {
                    val novaSituacao = SituacaoEntregador(
                        idPedido = idPedido.ifBlank { situacaoAtual.idPedido },
                        aviso = aviso.ifBlank { situacaoAtual.aviso },
                        statusPedido = statusSelecionado ?: situacaoAtual.statusPedido,
                        textoDisponibilidade = disponibilidadeSelecionada?.let {
                            textoDisponivel(it).lowercase()
                        } ?: situacaoAtual.textoDisponibilidade
                    )
                    onAtualizar(novaSituacao)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VermelhoTexto),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(300.dp)
                    .height(35.dp)
            ) {
                Text(
                    text = "Atualizar",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun CampoFormulario(
    rotulo: String,
    conteudo: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = rotulo,
            color = VermelhoTexto,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp)
        )
        conteudo()
    }
}

@Composable
private fun SeletorPill(
    texto: String,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = texto,
            color = if (selecionado) Color(0xFF222222) else Color(0xFFB0B0B0),
            fontSize = 13.sp
        )
        TrianguloVermelho()
    }
}

@Composable
private fun TrianguloVermelho() {
    Canvas(modifier = Modifier.size(14.dp)) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.2f)
            lineTo(size.width, size.height * 0.2f)
            lineTo(size.width / 2f, size.height * 0.85f)
            close()
        }
        drawPath(path = path, color = VermelhoTriangulo)
    }
}

@Composable
private fun ItemEnumColorido(
    texto: String,
    corFundo: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(250.dp)
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(corFundo)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = texto,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun corDoStatus(status: StatusPedido): Color = when (status) {
    StatusPedido.NENHUMA_ENTREGA -> Color(0xFFC49A00)
    StatusPedido.SAIU_PARA_ENTREGAR -> Color(0xFF0066B2)
    StatusPedido.ENTREGUE -> Color(0xFF38B000)
    StatusPedido.CANCELADO -> Color(0xFFC10000)
}

private fun textoDisponivel(disp: Disponivel): String = when (disp.name) {
    "DISPONIVEL" -> "Disponível"
    "INDISPONIVEL" -> "Indisponível"
    else -> disp.name
}

private fun corDaDisponibilidade(disp: Disponivel): Color = when (disp.name) {
    "DISPONIVEL" -> Color(0xFF38B000)
    else -> Color(0xFFC10000)
}

@Preview(showBackground = true)
@Composable
fun TelaAtualizacaoPreview() {
    TelaAtualizacao()
}