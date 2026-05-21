package com.example.vkusmobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.vkusmobile.ui.theme.VkusText
import com.example.vkusmobile.ui.theme.VkusTextMuted

@Composable
fun ComboListScreen(
    combos: List<MobileComboSummaryDto>,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenComboClick: (Long) -> Unit,
    onOpenMenuClick: () -> Unit,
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
            ComboTopBar(
                title = "Комбо",
                subtitle = "Выберите готовый набор и настройте состав",
                onBackClick = onBackClick,
                onRefreshClick = onRefreshClick,
                onOpenCartClick = onOpenCartClick
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ComboHeroCard(
                        title = "Комбо-наборы",
                        subtitle = "Соберите набор из доступных товаров и добавьте его в корзину.",
                        countText = "Доступно: ${combos.size}"
                    )
                }

                when {
                    isLoading -> {
                        item {
                            ComboLoadingState("Загружаем комбо-наборы...")
                        }
                    }

                    errorText != null -> {
                        item {
                            ComboMessageCard(
                                title = "Ошибка загрузки комбо",
                                message = errorText,
                                isError = true
                            )
                        }
                    }

                    combos.isEmpty() -> {
                        item {
                            ComboMessageCard(
                                title = "Комбо пока нет",
                                message = "Когда администратор добавит комбо-наборы, они появятся на этой странице."
                            )
                        }
                    }

                    else -> {
                        items(
                            items = combos,
                            key = { it.id }
                        ) { combo ->
                            ComboSummaryCard(
                                combo = combo,
                                onOpenComboClick = { onOpenComboClick(combo.id) }
                            )
                        }
                    }
                }
            }

            ComboBottomBar(
                selected = ComboBottomTab.COMBOS,
                onHomeClick = onBackClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = {},
                onCartClick = onOpenCartClick,
                onOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
fun ComboDetailScreen(
    combo: MobileComboDetailResponse?,
    isLoading: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onAddToCartClick: (Int, List<MobileComboSelectionDto>) -> Unit,
    onHomeClick: () -> Unit,
    onOpenMenuClick: () -> Unit,
    onOpenCartClick: () -> Unit,
    onOpenOrdersClick: () -> Unit
) {
    val selected = remember(combo?.comboId) {
        mutableStateMapOf<Long, Long>()
    }

    var qty by remember(combo?.comboId) {
        mutableIntStateOf(1)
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
            ComboTopBar(
                title = "Выбор комбо",
                subtitle = combo?.name ?: "Настройте состав набора",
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
                        ComboLoadingState("Загружаем состав комбо...")
                    }

                    errorText != null -> {
                        ComboMessageCard(
                            title = "Ошибка загрузки комбо",
                            message = errorText,
                            isError = true
                        )
                    }

                    combo == null -> {
                        ComboMessageCard(
                            title = "Комбо не найдено",
                            message = "Попробуйте вернуться назад и открыть комбо ещё раз."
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
                                ComboDetailHeroCard(combo = combo)
                            }

                            item {
                                ComboQtyCard(
                                    qty = qty,
                                    onMinusClick = {
                                        if (qty > 1) {
                                            qty--
                                        }
                                    },
                                    onPlusClick = {
                                        qty++
                                    }
                                )
                            }

                            items(
                                items = combo.slots,
                                key = { it.slotId }
                            ) { slot ->
                                ComboSlotCard(
                                    slot = slot,
                                    selectedProductId = selected[slot.slotId],
                                    onSelectOption = { productId ->
                                        selected[slot.slotId] = productId
                                    }
                                )
                            }

                            item {
                                val allSelected = combo.slots.all { slot ->
                                    selected[slot.slotId] != null
                                }

                                AddComboCard(
                                    allSelected = allSelected,
                                    selectedCount = combo.slots.count { slot -> selected[slot.slotId] != null },
                                    totalCount = combo.slots.size,
                                    onAddClick = {
                                        val selections = combo.slots.mapNotNull { slot ->
                                            selected[slot.slotId]?.let { productId ->
                                                MobileComboSelectionDto(
                                                    slotId = slot.slotId,
                                                    productId = productId
                                                )
                                            }
                                        }

                                        onAddToCartClick(qty, selections)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            ComboBottomBar(
                selected = ComboBottomTab.COMBOS,
                onHomeClick = onHomeClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = onBackClick,
                onCartClick = onOpenCartClick,
                onOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
private fun ComboTopBar(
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
            ComboCircleAction(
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

            ComboCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            ComboCircleAction(
                text = "🛒",
                highlighted = true,
                onClick = onOpenCartClick
            )
        }
    }
}

@Composable
private fun ComboCircleAction(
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
private fun ComboHeroCard(
    title: String,
    subtitle: String,
    countText: String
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
                    text = countText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ComboSummaryCard(
    combo: MobileComboSummaryDto,
    onOpenComboClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(174.dp),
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
            if (!combo.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ApiClient.absoluteUrl(combo.imageUrl),
                    contentDescription = combo.name,
                    modifier = Modifier
                        .width(116.dp)
                        .fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .fillMaxHeight()
                        .background(VkusSurfaceSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🥪",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = combo.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Комбо-набор с выбором товаров",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(34.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = formatComboPrice(combo.basePrice),
                            style = MaterialTheme.typography.titleMedium,
                            color = VkusOrangeDark,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )

                        Text(
                            text = "Базовая цена",
                            style = MaterialTheme.typography.bodySmall,
                            color = VkusTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onOpenComboClick,
                        modifier = Modifier
                            .width(108.dp)
                            .height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VkusBlue,
                            contentColor = VkusSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Выбрать",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComboDetailHeroCard(
    combo: MobileComboDetailResponse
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
        Column {
            if (!combo.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ApiClient.absoluteUrl(combo.imageUrl),
                    contentDescription = combo.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    VkusBlue.copy(alpha = 0.08f),
                                    VkusOrange.copy(alpha = 0.10f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🥪",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = combo.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Выберите товары в каждом блоке, чтобы собрать комбо-набор.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VkusTextMuted,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComboChip("Цена: ${formatComboPrice(combo.basePrice)}", selected = true)
                    ComboChip("Блоков: ${combo.slots.size}")
                }
            }
        }
    }
}

@Composable
private fun ComboQtyCard(
    qty: Int,
    onMinusClick: () -> Unit,
    onPlusClick: () -> Unit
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Количество",
                    style = MaterialTheme.typography.titleMedium,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Сколько одинаковых комбо добавить",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted
                )
            }

            QtyButton(
                text = "−",
                enabled = qty > 1,
                onClick = onMinusClick
            )

            Text(
                text = qty.toString(),
                modifier = Modifier.padding(horizontal = 14.dp),
                style = MaterialTheme.typography.titleLarge,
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
}

@Composable
private fun QtyButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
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
private fun ComboSlotCard(
    slot: MobileComboSlotDto,
    selectedProductId: Long?,
    onSelectOption: (Long) -> Unit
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = slot.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Выберите товар для этого блока",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted
                    )
                }

                ComboChip(
                    text = if (selectedProductId != null) "Выбрано" else "Нужно выбрать",
                    selected = selectedProductId != null
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                slot.options.forEach { option ->
                    ComboOptionCard(
                        option = option,
                        selected = selectedProductId == option.productId,
                        onClick = { onSelectOption(option.productId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ComboOptionCard(
    option: MobileComboSlotOptionDto,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) VkusOrangeSoft else VkusSurfaceSoft
    val borderColor = if (selected) VkusOrange.copy(alpha = 0.45f) else VkusBorder

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!option.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ApiClient.absoluteUrl(option.imageUrl),
                    contentDescription = option.name,
                    modifier = Modifier
                        .size(76.dp)
                        .background(VkusSurface, RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(VkusSurface, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🍽",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = option.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) VkusOrangeDark else VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (option.extraPrice != null && option.extraPrice > 0.0) {
                    Text(
                        text = "Доплата: +${formatComboPrice(option.extraPrice)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusOrangeDark,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = "Без доплаты",
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = VkusOrange,
                    unselectedColor = VkusTextMuted
                )
            )
        }
    }
}

@Composable
private fun AddComboCard(
    allSelected: Boolean,
    selectedCount: Int,
    totalCount: Int,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allSelected) VkusOrangeSoft else VkusSurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (allSelected) VkusOrange.copy(alpha = 0.40f) else VkusBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (allSelected) {
                    "Комбо готово к добавлению"
                } else {
                    "Выберите товары во всех блоках"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (allSelected) VkusOrangeDark else VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Выбрано блоков: $selectedCount из $totalCount",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted
            )

            Button(
                onClick = onAddClick,
                enabled = allSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VkusBlue,
                    contentColor = VkusSurface,
                    disabledContainerColor = VkusSurfaceSoft,
                    disabledContentColor = VkusTextMuted
                )
            ) {
                Text(
                    text = "Добавить комбо в корзину",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ComboLoadingState(
    text: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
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
private fun ComboMessageCard(
    title: String,
    message: String,
    isError: Boolean = false
) {
    val background = if (isError) VkusDangerSoft else VkusSurface
    val border = if (isError) VkusDanger.copy(alpha = 0.25f) else VkusBorder
    val titleColor = if (isError) VkusDanger else VkusBlueDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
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

@Composable
private fun ComboChip(
    text: String,
    selected: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) VkusOrangeSoft else VkusSurfaceSoft,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) VkusOrange.copy(alpha = 0.35f) else VkusBorder
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) VkusOrangeDark else VkusTextMuted,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private enum class ComboBottomTab {
    HOME,
    MENU,
    COMBOS,
    CART,
    ORDERS
}

@Composable
private fun ComboBottomBar(
    selected: ComboBottomTab,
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
            ComboFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                selected = selected == ComboBottomTab.HOME,
                onClick = onHomeClick
            )

            ComboFooterItem(
                title = "Меню",
                icon = "🍽",
                modifier = Modifier.weight(1f),
                selected = selected == ComboBottomTab.MENU,
                onClick = onMenuClick
            )

            ComboFooterItem(
                title = "Комбо",
                icon = "🥪",
                modifier = Modifier.weight(1f),
                selected = selected == ComboBottomTab.COMBOS,
                onClick = onCombosClick
            )

            ComboFooterItem(
                title = "Корзина",
                icon = "🛒",
                modifier = Modifier.weight(1f),
                selected = selected == ComboBottomTab.CART,
                onClick = onCartClick
            )

            ComboFooterItem(
                title = "Заказы",
                icon = "🧾",
                modifier = Modifier.weight(1f),
                selected = selected == ComboBottomTab.ORDERS,
                onClick = onOrdersClick
            )
        }
    }
}

@Composable
private fun ComboFooterItem(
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

private fun formatComboPrice(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        "${value.toLong()} ₽"
    } else {
        String.format("%.2f ₽", value)
    }
}