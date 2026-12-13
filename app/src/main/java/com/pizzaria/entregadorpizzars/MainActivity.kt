package com.pizzaria.entregadorpizzars

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.pizzaria.entregadorpizzars.data.local.AppDatabase
import com.pizzaria.entregadorpizzars.model.Disponivel
import com.pizzaria.entregadorpizzars.model.Pedido
import com.pizzaria.entregadorpizzars.model.StatusPedido
import com.pizzaria.entregadorpizzars.ui.TelaAtualizacao
import com.pizzaria.entregadorpizzars.ui.TelaNotificacoes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

private val FundoTela = Color(0xFFECECEC)
private val VermelhoHeader = Color(0xFF880909)
private val AzulBotaoStatus = Color(0xFF0A5C75)
private val BadgeAmarelo = Color(0xFFFFB703)
private val BadgeAzul = Color(0xFF1D4ED8)

private enum class RotaPrincipal {
    PRINCIPAL,
    NOTIFICACOES,
    ATUALIZACAO
}

fun saudacaoPorHorario(
    hora: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
): String = when (hora) {
    in 5..11 -> "Bom dia"
    in 12..17 -> "Boa tarde"
    else -> "Boa noite"
}

data class SituacaoEntregador(
    val idPedido: String = "0",
    val aviso: String = "nulo",
    val statusPedido: StatusPedido = StatusPedido.NENHUMA_ENTREGA,
    val textoDisponibilidade: String = Disponivel.DISPONIVEL.name.lowercase()
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val nomeRecebido = intent.getStringExtra("EXTRA_NOME_ENTREGADOR") ?: "João"
        val idRecebido = intent.getStringExtra("EXTRA_ID_ENTREGADOR") ?: "109480"
        val telefoneRecebido = intent.getStringExtra("EXTRA_TELEFONE_ENTREGADOR").orEmpty()
        val obsRecebida = intent.getStringExtra("EXTRA_OBS_ENTREGADOR").orEmpty()
        val veiculoRecebido = intent.getStringExtra("EXTRA_VEICULO_ENTREGADOR")
        val disponibilidadeRecebida = intent.getStringExtra("EXTRA_DISPONIBILIDADE_ENTREGADOR")
            ?: Disponivel.DISPONIVEL.name.lowercase()

        val avisoInicial = when {
            obsRecebida.isNotBlank() -> obsRecebida
            veiculoRecebido != null -> "Ativo ($veiculoRecebido)"
            else -> "nulo"
        }

        setContent {
            val context = LocalContext.current
            var rotaAtual by remember { mutableStateOf(RotaPrincipal.PRINCIPAL) }

            var nomeEntregador by remember { mutableStateOf(nomeRecebido) }
            var telefoneEntregador by remember { mutableStateOf(telefoneRecebido) }
            var obsEntregador by remember { mutableStateOf(obsRecebida) }
            var veiculoEntregador by remember { mutableStateOf(veiculoRecebido) }

            var situacao by remember {
                mutableStateOf(
                    SituacaoEntregador(
                        idPedido = "0",
                        aviso = avisoInicial,
                        statusPedido = StatusPedido.NENHUMA_ENTREGA,
                        textoDisponibilidade = disponibilidadeRecebida
                    )
                )
            }

            var pedidosNotificados by remember { mutableStateOf(emptyList<Pedido>()) }

            LaunchedEffect(idRecebido) {
                val idNumerico = idRecebido.trim().toIntOrNull() ?: return@LaunchedEffect
                val dao = AppDatabase.obterInstancia(context).entregadorDao()

                val salvoNoBanco = withContext(Dispatchers.IO) {
                    val encontrado = dao.buscarPorId(idNumerico)
                    if (encontrado != null) {
                        dao.sincronizarSituacao(
                            id = encontrado.id,
                            disponibilidade = encontrado.disponibilidade,
                            statusPedido = encontrado.statusPedido,
                            sincronizadoEm = System.currentTimeMillis()
                        )
                    }
                    encontrado
                }

                if (salvoNoBanco != null) {
                    nomeEntregador = salvoNoBanco.Nome
                    telefoneEntregador = salvoNoBanco.Telefone
                    obsEntregador = salvoNoBanco.Observacao
                    veiculoEntregador = salvoNoBanco.veiculo.exibicao

                    val avisoBanco = when {
                        salvoNoBanco.Observacao.isNotBlank() -> salvoNoBanco.Observacao
                        else -> "Ativo (${salvoNoBanco.veiculo.exibicao})"
                    }

                    situacao = situacao.copy(
                        aviso = avisoBanco,
                        statusPedido = salvoNoBanco.statusPedido,
                        textoDisponibilidade = salvoNoBanco.disponibilidade.name.lowercase()
                    )
                }
            }

            when (rotaAtual) {
                RotaPrincipal.PRINCIPAL -> {
                    TelaPrincipal(
                        nomeEntregador = nomeEntregador,
                        idEntregador = idRecebido,
                        situacao = situacao,
                        pedidosNotificados = pedidosNotificados,
                        onAbrirAtualizacao = {
                            rotaAtual = RotaPrincipal.ATUALIZACAO
                        },
                        onAbrirNotificacoes = {
                            rotaAtual = RotaPrincipal.NOTIFICACOES
                        },
                        onSair = {
                            val intentLogin = Intent(context, LoginActivity::class.java).apply {
                                putExtra("EXTRA_ID_ENTREGADOR", idRecebido)
                                putExtra("EXTRA_NOME_ENTREGADOR", nomeEntregador)
                                putExtra("EXTRA_TELEFONE_ENTREGADOR", telefoneEntregador)
                                putExtra("EXTRA_OBS_ENTREGADOR", obsEntregador)
                                if (veiculoEntregador != null) {
                                    putExtra("EXTRA_VEICULO_ENTREGADOR", veiculoEntregador)
                                }
                                putExtra("EXTRA_DISPONIBILIDADE_ENTREGADOR", situacao.textoDisponibilidade)
                            }
                            context.startActivity(intentLogin)
                            finish()
                        }
                    )
                }

                RotaPrincipal.NOTIFICACOES -> {
                    TelaNotificacoes(
                        pedidos = pedidosNotificados,
                        onVoltar = {
                            rotaAtual = RotaPrincipal.PRINCIPAL
                        }
                    )
                }

                RotaPrincipal.ATUALIZACAO -> {
                    TelaAtualizacao(
                        situacaoAtual = situacao,
                        onVoltar = {
                            rotaAtual = RotaPrincipal.PRINCIPAL
                        },
                        onAtualizar = { novaSituacao ->
                            situacao = novaSituacao
                            rotaAtual = RotaPrincipal.PRINCIPAL

                            val idNumerico = idRecebido.trim().toIntOrNull()
                            if (idNumerico != null) {
                                val disponibilidadeEnum = Disponivel.entries.firstOrNull {
                                    it.name.equals(novaSituacao.textoDisponibilidade, ignoreCase = true) ||
                                            it.exibicao.equals(novaSituacao.textoDisponibilidade, ignoreCase = true)
                                } ?: Disponivel.DISPONIVEL

                                lifecycleScope.launch {
                                    withContext(Dispatchers.IO) {
                                        val dao = AppDatabase.obterInstancia(context).entregadorDao()
                                        dao.sincronizarSituacao(
                                            id = idNumerico,
                                            disponibilidade = disponibilidadeEnum,
                                            statusPedido = novaSituacao.statusPedido,
                                            sincronizadoEm = System.currentTimeMillis()
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TelaPrincipal(
    nomeEntregador: String = "João",
    idEntregador: String = "109480",
    situacao: SituacaoEntregador = SituacaoEntregador(),
    pedidosNotificados: List<Pedido> = emptyList(),
    onAbrirAtualizacao: () -> Unit = {},
    onAbrirNotificacoes: () -> Unit = {},
    onSair: () -> Unit = {}
) {
    var bannerVisivel by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(pedidosNotificados.size) {
        if (pedidosNotificados.isNotEmpty()) {
            bannerVisivel = true
            delay(4500L)
            bannerVisivel = false
        } else {
            bannerVisivel = false
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(220.dp)
                    .fillMaxHeight(),
                drawerContainerColor = Color(0xFFF5F5F5)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(VermelhoHeader),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil do entregador",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = nomeEntregador,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222),
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Text(
                        text = "id: $idEntregador",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch { drawerState.close() }
                                onSair()
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Sair",
                            tint = VermelhoHeader,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoTela)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 40.dp))
                    .background(Color(0xFFD50707))
                    .padding(horizontal = 16.dp, vertical = 40.dp)
            ) {
                IconButton(
                    onClick = { scope.launch { drawerState.open() } },
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Abrir menu",
                        tint = Color(0xFFFFFFFF),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onAbrirNotificacoes,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF830606)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.sino),
                            contentDescription = "Notificações",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 63.dp, bottom = 2.dp)
                ) {
                    Text(
                        text = "${saudacaoPorHorario()},",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    )
                    Text(
                        text = "$nomeEntregador! 👋",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .padding(start = 24.dp)
                    .size(width = 100.dp, height = 88.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AzulBotaoStatus)
                    .clickable(onClick = onAbrirAtualizacao)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_atualizar),
                        contentDescription = "Atualizar status",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "atualizar\nstatus",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                AnimatedVisibility(
                    visible = bannerVisivel,
                    enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                    exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VermelhoHeader)
                            .clickable {
                                bannerVisivel = false
                                onAbrirNotificacoes()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "um cliente usou o\nseu id para entregar",
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 250.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Seu status:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = VermelhoHeader)) {
                                append("IdPedido: ")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))) {
                                append(situacao.idPedido)
                            }
                        },
                        fontSize = 13.sp
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = VermelhoHeader)) {
                                append("aviso: ")
                            }
                            withStyle(SpanStyle(color = Color.Gray)) {
                                append(situacao.aviso)
                            }
                        },
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BadgeAmarelo)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = situacao.statusPedido.exibicao,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFFFFF)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BadgeAzul)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = situacao.textoDisponibilidade,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TelaPrincipalPreview() {
    TelaPrincipal()
}