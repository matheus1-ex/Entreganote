package com.delivery.entreganote

import android.content.Intent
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.delivery.entreganote.data.EntregaEntity
import com.delivery.entreganote.data.local.AppDatabase
import com.delivery.entreganote.model.Entrega
import com.delivery.entreganote.model.StatusEntrega
import com.delivery.entreganote.model.TipoEncomenda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val VermelhoPrototipo = Color(0xFFD10000)
private val VermelhoTextoEscuro = Color(0xFF7A1C1C)
private val FundoPrototipo = Color(0xFFEAEAEA)
private val FundoCardPrototipo = Color(0xFFF3F2F2)
private val FundoIconePerfil = Color(0xFFFFD6D6)
private val VerdeEntregue = Color(0xFF68B018)
private val AmareloPendente = Color(0xFFF5A600)
private val AzulComida = Color(0xFF0A7AFF)

private val LocalePtBr: Locale = Locale.forLanguageTag("pt-BR")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val nomeExtra = intent.getStringExtra("EXTRA_NOME_ENTREGADOR")?.trim()
        val idExtra = intent.getStringExtra("EXTRA_ID_ENTREGADOR")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: intent.getLongExtra("EXTRA_ID_ENTREGADOR", -1L)
                .takeIf { it > 0L }
                ?.toString()

        setContent {
            val context = LocalContext.current
            val db = remember { AppDatabase.obterInstancia(context) }
            val entregaDao = remember(db) { db.entregaDao() }

            var nomeUsuario by remember {
                mutableStateOf(nomeExtra?.ifEmpty { "Usuário" } ?: "Usuário")
            }
            var idUsuario by remember {
                mutableStateOf(idExtra ?: "Não informado")
            }

            LaunchedEffect(Unit) {
                if (nomeExtra.isNullOrEmpty() || idExtra == null) {
                    val entregadorInfo = withContext(Dispatchers.IO) {
                        runCatching {
                            val lista = db.entregadorDao().javaClass.methods
                                .firstOrNull { method ->
                                    method.parameterCount == 0 &&
                                            (method.name.contains("listar", ignoreCase = true) ||
                                                    method.name.contains("buscar", ignoreCase = true) ||
                                                    method.name.contains("obter", ignoreCase = true) ||
                                                    method.name.contains("todos", ignoreCase = true))
                                }?.invoke(db.entregadorDao())

                            when (lista) {
                                is List<*> -> lista.firstOrNull()
                                else -> lista
                            }
                        }.getOrNull()
                    }

                    if (entregadorInfo != null) {
                        val classe = entregadorInfo.javaClass
                        val nomeBanco = runCatching {
                            classe.getMethod("getNome").invoke(entregadorInfo)?.toString()
                        }.getOrNull()?.trim()

                        val idBanco = runCatching {
                            classe.getMethod("getId").invoke(entregadorInfo)?.toString()
                        }.getOrNull()?.trim()

                        if (nomeExtra.isNullOrEmpty() && !nomeBanco.isNullOrEmpty()) {
                            nomeUsuario = nomeBanco
                        }
                        if (idExtra == null && !idBanco.isNullOrEmpty()) {
                            idUsuario = idBanco
                        }
                    }
                }
            }

            val entregas by remember(entregaDao) {
                entregaDao.observarEntregas().map { lista -> lista.map { it.toModel() } }
            }.collectAsState(initial = emptyList())

            val totalDia by remember(entregaDao) {
                entregaDao.observarTotalDia()
            }.collectAsState(initial = 0.0)

            var mostrarPerfil by remember { mutableStateOf(false) }
            var entregaEmEdicao by remember { mutableStateOf<Entrega?>(null) }
            var entregaParaExcluir by remember { mutableStateOf<Entrega?>(null) }

            TelaPrincipalEntregas(
                nomeUsuario = nomeUsuario,
                entregas = entregas,
                totalDia = totalDia,
                onNovaEntrega = {
                    context.startActivity(Intent(context, NovaEntregaActivity::class.java))
                },
                onPerfilClick = {
                    mostrarPerfil = true
                },
                onEditarEntrega = { entrega ->
                    entregaEmEdicao = entrega
                },
                onExcluirEntrega = { entrega ->
                    entregaParaExcluir = entrega
                }
            )

            if (mostrarPerfil) {
                DialogPerfilUsuario(
                    nomeUsuario = nomeUsuario,
                    idUsuario = idUsuario,
                    onDismiss = { mostrarPerfil = false }
                )
            }

            entregaEmEdicao?.let { atual ->
                DialogEditarEntrega(
                    entrega = atual,
                    onDismiss = { entregaEmEdicao = null },
                    onSalvar = { entregaAtualizada ->
                        lifecycleScope.launch {
                            withContext(Dispatchers.IO) {
                                entregaDao.atualizar(EntregaEntity.fromModel(entregaAtualizada))
                            }
                            entregaEmEdicao = null
                        }
                    }
                )
            }

            entregaParaExcluir?.let { alvo ->
                DialogExcluirEntrega(
                    entrega = alvo,
                    onDismiss = { entregaParaExcluir = null },
                    onConfirmar = {
                        lifecycleScope.launch {
                            withContext(Dispatchers.IO) {
                                entregaDao.deletar(EntregaEntity.fromModel(alvo))
                            }
                            entregaParaExcluir = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TelaPrincipalEntregas(
    nomeUsuario: String,
    entregas: List<Entrega>,
    totalDia: Double,
    onNovaEntrega: () -> Unit,
    onPerfilClick: () -> Unit = {},
    onEditarEntrega: (Entrega) -> Unit = {},
    onExcluirEntrega: (Entrega) -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val totalFormatado = String.format(LocalePtBr, "R$ %.2f", totalDia)

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoPrototipo)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxSize()
                    .background(
                        color = VermelhoPrototipo,
                        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    IconButton(
                        onClick = onPerfilClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(FundoIconePerfil, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Perfil",
                            tint = VermelhoPrototipo,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Olá, $nomeUsuario! 👋",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onNovaEntrega,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = VermelhoPrototipo
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Registre nova entrega",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = FundoCardPrototipo
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total do dia",
                                color = VermelhoTextoEscuro,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = totalFormatado,
                                color = VermelhoTextoEscuro,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxSize()
                    .clipToBounds(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (entregas.isEmpty()) {
                    item(key = "empty_state") {
                        Text(
                            text = "Nenhuma entrega registrada ainda.",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(
                        items = entregas,
                        key = { entrega ->
                            if (entrega.id != 0L) entrega.id else entrega.hashCode().toLong()
                        }
                    ) { entrega ->
                        CardEntregaModelo(
                            entrega = entrega,
                            onClick = { onEditarEntrega(entrega) },
                            onDeleteClick = { onExcluirEntrega(entrega) }
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoPrototipo)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = VermelhoPrototipo,
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 30.dp)
            ) {
                IconButton(
                    onClick = onPerfilClick,
                    modifier = Modifier
                        .size(44.dp)
                        .background(FundoIconePerfil, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Perfil",
                        tint = VermelhoPrototipo,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Olá,\n$nomeUsuario! 👋",
                    color = Color.White,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onNovaEntrega,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp)
                    .height(43.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VermelhoPrototipo)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Registre nova entrega",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (entregas.isEmpty()) {
                    item(key = "empty_state") {
                        Text(
                            text = "Nenhuma entrega registrada ainda.",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(
                        items = entregas,
                        key = { entrega ->
                            if (entrega.id != 0L) entrega.id else entrega.hashCode().toLong()
                        }
                    ) { entrega ->
                        CardEntregaModelo(
                            entrega = entrega,
                            onClick = { onEditarEntrega(entrega) },
                            onDeleteClick = { onExcluirEntrega(entrega) }
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = Color(0xFFD5D5D5)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FundoPrototipo)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 65.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = VermelhoPrototipo,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total do dia",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = totalFormatado,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardEntregaModelo(
    entrega: Entrega,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val textoStatus = when (entrega.status) {
        StatusEntrega.PENDENTE -> "Pendente"
        StatusEntrega.CONCLUIDA -> "Entregue"
    }
    val corStatus = when (entrega.status) {
        StatusEntrega.PENDENTE -> AmareloPendente
        StatusEntrega.CONCLUIDA -> VerdeEntregue
    }
    val corTipo = when (entrega.tipoEncomenda) {
        TipoEncomenda.ENCOMENDA -> AmareloPendente
        TipoEncomenda.COMIDA -> AzulComida
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = corStatus,
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
        ) {
            Text(
                text = textoStatus,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp)
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(
                topStart = 0.dp,
                topEnd = 14.dp,
                bottomStart = 14.dp,
                bottomEnd = 14.dp
            ),
            colors = CardDefaults.cardColors(containerColor = FundoCardPrototipo),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = entrega.titulo,
                        color = VermelhoTextoEscuro,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entrega.descricao.ifBlank { "Descrição" },
                        color = VermelhoTextoEscuro.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = corTipo,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = entrega.tipoEncomenda.rotulo,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Excluir entrega",
                        tint = VermelhoPrototipo,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogExcluirEntrega(
    entrega: Entrega,
    onDismiss: () -> Unit,
    onConfirmar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Excluir entrega",
                fontWeight = FontWeight.Bold,
                color = VermelhoTextoEscuro
            )
        },
        text = {
            Text(
                text = "Deseja remover \"${entrega.titulo}\" do banco local?",
                fontSize = 14.sp,
                color = Color(0xFF222222)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = VermelhoPrototipo)
            ) {
                Text("Excluir", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

@Composable
private fun DialogPerfilUsuario(
    nomeUsuario: String,
    idUsuario: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Perfil do entregador",
                fontWeight = FontWeight.Bold,
                color = VermelhoTextoEscuro
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nome: $nomeUsuario",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF222222)
                )
                Text(
                    text = "ID: $idUsuario",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermelhoPrototipo
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = VermelhoPrototipo, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun DialogEditarEntrega(
    entrega: Entrega,
    onDismiss: () -> Unit,
    onSalvar: (Entrega) -> Unit
) {
    var titulo by remember(entrega.id) { mutableStateOf(entrega.titulo) }
    var descricao by remember(entrega.id) { mutableStateOf(entrega.descricao) }
    var tipo by remember(entrega.id) { mutableStateOf(entrega.tipoEncomenda) }
    var status by remember(entrega.id) { mutableStateOf(entrega.status) }
    var valorTexto by remember(entrega.id) {
        mutableStateOf(String.format(LocalePtBr, "%.2f", entrega.valor))
    }
    var menuTipoAberto by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.92f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Text(
                text = "Editar entrega",
                fontWeight = FontWeight.Bold,
                color = VermelhoTextoEscuro
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                        erro = null
                    },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Status",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermelhoTextoEscuro
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = status == StatusEntrega.PENDENTE,
                        onClick = { status = StatusEntrega.PENDENTE },
                        label = { Text("Pendente") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmareloPendente,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = status == StatusEntrega.CONCLUIDA,
                        onClick = { status = StatusEntrega.CONCLUIDA },
                        label = { Text("Entregue") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VerdeEntregue,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Text(
                    text = "Tipo",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermelhoTextoEscuro
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tipo.rotulo,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { menuTipoAberto = true },
                        trailingIcon = {
                            Text(
                                text = "▼",
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .clickable { menuTipoAberto = true }
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = menuTipoAberto,
                        onDismissRequest = { menuTipoAberto = false }
                    ) {
                        TipoEncomenda.entries.forEach { opcao ->
                            DropdownMenuItem(
                                text = { Text(opcao.rotulo) },
                                onClick = {
                                    tipo = opcao
                                    menuTipoAberto = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = { digitado ->
                        valorTexto = digitado.filter { it.isDigit() || it == ',' || it == '.' }
                        erro = null
                    },
                    label = { Text("Valor (R$)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (erro != null) {
                    Text(
                        text = erro!!,
                        color = VermelhoPrototipo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valorConvertido = valorTexto.trim().replace(",", ".").toDoubleOrNull()
                    when {
                        titulo.isBlank() -> erro = "Informe o título da entrega."
                        valorConvertido == null || valorConvertido < 0.0 -> erro = "Informe um valor válido."
                        else -> {
                            onSalvar(
                                entrega.copy(
                                    titulo = titulo.trim(),
                                    descricao = descricao.trim(),
                                    tipoEncomenda = tipo,
                                    status = status,
                                    valor = valorConvertido
                                )
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VermelhoPrototipo)
            ) {
                Text("Salvar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Tela Principal")
@Composable
fun TelaPrincipalEntregasPreview() {
    val entregasExemplo = listOf(
        Entrega(
            id = 1L,
            titulo = "Título da entrega",
            descricao = "Descrição",
            tipoEncomenda = TipoEncomenda.ENCOMENDA,
            status = StatusEntrega.CONCLUIDA,
            valor = 15.0
        ),
        Entrega(
            id = 2L,
            titulo = "Título da entrega",
            descricao = "Descrição",
            tipoEncomenda = TipoEncomenda.COMIDA,
            status = StatusEntrega.PENDENTE,
            valor = 12.5
        )
    )

    TelaPrincipalEntregas(
        nomeUsuario = "Usuário",
        entregas = entregasExemplo,
        totalDia = 27.5,
        onNovaEntrega = {},
        onPerfilClick = {},
        onEditarEntrega = {},
        onExcluirEntrega = {}
    )
}
