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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.example.vkusmobile.ui.theme.VkusSurface
import com.example.vkusmobile.ui.theme.VkusSurfaceSoft
import com.example.vkusmobile.ui.theme.VkusTextMuted

@Composable
fun MonthlyDiscountScreen(
    categories: List<MobileMonthlyDiscountCategoryDto>,
    isLoading: Boolean,
    isSaving: Boolean,
    errorText: String?,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSaveClick: (Long) -> Unit,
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
            MonthlyTopBar(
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
                        MonthlyLoadingState()
                    }

                    errorText != null -> {
                        MonthlyMessageState(
                            title = "Ошибка загрузки скидки месяца",
                            message = errorText,
                            isError = true
                        )
                    }

                    categories.isEmpty() -> {
                        MonthlyEmptyState(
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
                                MonthlyHeroCard(
                                    count = categories.size,
                                    selectedCategory = categories.firstOrNull { it.selected }
                                )
                            }

                            item {
                                MonthlyInfoCard()
                            }

                            items(
                                items = categories,
                                key = { it.offerItemId }
                            ) { category ->
                                MonthlyCategoryCard(
                                    category = category,
                                    isSaving = isSaving,
                                    onSaveClick = { onSaveClick(category.offerItemId) }
                                )
                            }
                        }
                    }
                }
            }

            MonthlyBottomBar(
                selected = null,
                onHomeClick = onBackClick,
                onMenuClick = onOpenMenuClick,
                onCombosClick = onOpenCombosClick,
                onCartClick = onOpenCartClick,
                onOrdersClick = onOpenOrdersClick
            )
        }
    }
}

@Composable
private fun MonthlyTopBar(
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
            MonthlyCircleAction(
                text = "←",
                filled = true,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Скидка месяца",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Выберите категорию для персональной скидки",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            MonthlyCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            MonthlyCircleAction(
                text = "🛒",
                highlighted = true,
                onClick = onOpenCartClick
            )
        }
    }
}

@Composable
private fun MonthlyCircleAction(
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
private fun MonthlyHeroCard(
    count: Int,
    selectedCategory: MobileMonthlyDiscountCategoryDto?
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
                    text = "Доступных категорий: $count",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Персональная скидка",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = if (selectedCategory != null) {
                    "Сейчас выбрана категория: ${selectedCategory.categoryName}"
                } else {
                    "Выберите категорию товаров, на которую будет действовать скидка в этом месяце."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MonthlyInfoCard() {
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Как это работает",
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Вы выбираете одну категорию, и товары из неё будут отображаться в меню с персональной скидкой месяца.",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MonthlyCategoryCard(
    category: MobileMonthlyDiscountCategoryDto,
    isSaving: Boolean,
    onSaveClick: () -> Unit
) {
    val selected = category.selected
    val percentText = category.percent?.let {
        if (it == it.toLong().toDouble()) {
            "-${it.toLong()}%"
        } else {
            "-$it%"
        }
    } ?: "Скидка"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) VkusOrangeSoft else VkusSurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) VkusOrange.copy(alpha = 0.45f) else VkusBorder
        ),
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
                        .size(62.dp)
                        .background(
                            if (selected) VkusSurface else VkusOrangeSoft,
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = percentText,
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusOrangeDark,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = category.categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) VkusOrangeDark else VkusBlueDark,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (selected) {
                            "Эта категория уже выбрана для скидки месяца."
                        } else {
                            "Нажмите кнопку ниже, чтобы выбрать эту категорию."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                RadioButton(
                    selected = selected,
                    onClick = onSaveClick,
                    enabled = !isSaving,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = VkusOrange,
                        unselectedColor = VkusTextMuted
                    )
                )
            }

            HorizontalDivider(
                color = if (selected) {
                    VkusOrange.copy(alpha = 0.25f)
                } else {
                    VkusBorder
                }
            )

            Button(
                onClick = onSaveClick,
                enabled = !isSaving && !selected,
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
                    text = when {
                        isSaving -> "Сохраняем..."
                        selected -> "Уже выбрано"
                        else -> "Выбрать категорию"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MonthlyLoadingState() {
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
                    text = "Загружаем скидку месяца...",
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun MonthlyMessageState(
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
private fun MonthlyEmptyState(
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
                    text = "🏷",
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Скидка месяца недоступна",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Сейчас нет доступных категорий для выбора. Можно перейти в меню или посмотреть комбо-наборы.",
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

private enum class MonthlyBottomTab {
    HOME,
    MENU,
    COMBOS,
    CART,
    ORDERS
}

@Composable
private fun MonthlyBottomBar(
    selected: MonthlyBottomTab?,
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
            MonthlyFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                selected = selected == MonthlyBottomTab.HOME,
                onClick = onHomeClick
            )

            MonthlyFooterItem(
                title = "Меню",
                icon = "🍽",
                modifier = Modifier.weight(1f),
                selected = selected == MonthlyBottomTab.MENU,
                onClick = onMenuClick
            )

            MonthlyFooterItem(
                title = "Комбо",
                icon = "🥪",
                modifier = Modifier.weight(1f),
                selected = selected == MonthlyBottomTab.COMBOS,
                onClick = onCombosClick
            )

            MonthlyFooterItem(
                title = "Корзина",
                icon = "🛒",
                modifier = Modifier.weight(1f),
                selected = selected == MonthlyBottomTab.CART,
                onClick = onCartClick
            )

            MonthlyFooterItem(
                title = "Заказы",
                icon = "🧾",
                modifier = Modifier.weight(1f),
                selected = selected == MonthlyBottomTab.ORDERS,
                onClick = onOrdersClick
            )
        }
    }
}

@Composable
private fun MonthlyFooterItem(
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