package com.pizzaria.entregadorpizzars

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.pizzaria.entregadorpizzars.data.local.AppDatabase
import com.pizzaria.entregadorpizzars.data.EntregadorEntity
import com.pizzaria.entregadorpizzars.ui.RecorteCurvoBase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val FundoClaroLogin = Color(0xFFE5E4E4)
private val VermelhoAcesso = Color(0xFFBD0707)
private val CinzaCampo = Color(0xFFEDEDED)

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val idGerado = intent.getStringExtra("EXTRA_ID_ENTREGADOR")

        setContent {
            val context = LocalContext.current

            TelaLoginPrototipo(
                codigoInicial = idGerado.orEmpty(),
                onAcessar = { codigoDigitado, onResultado ->
                    val limpo = codigoDigitado.trim()
                    val codigoNumerico = limpo.toIntOrNull()

                    if (codigoNumerico == null) {
                        onResultado(false)
                        return@TelaLoginPrototipo
                    }

                    lifecycleScope.launch {
                        val dao = AppDatabase.obterInstancia(context).entregadorDao()

                        val entregador: EntregadorEntity? = withContext(Dispatchers.IO) {
                            val encontrado = dao.buscarPorId(codigoNumerico)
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

                        if (entregador != null) {
                            val intentMain = Intent(context, MainActivity::class.java).apply {
                                putExtra("EXTRA_ID_ENTREGADOR", entregador.id.toString())
                                putExtra("EXTRA_NOME_ENTREGADOR", entregador.Nome)
                                putExtra("EXTRA_TELEFONE_ENTREGADOR", entregador.Telefone)
                                putExtra("EXTRA_OBS_ENTREGADOR", entregador.Observacao)
                                putExtra("EXTRA_VEICULO_ENTREGADOR", entregador.veiculo.exibicao)
                                putExtra(
                                    "EXTRA_DISPONIBILIDADE_ENTREGADOR",
                                    entregador.disponibilidade.name.lowercase()
                                )
                            }
                            context.startActivity(intentMain)
                            finish()
                            onResultado(true)
                        } else {
                            onResultado(false)
                        }
                    }
                },
                onAbrirCadastro = {
                    context.startActivity(Intent(context, CadastroActivity::class.java))
                }
            )
        }
    }
}

@Composable
fun TelaLoginPrototipo(
    codigoInicial: String = "",
    onAcessar: (String, (Boolean) -> Unit) -> Unit,
    onAbrirCadastro: () -> Unit
) {
    var codigo by remember(codigoInicial) { mutableStateOf(codigoInicial) }
    var erro by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoClaroLogin)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RecorteCurvoBase)
                .background(Color(0xFF2B2B2B)),
            contentAlignment = Alignment.BottomStart
        ) {
            Image(
                painter = painterResource(id = R.drawable.entregador_editado),
                contentDescription = "Foto do entregador",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter, // mantém o rosto e o boné enquadrados no topo
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Digite seu código de acesso:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF770505)
            )

            OutlinedTextField(
                value = codigo,
                onValueChange = {
                    codigo = it
                    erro = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(30.dp),
                placeholder = { Text("XXXXXX", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CinzaCampo,
                    unfocusedContainerColor = CinzaCampo,
                    focusedBorderColor = VermelhoAcesso,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            if (erro != null) {
                Text(
                    text = erro!!,
                    color = VermelhoAcesso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    if (codigo.isBlank()) {
                        erro = "Digite o seu código de acesso."
                    } else {
                        onAcessar(codigo) { encontrado ->
                            if (!encontrado) {
                                erro = "Código não encontrado. Cadastre-se abaixo."
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VermelhoAcesso)
            ) {
                Text(
                    text = "avançar",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Ainda não tem? ",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = "Cadastre-se aqui",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermelhoAcesso,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onAbrirCadastro() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TelaLoginPrototipoPreview() {
    TelaLoginPrototipo(
        onAcessar = { _, onResultado -> onResultado(true) },
        onAbrirCadastro = {}
    )
}