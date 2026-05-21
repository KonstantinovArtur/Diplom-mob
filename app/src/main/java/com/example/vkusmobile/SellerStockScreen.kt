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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
fun SellerStockScreen(
    response: MobileSellerStocksResponse?,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenSellerOrdersClick: () -> Unit
) {
    var search by rememberSaveable {
        mutableStateOf("")
    }

    val allRows = response?.rows.orEmpty()

    val filteredRows = allRows
        .filter { row ->
            row.name.contains(search, ignoreCase = true) ||
                    row.productId.toString().contains(search)
        }
        .sortedWith(
            compareBy<MobileSellerStockRowDto> { it.available }
                .thenBy { it.qty > 0 }
                .thenBy { it.name.lowercase() }
        )
        .reversed()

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
            SellerStockTopBar(
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenSellerOrdersClick = onOpenSellerOrdersClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> {
                        SellerStockLoadingState()
                    }

                    errorText != null -> {
                        SellerStockMessageState(
                            title = "Ошибка загрузки остатков",
                            message = errorText,
                            isError = true
                        )
                    }

                    response == null -> {
                        SellerStockMessageState(
                            title = "Данные не загружены",
                            message = "Нажмите обновить, чтобы получить актуальные остатки."
                        )
                    }

                    else -> {
                        SellerStockContent(
                            response = response,
                            search = search,
                            onSearchChange = { search = it },
                            rows = filteredRows,
                            allRows = allRows
                        )
                    }
                }
            }

            SellerStockBottomBar(
                selected = SellerStockBottomTab.STOCKS,
                onHomeClick = onBackClick,
                onOrdersClick = onOpenSellerOrdersClick,
                onStocksClick = {}
            )
        }
    }
}

@Composable
private fun SellerStockContent(
    response: MobileSellerStocksResponse,
    search: String,
    onSearchChange: (String) -> Unit,
    rows: List<MobileSellerStockRowDto>,
    allRows: List<MobileSellerStockRowDto>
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
            SellerStockHeroCard(
                buffetName = response.buffetName,
                totalCount = allRows.size,
                availableCount = allRows.count { it.available && it.qty > 0 },
                unavailableCount = allRows.count { !it.available || it.qty <= 0 }
            )
        }

        item {
            SellerStockSearchCard(
                search = search,
                onSearchChange = onSearchChange,
                filteredCount = rows.size
            )
        }

        if (rows.isEmpty()) {
            item {
                SellerStockMessageCard(
                    title = "Товары не найдены",
                    message = "Попробуйте изменить поисковый запрос."
                )
            }
        } else {
            items(
                items = rows,
                key = { it.productId }
            ) { row ->
                SellerStockRowCard(row = row)
            }
        }
    }
}

@Composable
private fun SellerStockTopBar(
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenSellerOrdersClick: () -> Unit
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
            SellerStockCircleAction(
                text = "←",
                filled = true,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Остатки",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Контроль товаров на складе буфета",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            SellerStockCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            SellerStockCircleAction(
                text = "📦",
                highlighted = true,
                onClick = onOpenSellerOrdersClick
            )
        }
    }
}

@Composable
private fun SellerStockCircleAction(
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
private fun SellerStockHeroCard(
    buffetName: String,
    totalCount: Int,
    availableCount: Int,
    unavailableCount: Int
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
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = VkusOrangeSoft,
                border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.35f))
            ) {
                Text(
                    text = buffetName,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "Остатки товаров",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Просматривайте актуальное количество товаров, чтобы понимать, какие позиции доступны к продаже.",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SellerStockStatCard(
                    title = "Всего",
                    value = totalCount.toString(),
                    modifier = Modifier.weight(1f)
                )

                SellerStockStatCard(
                    title = "В наличии",
                    value = availableCount.toString(),
                    modifier = Modifier.weight(1f),
                    success = true
                )

                SellerStockStatCard(
                    title = "Нет",
                    value = unavailableCount.toString(),
                    modifier = Modifier.weight(1f),
                    danger = true
                )
            }
        }
    }
}

@Composable
private fun SellerStockStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    success: Boolean = false,
    danger: Boolean = false
) {
    val background = when {
        danger -> VkusDangerSoft
        success -> VkusSuccessSoft
        else -> VkusSurface
    }

    val valueColor = when {
        danger -> VkusDanger
        success -> VkusSuccess
        else -> VkusBlueDark
    }

    val borderColor = when {
        danger -> VkusDanger.copy(alpha = 0.20f)
        success -> VkusSuccess.copy(alpha = 0.20f)
        else -> VkusBorder
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SellerStockSearchCard(
    search: String,
    onSearchChange: (String) -> Unit,
    filteredCount: Int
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Поиск по остаткам",
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Найдено товаров: $filteredCount",
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted
            )

            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                label = {
                    Text("Название товара или ID")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun SellerStockRowCard(
    row: MobileSellerStockRowDto
) {
    val inStock = row.available && row.qty > 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        if (inStock) VkusSuccessSoft else VkusDangerSoft,
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (inStock) "✓" else "!",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (inStock) VkusSuccess else VkusDanger,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = row.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "ID товара: ${row.productId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SellerStockSmallChip(
                        text = "Цена: ${formatSellerStockPrice(row.basePrice)}"
                    )

                    SellerStockSmallChip(
                        text = if (inStock) "В наличии" else "Нет в наличии",
                        success = inStock,
                        danger = !inStock
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = row.qty.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (inStock) VkusSuccess else VkusDanger,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "шт.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SellerStockSmallChip(
    text: String,
    success: Boolean = false,
    danger: Boolean = false
) {
    val background = when {
        danger -> VkusDangerSoft
        success -> VkusSuccessSoft
        else -> VkusSurfaceSoft
    }

    val textColor = when {
        danger -> VkusDanger
        success -> VkusSuccess
        else -> VkusTextMuted
    }

    val borderColor = when {
        danger -> VkusDanger.copy(alpha = 0.20f)
        success -> VkusSuccess.copy(alpha = 0.20f)
        else -> VkusBorder
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SellerStockLoadingState() {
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
                    text = "Загружаем остатки...",
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SellerStockMessageState(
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
        SellerStockMessageCard(
            title = title,
            message = message,
            background = background,
            borderColor = border,
            titleColor = titleColor
        )
    }
}

@Composable
private fun SellerStockMessageCard(
    title: String,
    message: String,
    background: androidx.compose.ui.graphics.Color = VkusSurface,
    borderColor: androidx.compose.ui.graphics.Color = VkusBorder,
    titleColor: androidx.compose.ui.graphics.Color = VkusBlueDark
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        ),
        border = BorderStroke(1.dp, borderColor)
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

private enum class SellerStockBottomTab {
    HOME,
    ORDERS,
    STOCKS
}

@Composable
private fun SellerStockBottomBar(
    selected: SellerStockBottomTab,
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
            SellerStockFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                selected = selected == SellerStockBottomTab.HOME,
                onClick = onHomeClick
            )

            SellerStockFooterItem(
                title = "Заказы",
                icon = "📦",
                modifier = Modifier.weight(1f),
                selected = selected == SellerStockBottomTab.ORDERS,
                onClick = onOrdersClick
            )

            SellerStockFooterItem(
                title = "Склад",
                icon = "📊",
                modifier = Modifier.weight(1f),
                selected = selected == SellerStockBottomTab.STOCKS,
                onClick = onStocksClick
            )
        }
    }
}

@Composable
private fun SellerStockFooterItem(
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

private fun formatSellerStockPrice(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        "${value.toLong()} ₽"
    } else {
        String.format("%.2f ₽", value)
    }
}