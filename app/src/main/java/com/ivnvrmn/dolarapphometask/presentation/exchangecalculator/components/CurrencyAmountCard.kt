package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivnvrmn.dolarapphometask.R
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.CurrencyUi
import com.ivnvrmn.dolarapphometask.ui.theme.DarkGreyContent

@Composable
fun CurrencyAmountCard(
    currency: CurrencyUi,
    amount: String,
    onAmountChange: (String) -> Unit,
    showDropdown: Boolean,
    onCurrencyClick: () -> Unit,
    focused: Boolean,
    onFocused: () -> Unit,
    isUpdating: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCurrencyClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currency.flagEmoji,
                    fontSize = 18.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = currency.code,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                if (showDropdown) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down),
                        contentDescription = null
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            AmountInput(
                amount = amount,
                onAmountChange = onAmountChange,
                focused = focused,
                onFocused = onFocused,
                isUpdating = isUpdating,
            )
        }
    }
}