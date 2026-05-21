package com.example.vkusmobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
import com.example.vkusmobile.ui.theme.VkusTextMuted

@Composable
fun CartScreen(
    cart: MobileCartResponse?,
    isLoading: Boolean,
    errorText: String?,
    isCheckoutLoading: Boolean,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onIncreaseQty: (MobileCartItemDto) -> Unit,
    onDecreaseQty: (MobileCartItemDto) -> Unit,
    onRemoveClick: (MobileCartItemDto) -> Unit,
    onRemoveComboClick: (MobileCartComboDto) -> Unit,
    onCheckoutClick: () -> Unit,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenOrdersClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VkusSurfaceSoft)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CartTopBar(
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenOrdersClick = onOpenOrdersClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        CartLoadingState()
                    }

                    errorText != null -> {
                        CartMessageState(
                            title = "Ошибка загрузки корзины",
                            message = errorText,
                            isError = true
                        )
                    }

                    cart == null || (cart.items.isEmpty() && cart.comboItems.isEmpty()) -> {
                        CartEmptyState(
                            onOpenMenuClick = onOpenMenuClick,
                            onOpenCombosClick = onOpenCombosClick
                        )
                    }

                    else -> {
                        CartContent(
                            cart = cart,
                            isCheckoutLoading = isCheckoutLoading,
                            onIncreaseQty = onIncreaseQty,
                            onDecreaseQty = onDecreaseQty,
                            onRemoveClick = onRemoveClick,
                            onRemoveComboClick = onRemoveComboClick,
                            onCheckoutClick = onCheckoutClick,
                            onOpenOrdersClick = onOpenOrdersClick
                        )
                    }
                }
            }

            CartBottomBar(
                selected = CartBottomTab.CART,
                onHomeClick = onBackClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = onOpenCombosClick,
                onCartClick = {},
                onOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
private fun CartContent(
    cart: MobileCartResponse,
    isCheckoutLoading: Boolean,
    onIncreaseQty: (MobileCartItemDto) -> Unit,
    onDecreaseQty: (MobileCartItemDto) -> Unit,
    onRemoveClick: (MobileCartItemDto) -> Unit,
    onRemoveComboClick: (MobileCartComboDto) -> Unit,
    onCheckoutClick: () -> Unit,
    onOpenOrdersClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CartHeroCard(
                totalItems = cart.totalItems,
                totalAmount = cart.totalAmount
            )
        }

        if (cart.items.isNotEmpty()) {
            item {
                CartSectionTitle(
                    title = "Товары",
                    subtitle = "Обычные позиции из меню"
                )
            }

            items(
                items = cart.items,
                key = { it.cartItemId }
            ) { item ->
                CartItemCard(
                    item = item,
                    onIncreaseQty = { onIncreaseQty(item) },
                    onDecreaseQty = { onDecreaseQty(item) },
                    onRemoveClick = { onRemoveClick(item) }
                )
            }
        }

        if (cart.comboItems.isNotEmpty()) {
            item {
                CartSectionTitle(
                    title = "Комбо-наборы",
                    subtitle = "Собранные наборы товаров"
                )
            }

            items(
                items = cart.comboItems,
                key = { it.cartComboId }
            ) { combo ->
                CartComboCard(
                    combo = combo,
                    onRemoveClick = { onRemoveComboClick(combo) }
                )
            }
        }

        item {
            CartSummaryCard(
                cart = cart,
                isCheckoutLoading = isCheckoutLoading,
                onCheckoutClick = onCheckoutClick,
                onOpenOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
private fun CartTopBar(
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenOrdersClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = VkusSurface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartCircleAction(
                text = "←",
                filled = true,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Корзина",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Проверьте товары перед оформлением",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            CartCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            CartCircleAction(
                text = "🧾",
                highlighted = true,
                onClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
private fun CartCircleAction(
    text: String,
    filled: Boolean = false,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val background = when {
        highlighted -> VkusOrangeSoft
        filled -> VkusBlue
        else -> VkusSurfaceSoft
    }

    val borderColor = when {
        highlighted -> VkusOrange.copy(alpha = 0.35f)
        filled -> VkusBlue
        else -> VkusBorder
    }

    val textColor = when {
        highlighted -> VkusOrangeDark
        filled -> VkusSurface
        else -> VkusBlueDark
    }

    Surface(
        modifier = Modifier
            .size(42.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun CartHeroCard(
    totalItems: Int,
    totalAmount: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            VkusBlue.copy(alpha = 0.08f),
                            VkusOrange.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = VkusOrangeSoft,
                border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "Позиций: $totalItems",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Ваш заказ",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Итого к оплате: ${formatCartPrice(totalAmount)}",
                style = MaterialTheme.typography.titleMedium,
                color = VkusOrangeDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Проверьте состав корзины и оформите заказ.",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CartSectionTitle(
    title: String,
    subtitle: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = VkusBlueDark,
            fontWeight = FontWeight.Black
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = VkusTextMuted
        )
    }
}

@Composable
private fun CartItemCard(
    item: MobileCartItemDto,
    onIncreaseQty: () -> Unit,
    onDecreaseQty: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            if (!item.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ApiClient.absoluteUrl(item.imageUrl),
                    contentDescription = item.name,
                    modifier = Modifier
                        .width(124.dp)
                        .fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(124.dp)
                        .fillMaxHeight()
                        .background(VkusSurfaceSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🍽",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Цена за 1: ${formatCartPrice(item.unitPrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Сумма: ${formatCartPrice(item.lineTotal)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QtyControl(
                        qty = item.qty,
                        canDecrease = item.qty > 1,
                        onMinusClick = onDecreaseQty,
                        onPlusClick = onIncreaseQty
                    )

                    RemoveButton(
                        text = "Удалить",
                        onClick = onRemoveClick
                    )
                }
            }
        }
    }
}

@Composable
private fun CartComboCard(
    combo: MobileCartComboDto,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(VkusOrangeSoft, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🥪",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = combo.comboName,
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Количество: ${combo.qty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted
                    )

                    Text(
                        text = "Сумма: ${formatCartPrice(combo.lineTotal)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusOrangeDark,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            HorizontalDivider(color = VkusBorder)

            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "Состав комбо",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                combo.items.forEach { item ->
                    ComboCartLine(item = item)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Цена за 1: ${formatCartPrice(combo.unitPrice)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted
                    )
                }

                RemoveButton(
                    text = "Удалить",
                    onClick = onRemoveClick
                )
            }
        }
    }
}

@Composable
private fun ComboCartLine(
    item: MobileCartComboSelectionDto
) {
    val extra = if (item.extraPrice != null && item.extraPrice > 0.0) {
        " · +${formatCartPrice(item.extraPrice)}"
    } else {
        ""
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = VkusSurfaceSoft,
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.slotName,
                modifier = Modifier.weight(0.85f),
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${item.productName}$extra",
                modifier = Modifier.weight(1.2f),
                style = MaterialTheme.typography.bodySmall,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QtyControl(
    qty: Int,
    canDecrease: Boolean,
    onMinusClick: () -> Unit,
    onPlusClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        QtyButton(
            text = "−",
            enabled = canDecrease,
            onClick = onMinusClick
        )

        Text(
            text = qty.toString(),
            modifier = Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            color = VkusBlueDark,
            fontWeight = FontWeight.Black
        )

        QtyButton(
            text = "+",
            enabled = true,
            onClick = onPlusClick
        )
    }
}

@Composable
private fun QtyButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(36.dp)
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        shape = CircleShape,
        color = if (enabled) VkusOrangeSoft else VkusSurfaceSoft,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) VkusOrange.copy(alpha = 0.35f) else VkusBorder
        )
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (enabled) VkusOrangeDark else VkusTextMuted,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun RemoveButton(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(36.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = VkusDangerSoft,
        border = BorderStroke(1.dp, VkusDanger.copy(alpha = 0.25f))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = VkusDanger,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun CartSummaryCard(
    cart: MobileCartResponse,
    isCheckoutLoading: Boolean,
    onCheckoutClick: () -> Unit,
    onOpenOrdersClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Итог заказа",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            SummaryLine(
                title = "Количество позиций",
                value = cart.totalItems.toString()
            )

            SummaryLine(
                title = "Сумма заказа",
                value = formatCartPrice(cart.totalAmount),
                accent = true
            )

            Button(
                onClick = onCheckoutClick,
                enabled = !isCheckoutLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VkusBlue,
                    contentColor = VkusSurface,
                    disabledContainerColor = VkusSurfaceSoft,
                    disabledContentColor = VkusTextMuted
                )
            ) {
                Text(
                    text = if (isCheckoutLoading) "Оформление..." else "Оформить заказ",
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onOpenOrdersClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VkusOrange,
                    contentColor = VkusSurface
                )
            ) {
                Text(
                    text = "Мои заказы",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(
    title: String,
    value: String,
    accent: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = VkusTextMuted
        )

        Text(
            text = value,
            style = if (accent) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (accent) VkusOrangeDark else VkusBlueDark,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun CartLoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = VkusSurface
            ),
            border = BorderStroke(1.dp, VkusBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = VkusBlue
                )

                Text(
                    text = "Загружаем корзину...",
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun CartMessageState(
    title: String,
    message: String,
    isError: Boolean = false
) {
    val background = if (isError) VkusDangerSoft else VkusSurface
    val border = if (isError) VkusDanger.copy(alpha = 0.25f) else VkusBorder
    val titleColor = if (isError) VkusDanger else VkusBlueDark

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = background
            ),
            border = BorderStroke(1.dp, border)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusTextMuted
                )
            }
        }
    }
}

@Composable
private fun CartEmptyState(
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = VkusSurface
            ),
            border = BorderStroke(1.dp, VkusBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                VkusBlue.copy(alpha = 0.08f),
                                VkusOrange.copy(alpha = 0.10f)
                            )
                        )
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🛒",
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Корзина пуста",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Добавьте товары из меню или соберите комбо-набор.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusTextMuted,
                    fontWeight = FontWeight.SemiBold
                )

                Button(
                    onClick = onOpenMenuClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VkusBlue,
                        contentColor = VkusSurface
                    )
                ) {
                    Text(
                        text = "Открыть меню",
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onOpenCombosClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VkusOrange,
                        contentColor = VkusSurface
                    )
                ) {
                    Text(
                        text = "Открыть комбо",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private enum class CartBottomTab {
    HOME,
    MENU,
    COMBOS,
    CART,
    ORDERS
}

@Composable
private fun CartBottomBar(
    selected: CartBottomTab,
    onHomeClick: () -> Unit,
    onMenuClick: () -> Unit,
    onCombosClick: () -> Unit,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = VkusSurface,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CartFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                selected = selected == CartBottomTab.HOME,
                onClick = onHomeClick
            )

            CartFooterItem(
                title = "Меню",
                icon = "🍽",
                modifier = Modifier.weight(1f),
                selected = selected == CartBottomTab.MENU,
                onClick = onMenuClick
            )

            CartFooterItem(
                title = "Комбо",
                icon = "🥪",
                modifier = Modifier.weight(1f),
                selected = selected == CartBottomTab.COMBOS,
                onClick = onCombosClick
            )

            CartFooterItem(
                title = "Корзина",
                icon = "🛒",
                modifier = Modifier.weight(1f),
                selected = selected == CartBottomTab.CART,
                onClick = onCartClick
            )

            CartFooterItem(
                title = "Заказы",
                icon = "🧾",
                modifier = Modifier.weight(1f),
                selected = selected == CartBottomTab.ORDERS,
                onClick = onOrdersClick
            )
        }
    }
}

@Composable
private fun CartFooterItem(
    title: String,
    icon: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val background = if (selected) VkusOrangeSoft else VkusSurfaceSoft
    val textColor = if (selected) VkusOrangeDark else VkusTextMuted
    val borderColor = if (selected) VkusOrange.copy(alpha = 0.35f) else VkusBorder

    Surface(
        modifier = modifier
            .height(58.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = title,
                color = textColor,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatCartPrice(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        "${value.toLong()} ₽"
    } else {
        String.format("%.2f ₽", value)
    }
}