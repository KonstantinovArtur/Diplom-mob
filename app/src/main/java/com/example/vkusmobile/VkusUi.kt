package com.example.vkusmobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vkusmobile.ui.theme.VkusBackground
import com.example.vkusmobile.ui.theme.VkusBlue
import com.example.vkusmobile.ui.theme.VkusBlueDark
import com.example.vkusmobile.ui.theme.VkusBorder
import com.example.vkusmobile.ui.theme.VkusDanger
import com.example.vkusmobile.ui.theme.VkusDangerSoft
import com.example.vkusmobile.ui.theme.VkusOrange
import com.example.vkusmobile.ui.theme.VkusOrangeDark
import com.example.vkusmobile.ui.theme.VkusOrangeSoft
import com.example.vkusmobile.ui.theme.VkusSurface
import com.example.vkusmobile.ui.theme.VkusSurfaceSoft
import com.example.vkusmobile.ui.theme.VkusText
import com.example.vkusmobile.ui.theme.VkusTextMuted

@Composable
fun VkusScreen(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        VkusBackground,
                        VkusSurfaceSoft
                    )
                )
            )
    ) {
        content()
    }
}

@Composable
fun VkusHeroCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            VkusBlue.copy(alpha = 0.08f),
                            VkusOrange.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusTextMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun VkusCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content()
        }
    }
}

@Composable
fun VkusPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = VkusBlue,
            contentColor = VkusSurface,
            disabledContainerColor = VkusBorder,
            disabledContentColor = VkusTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VkusSecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, VkusBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = VkusBlue,
            containerColor = VkusSurface,
            disabledContentColor = VkusTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VkusOrangeButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = VkusOrange,
            contentColor = VkusSurface,
            disabledContainerColor = VkusBorder,
            disabledContentColor = VkusTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VkusTextButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(
            contentColor = VkusBlue
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VkusChip(
    text: String,
    selected: Boolean = false,
    danger: Boolean = false
) {
    val background = when {
        danger -> VkusDangerSoft
        selected -> VkusOrangeSoft
        else -> VkusSurfaceSoft
    }

    val textColor = when {
        danger -> VkusDanger
        selected -> VkusOrangeDark
        else -> VkusTextMuted
    }

    val borderColor = when {
        danger -> VkusDanger.copy(alpha = 0.25f)
        selected -> VkusOrange.copy(alpha = 0.45f)
        else -> VkusBorder
    }

    Surface(
        shape = CircleShape,
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VkusLoadingCard(
    text: String = "Загрузка данных..."
) {
    VkusCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                color = VkusBlue
            )

            Text(
                text = text,
                color = VkusTextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun VkusErrorCard(
    title: String,
    message: String
) {
    VkusCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = VkusDanger,
            fontWeight = FontWeight.Black
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = VkusTextMuted
        )
    }
}

@Composable
fun VkusEmptyCard(
    title: String,
    message: String? = null
) {
    VkusCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = VkusText,
            fontWeight = FontWeight.Black
        )

        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted
            )
        }
    }
}

fun formatRub(value: Double?): String {
    return String.format(java.util.Locale.US, "%.2f ₽", value ?: 0.0)
}