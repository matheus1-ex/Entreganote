package com.pizzaria.entreganote.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pizzaria.entreganote.R

val RecorteCurvoBase = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val profundidadeCurva = h * 0.24f

    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h - profundidadeCurva)
    quadraticTo(
        x1 = w / 2f,
        y1 = h + profundidadeCurva * 0.80f,
        x2 = 0f,
        y2 = h - profundidadeCurva
    )
    close()
}

val FormaCirculo: Shape = CircleShape

@Composable
fun ImagemCircularUi(
    modifier: Modifier = Modifier,
    tamanho: Dp = 300.dp,
    @DrawableRes imagemRes: Int = R.drawable.entregador_editado,
    corFundo: Color = Color(0xFF2B2B2B),
    corBorda: Color = Color.White,
    larguraBorda: Dp = 0.dp
) {
    Box(
        modifier = modifier
            .size(tamanho)
            .clip(FormaCirculo)
            .background(corFundo)
            .then(
                if (larguraBorda > 0.dp) {
                    Modifier.border(larguraBorda, corBorda, FormaCirculo)
                } else {
                    Modifier
                }
            )
    ) {
        Image(
            painter = painterResource(id = imagemRes),
            contentDescription = "Foto do entregador",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ImagemCircularUiPreview() {
    ImagemCircularUi(
        tamanho = 150.dp,
        larguraBorda = 2.dp,
        corBorda = Color(0xFFC81010)
    )
}