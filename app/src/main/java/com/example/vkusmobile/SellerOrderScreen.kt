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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.vkusmobile.ui.theme.VkusBlue
import com.example.vkusmobile.ui.theme.VkusBlueDark
import com.example.vkusmobile.ui.theme.VkusBorder
import com.example.vkusmobile.ui.theme.VkusDanger
import com.example.vkusmobile.ui.theme.VkusDangerSoft
import com.example.vkusmobile.ui.theme.VkusOrange
import com.example.vkusmobile.ui.theme.VkusOrangeDark
import com.example.vkusmobile.ui.theme.VkusOrangeSoft
import com.example.vkusmobile.ui.theme.VkusSuccess
import com.example.vkusmobile.ui.theme.VkusSuccessSoft
import com.example.vkusmobile.ui.theme.VkusSurface
import com.example.vkusmobile.ui.theme.VkusSurfaceSoft
import com.example.vkusmobile.ui.theme.VkusTextMuted

@Composable
fun SellerOrdersScreen(
    orders: List<MobileSellerOrderSummaryDto>,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenOrderClick: (Long) -> Unit,
    onOpenSellerStocksClick: () -> Unit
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
            SellerOrderTopBar(
                title = "Заказы продавца",
                subtitle = "Обработка и выдача заказов",
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenSellerStocksClick = onOpenSellerStocksClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        SellerOrderLoadingState("Загружаем заказы...")
                    }

                    errorText != null -> {
                        SellerOrderMessageState(
                            title = "Ошибка загрузки заказов",
                            message = errorText,
                            isError = true
                        )
                    }

                    orders.isEmpty() -> {
                        SellerOrdersEmptyState()
                    }

                    else -> {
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
                                SellerOrdersHeroCard(
                                    ordersCount = orders.size,
                                    activeCount = orders.count {
                                        it.status.lowercase() !in listOf("issued", "cancelled")
                                    }
                                )
                            }

                            items(
                                items = orders,
                                key = { it.orderId }
                            ) { order ->
                                SellerOrderSummaryCard(
                                    order = order,
                                    onOpenOrderClick = { onOpenOrderClick(order.orderId) }
                                )
                            }
                        }
                    }
                }
            }

            SellerBottomBar(
                selected = SellerBottomTab.ORDERS,
                onHomeClick = onBackClick,
                onOrdersClick = {},
                onStocksClick = onOpenSellerStocksClick
            )
        }
    }
}

@Composable
fun SellerOrderDetailScreen(
    order: MobileSellerOrderDetailResponse?,
    isLoading: Boolean,
    isActionLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onToAssemblingClick: (Long) -> Unit,
    onToReadyClick: (Long) -> Unit,
    onIssueClick: (Long, String) -> Unit,
    onCancelClick: (Long) -> Unit,
    onHomeClick: () -> Unit,
    onOpenSellerOrdersClick: () -> Unit,
    onOpenSellerStocksClick: () -> Unit
) {
    var pickupCodeInput by remember(order?.orderId) {
        mutableStateOf("")
    }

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
            SellerOrderTopBar(
                title = order?.let { "Заказ №${it.orderId}" } ?: "Заказ",
                subtitle = "Детали и управление статусом",
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenSellerStocksClick = onOpenSellerStocksClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        SellerOrderLoadingState("Загружаем заказ...")
                    }

                    errorText != null -> {
                        SellerOrderMessageState(
                            title = "Ошибка загрузки заказа",
                            message = errorText,
                            isError = true
                        )
                    }

                    order == null -> {
                        SellerOrderMessageState(
                            title = "Заказ не найден",
                            message = "Вернитесь к списку заказов и попробуйте открыть его ещё раз."
                        )
                    }

                    else -> {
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
                                SellerOrderDetailHeroCard(order = order)
                            }

                            item {
                                SellerBuyerCard(order = order)
                            }

                            if (order.items.isNotEmpty()) {
                                item {
                                    SellerSectionTitle(
                                        title = "Товары",
                                        subtitle = "Позиции из меню"
                                    )
                                }

                                items(
                                    items = order.items,
                                    key = { it.orderItemId }
                                ) { item ->
                                    SellerOrderProductCard(item = item)
                                }
                            }

                            if (order.combos.isNotEmpty()) {
                                item {
                                    SellerSectionTitle(
                                        title = "Комбо-наборы",
                                        subtitle = "Собранные наборы в заказе"
                                    )
                                }

                                items(
                                    items = order.combos,
                                    key = { it.orderComboId }
                                ) { combo ->
                                    SellerOrderComboCard(combo = combo)
                                }
                            }

                            item {
                                SellerOrderTotalCard(order = order)
                            }

                            item {
                                SellerOrderActionsCard(
                                    order = order,
                                    isActionLoading = isActionLoading,
                                    pickupCodeInput = pickupCodeInput,
                                    onPickupCodeChange = { pickupCodeInput = it },
                                    onToAssemblingClick = { onToAssemblingClick(order.orderId) },
                                    onToReadyClick = { onToReadyClick(order.orderId) },
                                    onIssueClick = {
                                        onIssueClick(order.orderId, pickupCodeInput)
                                    },
                                    onCancelClick = { onCancelClick(order.orderId) }
                                )
                            }
                        }
                    }
                }
            }

            SellerBottomBar(
                selected = SellerBottomTab.ORDERS,
                onHomeClick = onHomeClick,
                onOrdersClick = onOpenSellerOrdersClick,
                onStocksClick = onOpenSellerStocksClick
            )
        }
    }
}

@Composable
private fun SellerOrderTopBar(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenSellerStocksClick: () -> Unit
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
            SellerCircleAction(
                text = "←",
                filled = true,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            SellerCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            SellerCircleAction(
                text = "📊",
                highlighted = true,
                onClick = onOpenSellerStocksClick
            )
        }
    }
}

@Composable
private fun SellerCircleAction(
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
        Box(contentAlignment = Alignment.Center) {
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
private fun SellerOrdersHeroCard(
    ordersCount: Int,
    activeCount: Int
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
                    text = "Активных заказов: $activeCount",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Рабочая очередь",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Принимайте заказы, переводите их в сборку, отмечайте готовыми и выдавайте по коду.",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Всего заказов в списке: $ordersCount",
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted
            )
        }
    }
}

@Composable
private fun SellerOrderSummaryCard(
    order: MobileSellerOrderSummaryDto,
    onOpenOrderClick: () -> Unit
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(VkusOrangeSoft, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📦",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Заказ №${order.orderId}",
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Покупатель: ${order.buyerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Сумма: ${formatSellerPrice(order.finalAmount)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusOrangeDark,
                        fontWeight = FontWeight.Black
                    )
                }

                SellerStatusChip(
                    text = sellerStatusLabel(order.status),
                    status = order.status
                )
            }

            HorizontalDivider(color = VkusBorder)

            SellerInfoLine(
                title = "Создан",
                value = order.createdAt ?: "-"
            )

            SellerInfoLine(
                title = "Оплата",
                value = sellerPaymentLabel(order.paymentStatus)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (order.canToAssembling) {
                    SellerSmallChip("Нужно принять")
                }

                if (order.canToReady) {
                    SellerSmallChip("В сборке")
                }

                if (order.canIssue) {
                    SellerSmallChip("К выдаче")
                }

                if (order.canCancel) {
                    SellerSmallChip("Можно отменить")
                }
            }

            Button(
                onClick = onOpenOrderClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VkusBlue,
                    contentColor = VkusSurface
                )
            ) {
                Text(
                    text = "Открыть заказ",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SellerOrderDetailHeroCard(
    order: MobileSellerOrderDetailResponse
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SellerStatusChip(
                text = sellerStatusLabel(order.status),
                status = order.status
            )

            Text(
                text = "Заказ №${order.orderId}",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Создан: ${order.createdAt ?: "-"}",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            SellerInfoLine(
                title = "Оплата",
                value = sellerPaymentLabel(order.paymentStatus)
            )


        }
    }
}

@Composable
private fun SellerBuyerCard(
    order: MobileSellerOrderDetailResponse
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Покупатель",
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            SellerInfoLine(
                title = "Имя",
                value = order.buyerName
            )

            SellerInfoLine(
                title = "Email",
                value = order.buyerEmail ?: "-"
            )

            SellerInfoLine(
                title = "Код действует до",
                value = order.pickupCodeExpiresAt ?: "-"
            )
        }
    }
}

@Composable
private fun SellerSectionTitle(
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
private fun SellerOrderProductCard(
    item: MobileOrderItemDto
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.productName,
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            SellerInfoLine("Количество", item.qty.toString())
            SellerInfoLine("Цена", formatSellerPrice(item.unitPrice))
            SellerInfoLine("Скидка", formatSellerPrice(item.discountAmount))
            SellerInfoLine("Сумма", formatSellerPrice(item.finalLineAmount), accent = true)
        }
    }
}

@Composable
private fun SellerOrderComboCard(
    combo: MobileOrderComboDto
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(VkusOrangeSoft, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🥪",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = combo.comboName,
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Количество: ${combo.qty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted
                    )
                }
            }

            SellerInfoLine(
                title = "Цена комбо",
                value = formatSellerPrice(combo.comboPriceSnapshot),
                accent = true
            )

            HorizontalDivider(color = VkusBorder)

            combo.items.forEach { item ->
                val extra = if ((item.extraPrice ?: 0.0) > 0.0) {
                    " · +${formatSellerPrice(item.extraPrice)}"
                } else {
                    ""
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = VkusSurfaceSoft,
                    border = BorderStroke(1.dp, VkusBorder)
                ) {
                    Text(
                        text = "${item.slotName}: ${item.productName} x${item.qty}$extra",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SellerOrderTotalCard(
    order: MobileSellerOrderDetailResponse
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

            SellerInfoLine("Итого без скидок", formatSellerPrice(order.totalAmount))
            SellerInfoLine("Скидка", formatSellerPrice(order.discountAmount))
            SellerInfoLine("К оплате", formatSellerPrice(order.finalAmount), accent = true)
        }
    }
}

@Composable
private fun SellerOrderActionsCard(
    order: MobileSellerOrderDetailResponse,
    isActionLoading: Boolean,
    pickupCodeInput: String,
    onPickupCodeChange: (String) -> Unit,
    onToAssemblingClick: () -> Unit,
    onToReadyClick: () -> Unit,
    onIssueClick: () -> Unit,
    onCancelClick: () -> Unit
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
                text = "Управление заказом",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Изменяйте статус заказа по мере обработки и выдачи.",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted
            )

            if (order.canToAssembling) {
                SellerActionButton(
                    text = if (isActionLoading) "Обработка..." else "Перевести в сборку",
                    enabled = !isActionLoading,
                    onClick = onToAssemblingClick
                )
            }

            if (order.canToReady) {
                SellerActionButton(
                    text = if (isActionLoading) "Обработка..." else "Отметить готовым",
                    enabled = !isActionLoading,
                    highlighted = true,
                    onClick = onToReadyClick
                )
            }

            if (order.canIssue) {
                OutlinedTextField(
                    value = pickupCodeInput,
                    onValueChange = onPickupCodeChange,
                    label = {
                        Text("Код со слов покупателя")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isActionLoading,
                    shape = RoundedCornerShape(16.dp)
                )

                SellerActionButton(
                    text = if (isActionLoading) "Обработка..." else "Выдать заказ",
                    enabled = !isActionLoading && pickupCodeInput.isNotBlank(),
                    highlighted = true,
                    onClick = onIssueClick
                )
            }

            if (order.canCancel) {
                SellerActionButton(
                    text = if (isActionLoading) "Обработка..." else "Отменить заказ",
                    enabled = !isActionLoading,
                    danger = true,
                    onClick = onCancelClick
                )
            }

            if (!order.canToAssembling && !order.canToReady && !order.canIssue && !order.canCancel) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = VkusSuccessSoft,
                    border = BorderStroke(1.dp, VkusSuccess.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "Для этого заказа сейчас нет доступных действий.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = VkusSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SellerActionButton(
    text: String,
    enabled: Boolean,
    highlighted: Boolean = false,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = when {
        danger -> VkusDanger
        highlighted -> VkusOrange
        else -> VkusBlue
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = VkusSurface,
            disabledContainerColor = VkusSurfaceSoft,
            disabledContentColor = VkusTextMuted
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SellerInfoLine(
    title: String,
    value: String,
    accent: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = VkusTextMuted
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = if (accent) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (accent) VkusOrangeDark else VkusBlueDark,
            fontWeight = FontWeight.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SellerStatusChip(
    text: String,
    status: String?
) {
    val normalized = status.orEmpty().lowercase()

    val isGood = normalized in listOf("issued", "ready")
    val isBad = normalized in listOf("cancelled")

    val background = when {
        isBad -> VkusDangerSoft
        isGood -> VkusSuccessSoft
        else -> VkusOrangeSoft
    }

    val textColor = when {
        isBad -> VkusDanger
        isGood -> VkusSuccess
        else -> VkusOrangeDark
    }

    val borderColor = when {
        isBad -> VkusDanger.copy(alpha = 0.25f)
        isGood -> VkusSuccess.copy(alpha = 0.25f)
        else -> VkusOrange.copy(alpha = 0.35f)
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SellerSmallChip(
    text: String
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = VkusSurfaceSoft,
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = VkusTextMuted,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SellerOrderLoadingState(
    text: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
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
                    text = text,
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SellerOrderMessageState(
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
private fun SellerOrdersEmptyState() {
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
                    text = "📦",
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Заказов пока нет",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Когда покупатели оформят заказы, они появятся в рабочей очереди продавца.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusTextMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private enum class SellerBottomTab {
    HOME,
    ORDERS,
    STOCKS
}

@Composable
private fun SellerBottomBar(
    selected: SellerBottomTab,
    onHomeClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onStocksClick: () -> Unit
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
            SellerFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                selected = selected == SellerBottomTab.HOME,
                onClick = onHomeClick
            )

            SellerFooterItem(
                title = "Заказы",
                icon = "📦",
                modifier = Modifier.weight(1f),
                selected = selected == SellerBottomTab.ORDERS,
                onClick = onOrdersClick
            )

            SellerFooterItem(
                title = "Склад",
                icon = "📊",
                modifier = Modifier.weight(1f),
                selected = selected == SellerBottomTab.STOCKS,
                onClick = onStocksClick
            )
        }
    }
}

@Composable
private fun SellerFooterItem(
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

private fun sellerStatusLabel(status: String?): String {
    return when (status.orEmpty().lowercase()) {
        "created" -> "Создан"
        "accepted" -> "Принят"
        "assembling" -> "Собирается"
        "ready" -> "Готов"
        "issued" -> "Выдан"
        "cancelled" -> "Отменён"
        else -> status ?: "-"
    }
}

private fun sellerPaymentLabel(status: String?): String {
    return when (status.orEmpty().lowercase()) {
        "pending" -> "Ожидает оплаты"
        "succeeded" -> "Оплачено"
        "failed" -> "Ошибка оплаты"
        "cancelled" -> "Отменено"
        else -> status ?: "-"
    }
}

private fun formatSellerPrice(value: Double?): String {
    val safeValue = value ?: 0.0

    return if (safeValue == safeValue.toLong().toDouble()) {
        "${safeValue.toLong()} ₽"
    } else {
        String.format("%.2f ₽", safeValue)
    }
}