package com.delivery.entreganote

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.delivery.entreganote.data.EntregadorEntity
import com.delivery.entreganote.data.local.AppDatabase
import com.delivery.entreganote.model.StatusPedido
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
                onCadastrar = { nome, senha ->
                    val nomeLimpo = nome.trim().ifEmpty { "Entregador" }
                    val senhaLimpa = senha.trim()

                    lifecycleScope.launch {
                        val dao = AppDatabase.obterInstancia(context).entregadorDao()

                        val [novoId, entidadeSalva] = withContext(Dispatchers.IO) {
                            var idGerado = Random.nextInt(100000, 999999)
                            while (dao.buscarPorId(idGerado) != null) {
                                idGerado = Random.nextInt(100000, 999999)
                            }

                            val agora = System.currentTimeMillis()
                            val entity = EntregadorEntity(
                                id = idGerado,
                                Nome = nomeLimpo,
                                Telefone = "",
                                Observacao = " ",
                                Senha = senhaLimpa,
                                statusPedido = StatusPedido.NENHUMA_ENTREGA,
                                ultimaSincronizacaoMillis = agora
                            )
                            dao.inserir(entity)
                            idGerado to entity
                        }

                        Toast.makeText(
                            context,
                            "Cadastro realizado! Faça login com sua senha.",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()

                        /*
                        // Se preferir abrir a MainActivity direto após cadastrar, use este bloco:
                        val intentMain = Intent(context, MainActivity::class.java).apply {
                            putExtra("EXTRA_ID_ENTREGADOR", novoId.toString())
                            putExtra("EXTRA_NOME_ENTREGADOR", entidadeSalva.Nome)
                            putExtra("EXTRA_TELEFONE_ENTREGADOR", entidadeSalva.Telefone)
                            putExtra("EXTRA_OBS_ENTREGADOR", "")
                            putExtra("EXTRA_VEICULO_ENTREGADOR", TipoVeiculo.MOTO.exibicao)
                            putExtra(
                                "EXTRA_DISPONIBILIDADE_ENTREGADOR",
                                Disponivel.DISPONIVEL.name.lowercase()
                            )
                        }
                        context.startActivity(intentMain)
                        finish()
                        */
                    }
                }
            )
        }
    }
}

@Composable
fun TelaCadastroPrototipo(
    onVoltarLogin: () -> Unit,
    onCadastrar: (String, String) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var mostrarSenha by remember { mutableStateOf(false) }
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
            value = senha,
            onValueChange = {
                senha = it
                erro = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("Senha", color = Color.Gray) },
            visualTransformation = if (mostrarSenha) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                Text(
                    text = if (mostrarSenha) "Ocultar" else "Ver",
                    color = VermelhoCadastroBtn,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(end = 14.dp)
                        .clickable { mostrarSenha = !mostrarSenha }
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoCadastro,
                unfocusedContainerColor = CinzaCampoCadastro,
                focusedBorderColor = VermelhoCadastroBtn,
                unfocusedBorderColor = Color.Transparent
            )
        )

        OutlinedTextField(
            value = confirmarSenha,
            onValueChange = {
                confirmarSenha = it
                erro = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("Confirmar senha", color = Color.Gray) },
            visualTransformation = if (mostrarSenha) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampoCadastro,
                unfocusedContainerColor = CinzaCampoCadastro,
                focusedBorderColor = VermelhoCadastroBtn,
                unfocusedBorderColor = Color.Transparent
            )
        )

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
                when {
                    nome.isBlank() -> {
                        erro = "Preencha o seu nome."
                    }
                    senha.isBlank() -> {
                        erro = "Digite uma senha."
                    }
                    senha.length < 4 -> {
                        erro = "A senha deve ter pelo menos 4 caracteres."
                    }
                    confirmarSenha != senha -> {
                        erro = "As senhas não conferem."
                    }
                    else -> {
                        onCadastrar(nome, senha)
                    }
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
        onCadastrar = { _, _ -> }
    )
}