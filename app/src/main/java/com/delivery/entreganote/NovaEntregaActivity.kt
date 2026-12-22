package com.delivery.entreganote

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.delivery.entreganote.data.EntregaEntity
import com.delivery.entreganote.data.local.AppDatabase
import com.delivery.entreganote.model.Entrega
import com.delivery.entreganote.model.StatusEntrega
import com.delivery.entreganote.model.TipoEncomenda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val FundoNovaEntrega = Color(0xFFF6F6F6)
private val CinzaCampoEntrega = Color(0xFFEDEDED)
private val VermelhoFinalizar = Color(0xFFC81010)
private val VermelhoEscuroLabel = Color(0xFF8B0000)

class NovaEntregaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current

            TelaNovaEntrega(
                onVoltar = { finish() },
                onFinalizar = { titulo, descricao, tipoEncomenda, status, valor ->
                    lifecycleScope.launch {
                        val dao = AppDatabase.obterInstancia(context).entregaDao()
                        withContext(Dispatchers.IO) {
                            dao.inserir(
                                EntregaEntity.fromModel(
                                    Entrega(
                                        titulo = titulo.trim(),
                                        descricao = descricao.trim(),
                                        tipoEncomenda = tipoEncomenda,
                                        status = status,
                                        valor = valor
                                    )
                                )
                            )
                        }
                        finish()
                    }
                }
            )
        }
    }
}

@Composable
fun TelaNovaEntrega(
    onVoltar: () -> Unit,
    onFinalizar: (String, String, TipoEncomenda, StatusEntrega, Double) -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var titulo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var tipoSelecionado by remember { mutableStateOf(TipoEncomenda.ENCOMENDA) }
    var statusSelecionado by remember { mutableStateOf(StatusEntrega.PENDENTE) }
    var valorTexto by remember { mutableStateOf("") }
    var menuTipoAberto by remember { mutableStateOf(false) }
    var menuStatusAberto by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    var salvando by remember { mutableStateOf(false) }

    val acaoFinalizar: () -> Unit = {
        val valorConvertido = valorTexto
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()

        when {
            titulo.isBlank() -> {
                erro = "Preencha o título da entrega."
            }
            valorTexto.isNotBlank() && (valorConvertido == null || valorConvertido < 0.0) -> {
                erro = "Digite um valor válido."
            }
            !salvando -> {
                salvando = true
                erro = null
                onFinalizar(
                    titulo,
                    descricao,
                    tipoSelecionado,
                    statusSelecionado,
                    valorConvertido ?: 0.0
                )
            }
        }
    }

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoNovaEntrega)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(0.34f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp))
                    .background(VermelhoFinalizar)
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onVoltar,
                    enabled = !salvando,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_setanotify),
                        contentDescription = "Voltar",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Nova entrega",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Registre os dados para salvar no banco local.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            FormularioNovaEntrega(
                titulo = titulo,
                onTituloChange = {
                    titulo = it
                    erro = null
                },
                descricao = descricao,
                onDescricaoChange = {
                    descricao = it
                    erro = null
                },
                tipoSelecionado = tipoSelecionado,
                onTipoSelecionado = { tipoSelecionado = it },
                menuTipoAberto = menuTipoAberto,
                onMenuTipoChange = { menuTipoAberto = it },
                statusSelecionado = statusSelecionado,
                onStatusSelecionado = { statusSelecionado = it },
                menuStatusAberto = menuStatusAberto,
                onMenuStatusChange = { menuStatusAberto = it },
                valorTexto = valorTexto,
                onValorChange = { digitado ->
                    valorTexto = digitado.filter { it.isDigit() || it == ',' || it == '.' }
                    erro = null
                },
                erro = erro,
                salvando = salvando,
                mostrarCabecalhoTopo = false,
                onVoltar = onVoltar,
                onFinalizarClick = acaoFinalizar,
                modifier = Modifier
                    .weight(0.66f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            )
        }
    } else {
        FormularioNovaEntrega(
            titulo = titulo,
            onTituloChange = {
                titulo = it
                erro = null
            },
            descricao = descricao,
            onDescricaoChange = {
                descricao = it
                erro = null
            },
            tipoSelecionado = tipoSelecionado,
            onTipoSelecionado = { tipoSelecionado = it },
            menuTipoAberto = menuTipoAberto,
            onMenuTipoChange = { menuTipoAberto = it },
            statusSelecionado = statusSelecionado,
            onStatusSelecionado = { statusSelecionado = it },
            menuStatusAberto = menuStatusAberto,
            onMenuStatusChange = { menuStatusAberto = it },
            valorTexto = valorTexto,
            onValorChange = { digitado ->
                valorTexto = digitado.filter { it.isDigit() || it == ',' || it == '.' }
                erro = null
            },
            erro = erro,
            salvando = salvando,
            mostrarCabecalhoTopo = true,
            onVoltar = onVoltar,
            onFinalizarClick = acaoFinalizar,
            modifier = Modifier
                .fillMaxSize()
                .background(FundoNovaEntrega)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 36.dp)
        )
    }
}

@Composable
private fun FormularioNovaEntrega(
    titulo: String,
    onTituloChange: (String) -> Unit,
    descricao: String,
    onDescricaoChange: (String) -> Unit,
    tipoSelecionado: TipoEncomenda,
    onTipoSelecionado: (TipoEncomenda) -> Unit,
    menuTipoAberto: Boolean,
    onMenuTipoChange: (Boolean) -> Unit,
    statusSelecionado: StatusEntrega,
    onStatusSelecionado: (StatusEntrega) -> Unit,
    menuStatusAberto: Boolean,
    onMenuStatusChange: (Boolean) -> Unit,
    valorTexto: String,
    onValorChange: (String) -> Unit,
    erro: String?,
    salvando: Boolean,
    mostrarCabecalhoTopo: Boolean,
    onVoltar: () -> Unit,
    onFinalizarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (mostrarCabecalhoTopo) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                IconButton(
                    onClick = onVoltar,
                    enabled = !salvando,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_setanotify),
                        contentDescription = "Voltar",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "Registre a sua nova entrega",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermelhoFinalizar
                )
            }
        }

        LabelCampo("Título")
        OutlinedTextField(
            value = titulo,
            onValueChange = onTituloChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !salvando,
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("Ex.: Placa de localização", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoEntrega,
                unfocusedContainerColor = CinzaCampoEntrega,
                focusedBorderColor = VermelhoFinalizar,
                unfocusedBorderColor = Color.Transparent
            )
        )

        LabelCampo("Descrição")
        OutlinedTextField(
            value = descricao,
            onValueChange = onDescricaoChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !salvando,
            shape = RoundedCornerShape(20.dp),
            placeholder = { Text("Detalhes ou ponto de referência", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoEntrega,
                unfocusedContainerColor = CinzaCampoEntrega,
                focusedBorderColor = VermelhoFinalizar,
                unfocusedBorderColor = Color.Transparent
            )
        )

        LabelCampo("Tipo de encomenda")
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = tipoSelecionado.rotulo,
                onValueChange = {},
                readOnly = true,
                enabled = !salvando,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !salvando) { onMenuTipoChange(true) },
                shape = RoundedCornerShape(30.dp),
                trailingIcon = {
                    Text(
                        text = "▼",
                        fontSize = 19.sp,
                        color = Color(0xFF670606),
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clickable(enabled = !salvando) { onMenuTipoChange(true) }
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CinzaCampoEntrega,
                    unfocusedContainerColor = CinzaCampoEntrega,
                    focusedBorderColor = VermelhoFinalizar,
                    unfocusedBorderColor = Color.Transparent
                )
            )
            DropdownMenu(
                expanded = menuTipoAberto,
                onDismissRequest = { onMenuTipoChange(false) }
            ) {
                TipoEncomenda.entries.forEach { tipo ->
                    DropdownMenuItem(
                        text = { Text(tipo.rotulo) },
                        onClick = {
                            onTipoSelecionado(tipo)
                            onMenuTipoChange(false)
                        }
                    )
                }
            }
        }

        LabelCampo("Status")
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = statusSelecionado.rotulo,
                onValueChange = {},
                readOnly = true,
                enabled = !salvando,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !salvando) { onMenuStatusChange(true) },
                shape = RoundedCornerShape(30.dp),
                trailingIcon = {
                    Text(
                        text = "▼",
                        fontSize = 19.sp,
                        color = Color(0xFF670606),
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clickable(enabled = !salvando) { onMenuStatusChange(true) }
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CinzaCampoEntrega,
                    unfocusedContainerColor = CinzaCampoEntrega,
                    focusedBorderColor = VermelhoFinalizar,
                    unfocusedBorderColor = Color.Transparent
                )
            )
            DropdownMenu(
                expanded = menuStatusAberto,
                onDismissRequest = { onMenuStatusChange(false) }
            ) {
                StatusEntrega.entries.forEach { status ->
                    DropdownMenuItem(
                        text = { Text(status.rotulo) },
                        onClick = {
                            onStatusSelecionado(status)
                            onMenuStatusChange(false)
                        }
                    )
                }
            }
        }

        LabelCampo("Valor")
        OutlinedTextField(
            value = valorTexto,
            onValueChange = onValorChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !salvando,
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("R$ 00,00", color = Color.Gray) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoEntrega,
                unfocusedContainerColor = CinzaCampoEntrega,
                focusedBorderColor = VermelhoFinalizar,
                unfocusedBorderColor = Color.Transparent
            )
        )

        if (erro != null) {
            Text(
                text = erro,
                color = VermelhoFinalizar,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onFinalizarClick,
            enabled = !salvando,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VermelhoFinalizar)
        ) {
            if (salvando) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "Finalizar",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LabelCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = VermelhoEscuroLabel
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TelaNovaEntregaPreview() {
    TelaNovaEntrega(
        onVoltar = {},
        onFinalizar = { _, _, _, _, _ -> }
    )
}
