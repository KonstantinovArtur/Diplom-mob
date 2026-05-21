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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.vkusmobile.ui.theme.VkusText
import com.example.vkusmobile.ui.theme.VkusTextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val MOSCOW_TZ_ID = "Europe/Moscow"
private const val UTC_TZ_ID = "UTC"

private fun parser(pattern: String, timeZoneId: String): SimpleDateFormat {
    return SimpleDateFormat(pattern, Locale.getDefault()).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone(timeZoneId)
    }
}

private fun formatter(pattern: String, timeZoneId: String): SimpleDateFormat {
    return SimpleDateFormat(pattern, Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone(timeZoneId)
    }
}

private fun formatToMoscowTime(value: String?): String {
    if (value.isNullOrBlank()) return "-"

    val output = formatter("dd.MM.yyyy HH:mm", MOSCOW_TZ_ID)

    val parsers = listOf(
        parser("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", UTC_TZ_ID),
        parser("yyyy-MM-dd'T'HH:mm:ssXXX", UTC_TZ_ID),
        parser("yyyy-MM-dd HH:mm:ss", UTC_TZ_ID),
        parser("yyyy-MM-dd'T'HH:mm:ss", UTC_TZ_ID),
        parser("yyyy-MM-dd'T'HH:mm:ss.SSS", UTC_TZ_ID)
    )

    for (p in parsers) {
        try {
            val parsed: Date = p.parse(value) ?: continue
            return output.format(parsed)
        } catch (_: Exception) {
        }
    }

    return value
}

@Composable
fun OrdersScreen(
    orders: List<MobileOrderSummaryDto>,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenOrderClick: (Long) -> Unit,
    onOpenReceiptClick: (Long) -> Unit,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenCartClick: () -> Unit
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
            OrderTopBar(
                title = "Мои заказы",
                subtitle = "Следите за статусом и открывайте чеки",
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenCartClick = onOpenCartClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        OrderLoadingState("Загружаем заказы...")
                    }

                    errorText != null -> {
                        OrderMessageState(
                            title = "Ошибка загрузки заказов",
                            message = errorText,
                            isError = true
                        )
                    }

                    orders.isEmpty() -> {
                        OrdersEmptyState(
                            onOpenMenuClick = onOpenMenuClick,
                            onOpenCombosClick = onOpenCombosClick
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
                                OrdersHeroCard(
                                    ordersCount = orders.size
                                )
                            }

                            items(
                                items = orders,
                                key = { it.orderId }
                            ) { order ->
                                OrderSummaryCard(
                                    order = order,
                                    onOpenOrderClick = { onOpenOrderClick(order.orderId) },
                                    onOpenReceiptClick = { onOpenReceiptClick(order.orderId) }
                                )
                            }
                        }
                    }
                }
            }

            OrderBottomBar(
                selected = OrderBottomTab.ORDERS,
                onHomeClick = onBackClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = onOpenCombosClick,
                onCartClick = onOpenCartClick,
                onOrdersClick = {}
            )
        }
    }
}

@Composable
fun OrderDetailScreen(
    order: MobileOrderDetailResponse?,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenReceiptClick: (Long) -> Unit,
    onHomeClick: () -> Unit,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenCartClick: () -> Unit,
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
            OrderTopBar(
                title = order?.let { "Заказ №${it.orderId}" } ?: "Заказ",
                subtitle = "Подробная информация о заказе",
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenCartClick = onOpenCartClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        OrderLoadingState("Загружаем заказ...")
                    }

                    errorText != null -> {
                        OrderMessageState(
                            title = "Ошибка загрузки заказа",
                            message = errorText,
                            isError = true
                        )
                    }

                    order == null -> {
                        OrderMessageState(
                            title = "Заказ не найден",
                            message = "Попробуйте вернуться к списку заказов и открыть его ещё раз."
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
                                OrderDetailHeroCard(order = order)
                            }

                            item {
                                PickupCodeCard(order = order)
                            }

                            if (order.items.isNotEmpty()) {
                                item {
                                    OrderSectionTitle(
                                        title = "Товары",
                                        subtitle = "Позиции из меню"
                                    )
                                }

                                items(
                                    items = order.items,
                                    key = { it.orderItemId }
                                ) { item ->
                                    OrderProductLineCard(item = item)
                                }
                            }

                            if (order.combos.isNotEmpty()) {
                                item {
                                    OrderSectionTitle(
                                        title = "Комбо-наборы",
                                        subtitle = "Собранные наборы в заказе"
                                    )
                                }

                                items(
                                    items = order.combos,
                                    key = { it.orderComboId }
                                ) { combo ->
                                    OrderComboLineCard(combo = combo)
                                }
                            }

                            item {
                                OrderTotalCard(
                                    totalAmount = order.totalAmount,
                                    discountAmount = order.discountAmount,
                                    finalAmount = order.finalAmount,
                                    paymentStatus = order.paymentStatus,
                                    orderId = order.orderId,
                                    onOpenReceiptClick = onOpenReceiptClick
                                )
                            }
                        }
                    }
                }
            }

            OrderBottomBar(
                selected = OrderBottomTab.ORDERS,
                onHomeClick = onHomeClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = onOpenCombosClick,
                onCartClick = onOpenCartClick,
                onOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
fun OrderReceiptScreen(
    receipt: MobileOrderReceiptResponse?,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onHomeClick: () -> Unit,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenCartClick: () -> Unit,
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
            OrderTopBar(
                title = "Электронный чек",
                subtitle = receipt?.receiptNumber ?: "Информация об оплате",
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenCartClick = onOpenCartClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        OrderLoadingState("Загружаем чек...")
                    }

                    errorText != null -> {
                        OrderMessageState(
                            title = "Ошибка загрузки чека",
                            message = errorText,
                            isError = true
                        )
                    }

                    receipt == null -> {
                        OrderMessageState(
                            title = "Чек не найден",
                            message = "Чек станет доступен после успешной оплаты заказа."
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
                                ReceiptHeroCard(receipt = receipt)
                            }

                            item {
                                ReceiptBuyerCard(receipt = receipt)
                            }

                            if (receipt.items.isNotEmpty()) {
                                item {
                                    OrderSectionTitle(
                                        title = "Товары",
                                        subtitle = "Позиции в чеке"
                                    )
                                }

                                items(receipt.items) { item ->
                                    ReceiptProductLineCard(item = item)
                                }
                            }

                            if (receipt.combos.isNotEmpty()) {
                                item {
                                    OrderSectionTitle(
                                        title = "Комбо",
                                        subtitle = "Комбо-наборы в чеке"
                                    )
                                }

                                items(receipt.combos) { combo ->
                                    ReceiptComboLineCard(combo = combo)
                                }
                            }

                            item {
                                ReceiptTotalCard(receipt = receipt)
                            }
                        }
                    }
                }
            }

            OrderBottomBar(
                selected = OrderBottomTab.ORDERS,
                onHomeClick = onHomeClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = onOpenCombosClick,
                onCartClick = onOpenCartClick,
                onOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
private fun OrderTopBar(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenCartClick: () -> Unit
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
            OrderCircleAction(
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

            OrderCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            OrderCircleAction(
                text = "🛒",
                highlighted = true,
                onClick = onOpenCartClick
            )
        }
    }
}

@Composable
private fun OrderCircleAction(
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
private fun OrdersHeroCard(
    ordersCount: Int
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
                    text = "Всего заказов: $ordersCount",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "История заказов",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Здесь отображаются оформленные заказы, их статусы, суммы и чеки.",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: MobileOrderSummaryDto,
    onOpenOrderClick: () -> Unit,
    onOpenReceiptClick: () -> Unit
) {
    val isPaid = order.paymentStatus.equals("succeeded", ignoreCase = true)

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
                        text = "🧾",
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
                        text = "Создан: ${formatToMoscowTime(order.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted
                    )

                    Text(
                        text = "Сумма: ${formatOrderPrice(order.finalAmount)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusOrangeDark,
                        fontWeight = FontWeight.Black
                    )
                }

                StatusChip(
                    text = statusLabel(order.status),
                    status = order.status
                )
            }

            HorizontalDivider(color = VkusBorder)

            InfoLine(
                title = "Оплата",
                value = paymentLabel(order.paymentStatus)
            )

            if (!order.pickupCode.isNullOrBlank()) {
                InfoLine(
                    title = "Код получения",
                    value = order.pickupCode
                )
            }

            if (!order.pickupCodeExpiresAt.isNullOrBlank()) {
                InfoLine(
                    title = "Код действует до",
                    value = formatToMoscowTime(order.pickupCodeExpiresAt)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenOrderClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VkusBlue,
                        contentColor = VkusSurface
                    )
                ) {
                    Text(
                        text = "Открыть",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isPaid) {
                    Button(
                        onClick = onOpenReceiptClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VkusOrange,
                            contentColor = VkusSurface
                        )
                    ) {
                        Text(
                            text = "Чек",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderDetailHeroCard(
    order: MobileOrderDetailResponse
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
            StatusChip(
                text = statusLabel(order.status),
                status = order.status
            )

            Text(
                text = "Заказ №${order.orderId}",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Создан: ${formatToMoscowTime(order.createdAt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            InfoLine(
                title = "Оплата",
                value = paymentLabel(order.paymentStatus)
            )


        }
    }
}

@Composable
private fun PickupCodeCard(
    order: MobileOrderDetailResponse
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!order.pickupCode.isNullOrBlank()) VkusOrangeSoft else VkusSurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (!order.pickupCode.isNullOrBlank()) VkusOrange.copy(alpha = 0.35f) else VkusBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Код получения",
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = order.pickupCode ?: "-",
                style = MaterialTheme.typography.titleLarge,
                color = VkusOrangeDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Действует до: ${formatToMoscowTime(order.pickupCodeExpiresAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted
            )
        }
    }
}

@Composable
private fun OrderSectionTitle(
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
private fun OrderProductLineCard(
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

            InfoLine("Количество", item.qty.toString())
            InfoLine("Цена", formatOrderPrice(item.unitPrice))
            InfoLine("Скидка", formatOrderPrice(item.discountAmount))
            InfoLine("Сумма", formatOrderPrice(item.finalLineAmount), accent = true)
        }
    }
}

@Composable
private fun OrderComboLineCard(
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

            InfoLine("Цена комбо", formatOrderPrice(combo.comboPriceSnapshot), accent = true)

            HorizontalDivider(color = VkusBorder)

            combo.items.forEach { item ->
                val extra = if ((item.extraPrice ?: 0.0) > 0.0) {
                    " · +${formatOrderPrice(item.extraPrice)}"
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
private fun OrderTotalCard(
    totalAmount: Double?,
    discountAmount: Double?,
    finalAmount: Double?,
    paymentStatus: String?,
    orderId: Long,
    onOpenReceiptClick: (Long) -> Unit
) {
    val isPaid = paymentStatus.equals("succeeded", ignoreCase = true)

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

            InfoLine("Сумма без скидок", formatOrderPrice(totalAmount))
            InfoLine("Скидка", formatOrderPrice(discountAmount))
            InfoLine("К оплате", formatOrderPrice(finalAmount), accent = true)

            if (isPaid) {
                Button(
                    onClick = { onOpenReceiptClick(orderId) },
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
                        text = "Открыть чек",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "Чек станет доступен после успешной оплаты.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusTextMuted
                )
            }
        }
    }
}

@Composable
private fun ReceiptHeroCard(
    receipt: MobileOrderReceiptResponse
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
                color = VkusSuccessSoft,
                border = BorderStroke(1.dp, VkusSuccess.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "Оплачено",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusSuccess,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Чек ${receipt.receiptNumber}",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Заказ №${receipt.orderId}",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            InfoLine("Оформлен", formatToMoscowTime(receipt.createdAt))
            InfoLine("Оплачен", formatToMoscowTime(receipt.paidAt))
            InfoLine("Статус оплаты", paymentLabel(receipt.paymentStatus))

        }
    }
}

@Composable
private fun ReceiptBuyerCard(
    receipt: MobileOrderReceiptResponse
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Информация",
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            InfoLine("Покупатель", receipt.buyerName ?: "-")
            InfoLine("Email", receipt.buyerEmail ?: "-")
            InfoLine("Буфет", receipt.buffetName ?: "-")
            InfoLine("Код получения", receipt.pickupCode ?: "-")
        }
    }
}

@Composable
private fun ReceiptProductLineCard(
    item: MobileOrderReceiptItemDto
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
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            InfoLine("Количество", item.qty.toString())
            InfoLine("Цена", formatOrderPrice(item.unitPrice))
            InfoLine("Скидка", formatOrderPrice(item.discountAmount))
            InfoLine("Сумма", formatOrderPrice(item.finalAmount), accent = true)
        }
    }
}

@Composable
private fun ReceiptComboLineCard(
    combo: MobileOrderReceiptComboDto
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
            Text(
                text = combo.comboName,
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            InfoLine("Количество", combo.qty.toString())
            InfoLine("Цена комбо", formatOrderPrice(combo.comboPriceSnapshot), accent = true)

            HorizontalDivider(color = VkusBorder)

            combo.items.forEach { item ->
                val extra = if ((item.extraPriceSnapshot ?: 0.0) > 0.0) {
                    " · +${formatOrderPrice(item.extraPriceSnapshot)}"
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
private fun ReceiptTotalCard(
    receipt: MobileOrderReceiptResponse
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
                text = "Итог по чеку",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            InfoLine("Сумма без скидок", formatOrderPrice(receipt.totalAmount))
            InfoLine("Скидка", formatOrderPrice(receipt.discountAmount))
            InfoLine("Итого", formatOrderPrice(receipt.finalAmount), accent = true)
        }
    }
}

@Composable
private fun InfoLine(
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
private fun StatusChip(
    text: String,
    status: String?
) {
    val normalized = status.orEmpty().lowercase()

    val isGood = normalized in listOf("issued", "ready", "succeeded")
    val isBad = normalized in listOf("cancelled", "failed")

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
private fun OrderLoadingState(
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
private fun OrderMessageState(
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
private fun OrdersEmptyState(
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
                    text = "🧾",
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Заказов пока нет",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Откройте меню или комбо-наборы, чтобы оформить первый заказ.",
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

private enum class OrderBottomTab {
    HOME,
    MENU,
    COMBOS,
    CART,
    ORDERS
}

@Composable
private fun OrderBottomBar(
    selected: OrderBottomTab,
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
            OrderFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                selected = selected == OrderBottomTab.HOME,
                onClick = onHomeClick
            )

            OrderFooterItem(
                title = "Меню",
                icon = "🍽",
                modifier = Modifier.weight(1f),
                selected = selected == OrderBottomTab.MENU,
                onClick = onMenuClick
            )

            OrderFooterItem(
                title = "Комбо",
                icon = "🥪",
                modifier = Modifier.weight(1f),
                selected = selected == OrderBottomTab.COMBOS,
                onClick = onCombosClick
            )

            OrderFooterItem(
                title = "Корзина",
                icon = "🛒",
                modifier = Modifier.weight(1f),
                selected = selected == OrderBottomTab.CART,
                onClick = onCartClick
            )

            OrderFooterItem(
                title = "Заказы",
                icon = "🧾",
                modifier = Modifier.weight(1f),
                selected = selected == OrderBottomTab.ORDERS,
                onClick = onOrdersClick
            )
        }
    }
}

@Composable
private fun OrderFooterItem(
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

private fun statusLabel(status: String?): String {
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

private fun paymentLabel(status: String?): String {
    return when (status.orEmpty().lowercase()) {
        "pending" -> "Ожидает оплаты"
        "succeeded" -> "Оплачено"
        "failed" -> "Ошибка оплаты"
        "cancelled" -> "Отменено"
        else -> status ?: "-"
    }
}

private fun formatOrderPrice(value: Double?): String {
    val safeValue = value ?: 0.0

    return if (safeValue == safeValue.toLong().toDouble()) {
        "${safeValue.toLong()} ₽"
    } else {
        String.format("%.2f ₽", safeValue)
    }
}