package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ivnvrmn.dolarapphometask.R
import com.ivnvrmn.dolarapphometask.ui.theme.GreenBrand
import com.ivnvrmn.dolarapphometask.ui.theme.GreySurface

@Composable
fun SwapArrow(
    onSwapClicked: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(32.dp)
            .clickable(onClick = onSwapClicked),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        IconButton(
            onClick = onSwapClicked,
            modifier = Modifier.size(24.dp).padding(6.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = GreenBrand,
                contentColor = Color.White,
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_swap),
                contentDescription = "Swap",
                modifier = Modifier.size(12.dp),
            )
        }
    }
}