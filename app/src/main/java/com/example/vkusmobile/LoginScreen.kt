package com.example.vkusmobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.example.vkusmobile.ui.theme.VkusTextMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    onGoogleLoginClick: () -> Unit,
    onFakeLoginClick: () -> Unit,
    loginErrorText: String? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        VkusBackground,
                        VkusBlue.copy(alpha = 0.08f),
                        VkusOrange.copy(alpha = 0.10f)
                    )
                )
            )
            .padding(20.dp)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.size(92.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = VkusSurface
                ),
                border = BorderStroke(1.dp, VkusBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.college_logo),
                        contentDescription = "Логотип колледжа",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Text(
                text = "Мобильный буфет",
                color = VkusTextMuted,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = VkusSurface
                ),
                border = BorderStroke(1.dp, VkusBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    VkusBlue.copy(alpha = 0.08f),
                                    VkusOrange.copy(alpha = 0.08f)
                                )
                            )
                        )
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = VkusOrangeSoft,
                        border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "🍽 Буфет колледжа",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            color = VkusOrangeDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Text(
                        text = "Заказывайте еду удобно и без очереди",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Следите за скидками буфетов, выбирайте товары из доступного меню, оформите заказ и следите за его готовностью прямо в приложении.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VkusTextMuted,
                        fontWeight = FontWeight.SemiBold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VkusChip("Скидки")
                        VkusChip("Меню")
                        VkusChip("Заказ")
                        VkusChip("Готовность")
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    VkusPrimaryButton(
                        text = "Продолжить через Google",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onGoogleLoginClick
                    )

                    if (!loginErrorText.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = VkusDangerSoft,
                            border = BorderStroke(
                                width = 1.dp,
                                color = VkusDanger.copy(alpha = 0.25f)
                            )
                        ) {
                            Text(
                                text = loginErrorText,
                                modifier = Modifier.padding(14.dp),
                                color = VkusDanger,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Vkus · заказ еды в учебном буфете",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            color = VkusTextMuted,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}