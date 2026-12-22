package com.delivery.entreganote

import android.content.Intent
import android.content.res.Configuration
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.delivery.entreganote.ui.RecorteCurvoBase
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

        setContent {
            val context = LocalContext.current

            TelaLoginPrototipo(
                onAcessar = { senhaDigitada, onResultado ->
                    val senhaLimpa = senhaDigitada.trim()

                    if (senhaLimpa.isEmpty()) {
                        onResultado(false)
                        return@TelaLoginPrototipo
                    }

                    lifecycleScope.launch {
                        val dao = AppDatabase.obterInstancia(context).entregadorDao()

                        val entregador: EntregadorEntity? = withContext(Dispatchers.IO) {
                            dao.buscarPorSenha(senhaLimpa)
                        }

                        if (entregador != null) {
                            val intentMain = Intent(context, MainActivity::class.java).apply {
                                putExtra("EXTRA_ID_ENTREGADOR", entregador.id.toString())
                                putExtra("EXTRA_NOME_ENTREGADOR", entregador.Nome)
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
    onAcessar: (String, (Boolean) -> Unit) -> Unit,
    onAbrirCadastro: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var senha by remember { mutableStateOf("") }
    var mostrarSenha by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    var carregando by remember { mutableStateOf(false) }

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoClaroLogin)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp))
                    .background(Color(0xFF8F0404)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_entreganote),
                    contentDescription = "Foto do entregador",
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center,
                    modifier = Modifier
                        .size(140.dp)
                        .padding(12.dp)
                )
            }

            FormularioLogin(
                senha = senha,
                onSenhaChange = {
                    senha = it
                    erro = null
                },
                mostrarSenha = mostrarSenha,
                onToggleMostrarSenha = { mostrarSenha = !mostrarSenha },
                erro = erro,
                carregando = carregando,
                onSubmit = {
                    if (senha.isBlank()) {
                        erro = "Digite a sua senha."
                    } else if (!carregando) {
                        carregando = true
                        erro = null
                        onAcessar(senha) { encontrado ->
                            carregando = false
                            if (!encontrado) {
                                erro = "Senha incorreta ou não cadastrada."
                            }
                        }
                    }
                },
                onAbrirCadastro = onAbrirCadastro,
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoClaroLogin)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .clip(RecorteCurvoBase)
                    .background(Color(0xFF8F0404)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_entreganote),
                    contentDescription = "Foto do entregador",
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .size(190.dp)
                        .padding(bottom = 28.dp)
                )
            }

            FormularioLogin(
                senha = senha,
                onSenhaChange = {
                    senha = it
                    erro = null
                },
                mostrarSenha = mostrarSenha,
                onToggleMostrarSenha = { mostrarSenha = !mostrarSenha },
                erro = erro,
                carregando = carregando,
                onSubmit = {
                    if (senha.isBlank()) {
                        erro = "Digite a sua senha."
                    } else if (!carregando) {
                        carregando = true
                        erro = null
                        onAcessar(senha) { encontrado ->
                            carregando = false
                            if (!encontrado) {
                                erro = "Senha incorreta ou não cadastrada."
                            }
                        }
                    }
                },
                onAbrirCadastro = onAbrirCadastro,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 34.dp)
            )
        }
    }
}

@Composable
private fun FormularioLogin(
    senha: String,
    onSenhaChange: (String) -> Unit,
    mostrarSenha: Boolean,
    onToggleMostrarSenha: () -> Unit,
    erro: String?,
    carregando: Boolean,
    onSubmit: () -> Unit,
    onAbrirCadastro: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Digite sua senha",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF770505)
        )

        OutlinedTextField(
            value = senha,
            onValueChange = onSenhaChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !carregando,
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            placeholder = { Text("••••••••", color = Color.Gray) },
            visualTransformation = if (mostrarSenha) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                Text(
                    text = if (mostrarSenha) "Ocultar" else "Ver",
                    color = VermelhoAcesso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(end = 14.dp)
                        .clickable(enabled = !carregando) { onToggleMostrarSenha() }
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinzaCampo,
                unfocusedContainerColor = CinzaCampo,
                focusedBorderColor = VermelhoAcesso,
                unfocusedBorderColor = Color.Transparent
            )
        )

        if (erro != null) {
            Text(
                text = erro,
                color = VermelhoAcesso,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onSubmit,
            enabled = !carregando,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VermelhoAcesso)
        ) {
            if (carregando) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "avançar",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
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
                modifier = Modifier.clickable(enabled = !carregando) { onAbrirCadastro() }
            )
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
