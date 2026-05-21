package com.example.vkusmobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MenuScreen(
    search: String,
    selectedCategoryId: Long?,
    categories: List<MobileMenuCategoryDto>,
    items: List<MobileMenuItemDto>,
    isLoading: Boolean,
    errorText: String?,
    recommendedItems: List<MobileRecommendedProductDto>,
    showRecommendations: Boolean,
    addingRecommendedProductId: Long?,
    onSearchChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onRefreshClick: () -> Unit,
    onAddToCartClick: (MobileMenuItemDto) -> Unit,
    onAddRecommendedClick: (Long) -> Unit,
    onDismissRecommendations: () -> Unit,
    onOpenCartClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenOrdersClick: () -> Unit,
    onBackClick: () -> Unit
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
            MenuTopBar(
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
                    MenuSearchCard(
                        search = search,
                        selectedCategoryId = selectedCategoryId,
                        categories = categories,
                        itemsCount = items.size,
                        onSearchChange = onSearchChange,
                        onSearchClick = onSearchClick,
                        onSelectCategory = onSelectCategory
                    )
                }

                when {
                    isLoading -> {
                        item {
                            MenuLoadingState()
                        }
                    }

                    errorText != null -> {
                        item {
                            MenuMessageCard(
                                title = "Ошибка загрузки меню",
                                message = errorText,
                                isError = true
                            )
                        }
                    }

                    items.isEmpty() -> {
                        item {
                            MenuMessageCard(
                                title = "Ничего не найдено",
                                message = "Попробуйте изменить поиск или выбрать другую категорию."
                            )
                        }
                    }

                    else -> {
                        items(
                            items = items,
                            key = { it.productId }
                        ) { item ->
                            MenuItemCard(
                                item = item,
                                onAddToCartClick = { onAddToCartClick(item) }
                            )
                        }
                    }
                }
            }

            MenuBottomBar(
                onHomeClick = onBackClick,
                onMenuClick = {},
                onCombosClick = onOpenCombosClick,
                onCartClick = onOpenCartClick,
                onOrdersClick = onOpenOrdersClick
            )
        }

        if (showRecommendations) {
            ModalBottomSheet(
                onDismissRequest = onDismissRecommendations
            ) {
                RecommendationSheetContent(
                    items = recommendedItems,
                    addingRecommendedProductId = addingRecommendedProductId,
                    onClose = onDismissRecommendations,
                    onAddRecommended = onAddRecommendedClick
                )
            }
        }
    }
}

@Composable
private fun MenuTopBar(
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
            MenuCircleAction(
                text = "←",
                filled = true,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Меню",
                    style = MaterialTheme.typography.titleLarge,
                    color = VkusBlueDark,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Выберите товары и добавьте их в корзину",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            MenuCircleAction(
                text = "↻",
                onClick = onRefreshClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            MenuCircleAction(
                text = "🛒",
                highlighted = true,
                onClick = onOpenCartClick
            )
        }
    }
}

@Composable
private fun MenuCircleAction(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuSearchCard(
    search: String,
    selectedCategoryId: Long?,
    categories: List<MobileMenuCategoryDto>,
    itemsCount: Int,
    onSearchChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSelectCategory: (Long?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Каталог товаров",
                style = MaterialTheme.typography.titleLarge,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Найдено товаров: $itemsCount",
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = {
                        Text("Поиск")
                    },
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = onSearchClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VkusBlue,
                        contentColor = VkusSurface
                    )
                ) {
                    Text("Найти")
                }
            }

            HorizontalDivider(color = VkusBorder)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip(
                    text = "Все",
                    selected = selectedCategoryId == null,
                    onClick = { onSelectCategory(null) }
                )

                categories.forEach { category ->
                    CategoryChip(
                        text = category.name,
                        selected = selectedCategoryId == category.id,
                        onClick = { onSelectCategory(category.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) VkusOrangeSoft else VkusSurfaceSoft,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) VkusOrange.copy(alpha = 0.40f) else VkusBorder
        )
    ) {
        Text(
            text = if (selected) "$text ✓" else text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) VkusOrangeDark else VkusBlueDark,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuItemCard(
    item: MobileMenuItemDto,
    onAddToCartClick: () -> Unit
) {
    val hasDiscount = item.basePrice > item.finalPrice
    val isAvailable = item.available && item.stockQty > 0

    val chips = listOfNotNull(
        item.promoText,
        item.monthlyText,
        item.batchText
    ).filter { it.isNotBlank() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(224.dp),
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
            if (item.hasImage && !item.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ApiClient.absoluteUrl(item.imageUrl),
                    contentDescription = item.name,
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
                        text = "🍽",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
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
                    text = item.description?.takeIf { it.isNotBlank() }
                        ?: "Описание товара отсутствует",
                    style = MaterialTheme.typography.bodySmall,
                    color = VkusTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(34.dp)
                )

                item.categoryName?.takeIf { it.isNotBlank() }?.let {
                    MenuInfoChip(text = it)
                }

                if (chips.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        chips.take(2).forEach { chip ->
                            MenuPromoChip(text = chip)
                        }

                        if (chips.size > 2) {
                            MenuPromoChip(text = "+${chips.size - 2}")
                        }
                    }
                }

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
                            text = formatMenuPrice(item.finalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            color = VkusOrangeDark,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )

                        if (hasDiscount) {
                            Text(
                                text = formatMenuPrice(item.basePrice),
                                style = MaterialTheme.typography.bodySmall,
                                color = VkusTextMuted,
                                textDecoration = TextDecoration.LineThrough,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        }

                        Text(
                            text = if (item.stockQty > 0) {
                                "Остаток: ${item.stockQty}"
                            } else {
                                "Нет в наличии"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.stockQty > 0) VkusTextMuted else VkusDanger,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onAddToCartClick,
                        enabled = isAvailable,
                        modifier = Modifier
                            .width(108.dp)
                            .height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VkusBlue,
                            contentColor = VkusSurface,
                            disabledContainerColor = VkusSurfaceSoft,
                            disabledContentColor = VkusTextMuted
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = if (isAvailable) "В корзину" else "Нет",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuInfoChip(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = VkusSurfaceSoft,
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = VkusTextMuted,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MenuPromoChip(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = VkusOrangeSoft,
        border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.28f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = VkusOrangeDark,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MenuLoadingState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                text = "Загружаем меню...",
                color = VkusTextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun MenuMessageCard(
    title: String,
    message: String,
    isError: Boolean = false
) {
    val background = if (isError) VkusDangerSoft else VkusSurface
    val border = if (isError) VkusDanger.copy(alpha = 0.25f) else VkusBorder
    val titleColor = if (isError) VkusDanger else VkusBlueDark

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendationSheetContent(
    items: List<MobileRecommendedProductDto>,
    addingRecommendedProductId: Long?,
    onClose: () -> Unit,
    onAddRecommended: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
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
                                VkusOrange.copy(alpha = 0.10f)
                            )
                        )
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VkusOrangeSoft,
                            border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Рекомендации",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = VkusOrangeDark,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "К этому товару обычно берут",
                            style = MaterialTheme.typography.titleLarge,
                            color = VkusBlueDark,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            text = "Добавьте подходящие товары в корзину одним нажатием.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VkusTextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    MenuCircleAction(
                        text = "×",
                        onClick = onClose
                    )
                }
            }
        }

        if (items.isEmpty()) {
            MenuMessageInline(
                title = "Нет рекомендаций",
                message = "Для выбранного товара сейчас нет дополнительных предложений."
            )
            return
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
        ) {
            items(
                items = items,
                key = { it.productId }
            ) { item ->
                RecommendedProductCard(
                    item = item,
                    isAdding = addingRecommendedProductId == item.productId,
                    onAdd = { onAddRecommended(item.productId) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendedProductCard(
    item: MobileRecommendedProductDto,
    isAdding: Boolean,
    onAdd: () -> Unit
) {
    val finalPrice = item.finalPrice ?: item.basePrice ?: 0.0
    val oldPrice = item.basePrice
    val hasDiscount = oldPrice != null && oldPrice > finalPrice

    val chips = listOfNotNull(
        item.promoText,
        item.batchText,
        item.monthlyText
    ).filter { it.isNotBlank() }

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
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (item.hasImage) {
                AsyncImage(
                    model = ApiClient.productImageUrl(item.productId),
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(104.dp)
                        .background(VkusSurfaceSoft, RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .background(VkusSurfaceSoft, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🍽",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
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

                item.categoryName?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                item.description?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = VkusTextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (chips.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        chips.take(2).forEach { chip ->
                            MenuPromoChip(chip)
                        }

                        if (chips.size > 2) {
                            MenuPromoChip("+${chips.size - 2}")
                        }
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
                            text = formatMenuPrice(finalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            color = VkusOrangeDark,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )

                        if (hasDiscount && oldPrice != null) {
                            Text(
                                text = formatMenuPrice(oldPrice),
                                style = MaterialTheme.typography.bodySmall,
                                color = VkusTextMuted,
                                textDecoration = TextDecoration.LineThrough,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        }
                    }

                    Button(
                        onClick = onAdd,
                        enabled = !isAdding,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VkusBlue,
                            contentColor = VkusSurface,
                            disabledContainerColor = VkusSurfaceSoft,
                            disabledContentColor = VkusTextMuted
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = if (isAdding) "..." else "+",
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuMessageInline(
    title: String,
    message: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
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
private fun MenuBottomBar(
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
            MenuFooterItem(
                title = "Главная",
                icon = "🏠",
                modifier = Modifier.weight(1f),
                onClick = onHomeClick
            )

            MenuFooterItem(
                title = "Меню",
                icon = "🍽",
                modifier = Modifier.weight(1f),
                selected = true,
                onClick = onMenuClick
            )

            MenuFooterItem(
                title = "Комбо",
                icon = "🥪",
                modifier = Modifier.weight(1f),
                onClick = onCombosClick
            )

            MenuFooterItem(
                title = "Корзина",
                icon = "🛒",
                modifier = Modifier.weight(1f),
                onClick = onCartClick
            )

            MenuFooterItem(
                title = "Заказы",
                icon = "🧾",
                modifier = Modifier.weight(1f),
                onClick = onOrdersClick
            )
        }
    }
}

@Composable
private fun MenuFooterItem(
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

private fun formatMenuPrice(value: Double?): String {
    val safeValue = value ?: 0.0

    return if (safeValue == safeValue.toLong().toDouble()) {
        "${safeValue.toLong()} ₽"
    } else {
        val rounded = String.format(Locale.US, "%.2f", safeValue)
            .trimEnd('0')
            .trimEnd('.')
            .replace('.', ',')

        "$rounded ₽"
    }
}