package com.pizzaria.entregadorpizzars

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.pizzaria.entregadorpizzars.data.local.AppDatabase
import com.pizzaria.entregadorpizzars.data.EntregadorEntity
import com.pizzaria.entregadorpizzars.model.Disponivel
import com.pizzaria.entregadorpizzars.model.Entregador
import com.pizzaria.entregadorpizzars.model.StatusPedido
import com.pizzaria.entregadorpizzars.model.TipoVeiculo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

private val FundoCadastroClaro = Color(0xFFF6F6F6)
private val VermelhoCadastroBtn = Color(0xFFC81010)
private val CinzaCampoCadastro = Color(0xFFEDEDED)

class CadastroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current

            TelaCadastroPrototipo(
                onVoltarLogin = {
                    finish()
                },
                onCadastrar = { nome, telefone, observacao, veiculo, disponibilidade ->
                    val novoEntregador = Entregador(
                        Nome = nome.trim().ifEmpty { "Entregador" },
                        Telefone = telefone.trim(),
                        Observacao = observacao.trim(),
                        veiculo = veiculo,
                        disponibilidade = disponibilidade
                    )

                    lifecycleScope.launch {
                        val dao = AppDatabase.obterInstancia(context).entregadorDao()

                        val (novoId, entidadeSalva) = withContext(Dispatchers.IO) {
                            var idGerado = Random.nextInt(100000, 999999)
                            while (dao.buscarPorId(idGerado) != null) {
                                idGerado = Random.nextInt(100000, 999999)
                            }

                            val agora = System.currentTimeMillis()
                            val entity = EntregadorEntity(
                                id = idGerado,
                                Nome = novoEntregador.Nome,
                                Telefone = novoEntregador.Telefone,
                                Observacao = novoEntregador.Observacao,
                                veiculo = novoEntregador.veiculo,
                                disponibilidade = novoEntregador.disponibilidade,
                                statusPedido = StatusPedido.NENHUMA_ENTREGA,
                                ultimaSincronizacaoMillis = agora
                            )
                            dao.inserir(entity)
                            idGerado to entity
                        }

                        val intentMain = Intent(context, MainActivity::class.java).apply {
                            putExtra("EXTRA_ID_ENTREGADOR", novoId.toString())
                            putExtra("EXTRA_NOME_ENTREGADOR", entidadeSalva.Nome)
                            putExtra("EXTRA_TELEFONE_ENTREGADOR", entidadeSalva.Telefone)
                            putExtra("EXTRA_OBS_ENTREGADOR", entidadeSalva.Observacao)
                            putExtra("EXTRA_VEICULO_ENTREGADOR", entidadeSalva.veiculo.exibicao)
                            putExtra(
                                "EXTRA_DISPONIBILIDADE_ENTREGADOR",
                                entidadeSalva.disponibilidade.name.lowercase()
                            )
                        }
                        context.startActivity(intentMain)
                        finish()
                    }
                }
            )
        }
    }
}

@Composable
fun TelaCadastroPrototipo(
    onVoltarLogin: () -> Unit,
    onCadastrar: (String, String, String, TipoVeiculo, Disponivel) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var observacao by remember { mutableStateOf("") }

    var veiculoSelecionado by remember { mutableStateOf<TipoVeiculo?>(null) }
    var menuVeiculoAberto by remember { mutableStateOf(false) }

    var disponibilidadeSelecionada by remember { mutableStateOf<Disponivel?>(null) }
    var menuDispAberto by remember { mutableStateOf(false) }

    var erro by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoCadastroClaro)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "seja bem-vindo",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6C0101)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = {
                nome = it
                erro = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("Nome", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoCadastro,
                unfocusedContainerColor = CinzaCampoCadastro,
                focusedBorderColor = VermelhoCadastroBtn,
                unfocusedBorderColor = Color.Transparent
            )
        )

        OutlinedTextField(
            value = telefone,
            onValueChange = {
                telefone = it
                erro = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("Telefone", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoCadastro,
                unfocusedContainerColor = CinzaCampoCadastro,
                focusedBorderColor = VermelhoCadastroBtn,
                unfocusedBorderColor = Color.Transparent
            )
        )

        OutlinedTextField(
            value = observacao,
            onValueChange = {
                observacao = it
                erro = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("Observação", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoCadastro,
                unfocusedContainerColor = CinzaCampoCadastro,
                focusedBorderColor = VermelhoCadastroBtn,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = veiculoSelecionado?.exibicao.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { menuVeiculoAberto = true },
                singleLine = true,
                shape = RoundedCornerShape(30.dp),
                placeholder = { Text("Selecione o veículo", color = Color.Gray) },
                trailingIcon = { Text("▾", color = VermelhoCadastroBtn, fontSize = 30.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = CinzaCampoCadastro,
                    disabledTextColor = Color(0xFF222222),
                    disabledBorderColor = Color.Transparent
                )
            )
            DropdownMenu(
                expanded = menuVeiculoAberto,
                onDismissRequest = { menuVeiculoAberto = false }
            ) {
                TipoVeiculo.entries.forEach { tipo ->
                    DropdownMenuItem(
                        text = { Text(tipo.exibicao) },
                        onClick = {
                            veiculoSelecionado = tipo
                            menuVeiculoAberto = false
                            erro = null
                        }
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = disponibilidadeSelecionada?.name?.lowercase().orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { menuDispAberto = true },
                singleLine = true,
                shape = RoundedCornerShape(30.dp),
                placeholder = { Text("Você está disponível?", color = Color.Gray) },
                trailingIcon = { Text("▾", color = VermelhoCadastroBtn, fontSize = 30.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = CinzaCampoCadastro,
                    disabledTextColor = Color(0xFF222222),
                    disabledBorderColor = Color.Transparent
                )
            )
            DropdownMenu(
                expanded = menuDispAberto,
                onDismissRequest = { menuDispAberto = false }
            ) {
                Disponivel.entries.forEach { disp ->
                    DropdownMenuItem(
                        text = { Text(disp.name.lowercase()) },
                        onClick = {
                            disponibilidadeSelecionada = disp
                            menuDispAberto = false
                            erro = null
                        }
                    )
                }
            }
        }

        if (erro != null) {
            Text(
                text = erro!!,
                color = VermelhoCadastroBtn,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (nome.isBlank()) {
                    erro = "Preencha o seu nome."
                } else {
                    onCadastrar(
                        nome,
                        telefone,
                        observacao,
                        veiculoSelecionado ?: TipoVeiculo.MOTO,
                        disponibilidadeSelecionada ?: Disponivel.DISPONIVEL
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VermelhoCadastroBtn)
        ) {
            Text(
                text = "cadastrar",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }

        Text(
            text = "Voltar para o login",
            fontSize = 12.sp,
            color = Color.DarkGray,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .padding(top = 4.dp)
                .clickable { onVoltarLogin() }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TelaCadastroPrototipoPreview() {
    TelaCadastroPrototipo(
        onVoltarLogin = {},
        onCadastrar = { _, _, _, _, _ -> }
    )
}