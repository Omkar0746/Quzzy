package com.practice.quzzy.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.practice.quzzy.R

@Composable
fun QuzzyLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    contentDescription: String? = "Quzzy"
) {
    Image(
        painter = painterResource(id = R.drawable.ic_quzzy_logo),
        contentDescription = contentDescription,
        modifier = modifier.size(size)
    )
}
