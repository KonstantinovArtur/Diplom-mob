package com.example.vkusmobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.vkusmobile.ui.theme.VkusSurface
import com.example.vkusmobile.ui.theme.VkusSurfaceSoft
import com.example.vkusmobile.ui.theme.VkusText
import com.example.vkusmobile.ui.theme.VkusTextMuted

@Composable
fun HomeScreen(
    fullName: String,
    email: String,
    roles: List<String>,
    currentBuffetId: Long?,
    buffets: List<MobileBuffetOptionDto>,
    isBuffetsLoading: Boolean,
    isChangingBuffet: Boolean,
    notificationsUnreadCount: Long,
    notifications: List<MobileNotificationItemDto>,
    notificationsLoading: Boolean,
    notificationsError: String?,
    onLoadBuffetsClick: () -> Unit,
    onSelectBuffetClick: (Long) -> Unit,
    onLoadNotificationsClick: () -> Unit,
    onRefreshNotificationsClick: () -> Unit,
    onClearReadNotificationsClick: () -> Unit,
    onOpenOrderFromNotificationClick: (Long) -> Unit,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenMonthlyDiscountClick: () -> Unit,
    onOpenCartClick: () -> Unit,
    onOpenOrdersClick: () -> Unit,
    onOpenSellerOrdersClick: (() -> Unit)?,
    onOpenSellerStocksClick: (() -> Unit)?,
    onLogoutClick: () -> Unit
) {
    val normalizedRoles = roles.map { it.trim().lowercase() }

    val isBuyer = normalizedRoles.any { it == "buyer" }
    val isSeller = normalizedRoles.any { it == "seller" || it == "buffet_admin" }

    val unsupportedRoles = normalizedRoles.filter {
        it != "buyer" && it != "seller" && it != "buffet_admin"
    }

    var isMenuOpen by remember { mutableStateOf(false) }
    var isBuffetSheetOpen by remember { mutableStateOf(false) }
    var isNotificationsSheetOpen by remember { mutableStateOf(false) }

    var selectedBuffetIdLocal by remember(currentBuffetId) {
        mutableStateOf(currentBuffetId)
    }

    LaunchedEffect(currentBuffetId) {
        selectedBuffetIdLocal = currentBuffetId

        if (currentBuffetId != null && buffets.none { it.id == currentBuffetId }) {
            onLoadBuffetsClick()
        }
    }

    val displayedBuffetId = selectedBuffetIdLocal ?: currentBuffetId

    val currentBuffetLabel = buffets.firstOrNull { it.id == displayedBuffetId }?.label
        ?: if (displayedBuffetId == null) {
            "Буфет не выбран"
        } else {
            "Загрузка названия..."
        }

    fun openBuffetSheet() {
        isMenuOpen = false
        isBuffetSheetOpen = true
        onLoadBuffetsClick()
    }

    fun openNotificationsSheet() {
        isMenuOpen = false
        isNotificationsSheetOpen = true
        onLoadNotificationsClick()
    }

    VkusScreen {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                HomeTopBar(
                    fullName = fullName,
                    currentBuffetLabel = currentBuffetLabel,
                    notificationsUnreadCount = notificationsUnreadCount,
                    onMenuClick = { isMenuOpen = true },
                    onNotificationsClick = { openNotificationsSheet() }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        WelcomeCard(
                            fullName = fullName,
                            currentBuffetLabel = currentBuffetLabel,
                            isBuyer = isBuyer,
                            isSeller = isSeller
                        )

                        if (isBuyer) {
                            BuyerFastActions(
                                notificationsUnreadCount = notificationsUnreadCount,
                                onOpenMenuClick = onOpenMenuClick,
                                onOpenCombosClick = onOpenCombosClick,
                                onOpenMonthlyDiscountClick = onOpenMonthlyDiscountClick,
                                onOpenCartClick = onOpenCartClick,
                                onOpenOrdersClick = onOpenOrdersClick,
                                onOpenNotificationsClick = { openNotificationsSheet() }
                            )
                        }

                        if (isSeller) {
                            SellerFastActions(
                                onOpenSellerOrdersClick = onOpenSellerOrdersClick,
                                onOpenSellerStocksClick = onOpenSellerStocksClick
                            )
                        }

                        if (unsupportedRoles.isNotEmpty()) {
                            VkusCard {
                                Text(
                                    text = "Другие роли",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VkusBlueDark,
                                    fontWeight = FontWeight.Black
                                )

                                Text(
                                    text = buildWebOnlyMessage(unsupportedRoles),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VkusTextMuted
                                )
                            }
                        }

                        if (!isBuyer && !isSeller && unsupportedRoles.isEmpty()) {
                            VkusEmptyCard(
                                title = "Функции пока недоступны",
                                message = "Для вашей роли мобильные функции пока не настроены."
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                HomeBottomBar(
                    isBuyer = isBuyer,
                    isSeller = isSeller,
                    onOpenMenuClick = onOpenMenuClick,
                    onOpenCombosClick = onOpenCombosClick,
                    onOpenCartClick = onOpenCartClick,
                    onOpenOrdersClick = onOpenOrdersClick,
                    onOpenSellerOrdersClick = onOpenSellerOrdersClick,
                    onOpenSellerStocksClick = onOpenSellerStocksClick
                )
            }

            if (isMenuOpen) {
                BurgerMenuCard(
                    fullName = fullName,
                    email = email,
                    roles = roles,
                    notificationsUnreadCount = notificationsUnreadCount,
                    onCloseClick = { isMenuOpen = false },
                    onOpenNotificationsClick = { openNotificationsSheet() },
                    onOpenBuffetsClick = { openBuffetSheet() },
                    onLogoutClick = {
                        isMenuOpen = false
                        onLogoutClick()
                    }
                )
            }

            if (isBuffetSheetOpen) {
                BuffetSelectSheet(
                    currentBuffetId = displayedBuffetId,
                    currentBuffetLabel = currentBuffetLabel,
                    buffets = buffets,
                    isBuffetsLoading = isBuffetsLoading,
                    isChangingBuffet = isChangingBuffet,
                    onCloseClick = {
                        isBuffetSheetOpen = false
                    },
                    onRefreshClick = onLoadBuffetsClick,
                    onSelectBuffetClick = { buffetId ->
                        selectedBuffetIdLocal = buffetId
                        isBuffetSheetOpen = false
                        onSelectBuffetClick(buffetId)
                    }
                )
            }

            if (isNotificationsSheetOpen) {
                NotificationsSheet(
                    notifications = notifications,
                    unreadCount = notificationsUnreadCount,
                    isLoading = notificationsLoading,
                    errorText = notificationsError,
                    onCloseClick = { isNotificationsSheetOpen = false },
                    onRefreshClick = onRefreshNotificationsClick,
                    onClearReadClick = onClearReadNotificationsClick,
                    onOpenOrderClick = { orderId ->
                        isNotificationsSheetOpen = false
                        onOpenOrderFromNotificationClick(orderId)
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    fullName: String,
    currentBuffetLabel: String,
    notificationsUnreadCount: Long,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit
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
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onMenuClick),
                shape = CircleShape,
                color = VkusBlue,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "☰",
                        color = VkusSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Vkus",
                    color = VkusBlueDark,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "$fullName · $currentBuffetLabel",
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            NotificationButton(
                unreadCount = notificationsUnreadCount,
                onClick = onNotificationsClick
            )
        }
    }
}

@Composable
private fun NotificationButton(
    unreadCount: Long,
    onClick: () -> Unit
) {
    Box {
        Surface(
            modifier = Modifier
                .size(44.dp)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = VkusOrangeSoft,
            border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.35f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "🔔",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        if (unreadCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp),
                shape = CircleShape,
                color = VkusDanger
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                        color = VkusSurface,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeCard(
    fullName: String,
    currentBuffetLabel: String,
    isBuyer: Boolean,
    isSeller: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = VkusSurface
        ),
        border = BorderStroke(1.dp, VkusBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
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
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Здравствуйте!",
                style = MaterialTheme.typography.headlineMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = fullName,
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlue,
                fontWeight = FontWeight.Black
            )

            Text(
                text = if (isSeller && !isBuyer) {
                    "Рабочий буфет: $currentBuffetLabel"
                } else {
                    "Выбранный буфет: $currentBuffetLabel"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = VkusTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isBuyer) {
                    VkusChip("Покупатель", selected = true)
                }

                if (isSeller) {
                    VkusChip("Продавец")
                }
            }
        }
    }
}

@Composable
private fun BuyerFastActions(
    notificationsUnreadCount: Long,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenMonthlyDiscountClick: () -> Unit,
    onOpenCartClick: () -> Unit,
    onOpenOrdersClick: () -> Unit,
    onOpenNotificationsClick: () -> Unit
) {
    VkusCard {
        Text(
            text = "Быстрые действия",
            style = MaterialTheme.typography.titleLarge,
            color = VkusBlueDark,
            fontWeight = FontWeight.Black
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeActionTile(
                title = "Меню",
                subtitle = "Товары",
                icon = "🍽",
                modifier = Modifier.weight(1f),
                onClick = onOpenMenuClick
            )

            HomeActionTile(
                title = "Комбо",
                subtitle = "Наборы",
                icon = "🥪",
                modifier = Modifier.weight(1f),
                highlighted = true,
                onClick = onOpenCombosClick
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeActionTile(
                title = "Корзина",
                subtitle = "Заказ",
                icon = "🛒",
                modifier = Modifier.weight(1f),
                onClick = onOpenCartClick
            )

            HomeActionTile(
                title = "Заказы",
                subtitle = "История",
                icon = "🧾",
                modifier = Modifier.weight(1f),
                onClick = onOpenOrdersClick
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeActionTile(
                title = "Скидка",
                subtitle = "Месяца",
                icon = "🏷",
                modifier = Modifier.weight(1f),
                onClick = onOpenMonthlyDiscountClick
            )

            HomeActionTile(
                title = "Уведомления",
                subtitle = if (notificationsUnreadCount > 0) {
                    "$notificationsUnreadCount новых"
                } else {
                    "Нет новых"
                },
                icon = "🔔",
                modifier = Modifier.weight(1f),
                danger = notificationsUnreadCount > 0,
                onClick = onOpenNotificationsClick
            )
        }
    }
}

@Composable
private fun SellerFastActions(
    onOpenSellerOrdersClick: (() -> Unit)?,
    onOpenSellerStocksClick: (() -> Unit)?
) {
    VkusCard {
        Text(
            text = "Панель продавца",
            style = MaterialTheme.typography.titleLarge,
            color = VkusBlueDark,
            fontWeight = FontWeight.Black
        )

        Text(
            text = "Быстрый доступ к обработке заказов и контролю остатков.",
            style = MaterialTheme.typography.bodyMedium,
            color = VkusTextMuted,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeActionTile(
                title = "Заказы",
                subtitle = "Обработка",
                icon = "📦",
                modifier = Modifier.weight(1f),
                highlighted = true,
                onClick = {
                    onOpenSellerOrdersClick?.invoke()
                }
            )

            HomeActionTile(
                title = "Остатки",
                subtitle = "Склад",
                icon = "📊",
                modifier = Modifier.weight(1f),
                onClick = {
                    onOpenSellerStocksClick?.invoke()
                }
            )
        }

        SellerInfoCard()
    }
}

@Composable
private fun SellerInfoCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = VkusSurfaceSoft,
        border = BorderStroke(1.dp, VkusBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Рабочий процесс",
                style = MaterialTheme.typography.titleMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            SellerStepLine(
                number = "1",
                title = "Принять заказ",
                text = "Откройте список заказов и подтвердите новый заказ."
            )

            SellerStepLine(
                number = "2",
                title = "Собрать заказ",
                text = "Переведите заказ в сборку и подготовьте товары."
            )

            SellerStepLine(
                number = "3",
                title = "Выдать по коду",
                text = "Проверьте код покупателя и завершите выдачу."
            )
        }
    }
}

@Composable
private fun SellerStepLine(
    number: String,
    title: String,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(28.dp),
            shape = CircleShape,
            color = VkusOrangeSoft,
            border = BorderStroke(1.dp, VkusOrange.copy(alpha = 0.35f))
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium,
                    color = VkusOrangeDark,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = VkusBlueDark,
                fontWeight = FontWeight.Black
            )

            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted
            )
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    val background = when {
        danger -> VkusDangerSoft
        highlighted -> VkusOrangeSoft
        else -> VkusSurfaceSoft
    }

    val borderColor = when {
        danger -> VkusDanger.copy(alpha = 0.22f)
        highlighted -> VkusOrange.copy(alpha = 0.35f)
        else -> VkusBorder
    }

    val titleColor = when {
        danger -> VkusDanger
        highlighted -> VkusOrangeDark
        else -> VkusBlueDark
    }

    Surface(
        modifier = modifier
            .height(112.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleLarge
            )

            Column {
                Text(
                    text = title,
                    color = titleColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BurgerMenuCard(
    fullName: String,
    email: String,
    roles: List<String>,
    notificationsUnreadCount: Long,
    onCloseClick: () -> Unit,
    onOpenNotificationsClick: () -> Unit,
    onOpenBuffetsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VkusBlueDark.copy(alpha = 0.18f))
            .padding(18.dp)
    ) {
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = VkusSurface
            ),
            border = BorderStroke(1.dp, VkusBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = fullName,
                            style = MaterialTheme.typography.titleLarge,
                            color = VkusBlueDark,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = VkusTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clickable(onClick = onCloseClick),
                        shape = CircleShape,
                        color = VkusSurfaceSoft,
                        border = BorderStroke(1.dp, VkusBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "×",
                                color = VkusBlueDark,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roles.take(2).forEach { role ->
                        VkusChip(text = role)
                    }
                }

                HorizontalDivider(color = VkusBorder)

                BurgerMenuItem(
                    icon = "🔔",
                    title = if (notificationsUnreadCount > 0) {
                        "Уведомления ($notificationsUnreadCount)"
                    } else {
                        "Уведомления"
                    },
                    subtitle = "Открыть поверх главной страницы",
                    onClick = onOpenNotificationsClick
                )

                BurgerMenuItem(
                    icon = "🏫",
                    title = "Выбор буфета",
                    subtitle = "Сменить текущий буфет",
                    onClick = onOpenBuffetsClick
                )

                BurgerMenuItem(
                    icon = "🚪",
                    title = "Выйти",
                    subtitle = "Завершить текущую сессию",
                    danger = true,
                    onClick = onLogoutClick
                )
            }
        }
    }
}

@Composable
private fun BurgerMenuItem(
    icon: String,
    title: String,
    subtitle: String,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (danger) VkusDangerSoft else VkusSurfaceSoft,
        border = BorderStroke(
            width = 1.dp,
            color = if (danger) VkusDanger.copy(alpha = 0.20f) else VkusBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = if (danger) VkusDanger else VkusBlueDark,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = subtitle,
                    color = VkusTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun BuffetSelectSheet(
    currentBuffetId: Long?,
    currentBuffetLabel: String,
    buffets: List<MobileBuffetOptionDto>,
    isBuffetsLoading: Boolean,
    isChangingBuffet: Boolean,
    onCloseClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSelectBuffetClick: (Long) -> Unit
) {
    OverlaySheet(
        onCloseClick = onCloseClick
    ) {
        Text(
            text = "Выбор буфета",
            style = MaterialTheme.typography.titleLarge,
            color = VkusBlueDark,
            fontWeight = FontWeight.Black
        )

        Text(
            text = "Сейчас выбран: $currentBuffetLabel",
            style = MaterialTheme.typography.bodyMedium,
            color = VkusTextMuted
        )

        VkusSecondaryButton(
            text = "Обновить список",
            modifier = Modifier.fillMaxWidth(),
            enabled = !isBuffetsLoading && !isChangingBuffet,
            onClick = onRefreshClick
        )

        when {
            isBuffetsLoading -> {
                LoadingRow("Загружаем доступные буфеты...")
            }

            buffets.isEmpty() -> {
                VkusEmptyCard(
                    title = "Буфеты не найдены",
                    message = "Нажмите «Обновить список», чтобы повторить загрузку."
                )
            }

            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    buffets.forEach { buffet ->
                        val selected = buffet.id == currentBuffetId

                        BuffetSelectItem(
                            title = buffet.label,
                            selected = selected,
                            enabled = !selected && !isChangingBuffet,
                            onClick = { onSelectBuffetClick(buffet.id) }
                        )
                    }
                }
            }
        }

        if (isChangingBuffet) {
            LoadingRow("Сохраняем выбранный буфет...")
        }
    }
}

@Composable
private fun BuffetSelectItem(
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) VkusOrangeSoft else VkusSurfaceSoft
    val border = if (selected) VkusOrange.copy(alpha = 0.45f) else VkusBorder
    val textColor = if (selected) VkusOrangeDark else VkusBlueDark

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = background,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🏫",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = if (selected) "$title ✓" else title,
                modifier = Modifier.weight(1f),
                color = textColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun NotificationsSheet(
    notifications: List<MobileNotificationItemDto>,
    unreadCount: Long,
    isLoading: Boolean,
    errorText: String?,
    onCloseClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onClearReadClick: () -> Unit,
    onOpenOrderClick: (Long) -> Unit
) {
    OverlaySheet(
        onCloseClick = onCloseClick
    ) {
        Text(
            text = "Уведомления",
            style = MaterialTheme.typography.titleLarge,
            color = VkusBlueDark,
            fontWeight = FontWeight.Black
        )

        Text(
            text = "Непрочитанных: $unreadCount",
            style = MaterialTheme.typography.bodyMedium,
            color = VkusTextMuted
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VkusSecondaryButton(
                text = "Обновить",
                modifier = Modifier.weight(1f),
                onClick = onRefreshClick
            )

            VkusOrangeButton(
                text = "Очистить",
                modifier = Modifier.weight(1f),
                onClick = onClearReadClick
            )
        }

        when {
            isLoading -> {
                LoadingRow("Загружаем уведомления...")
            }

            errorText != null -> {
                VkusErrorCard(
                    title = "Ошибка загрузки",
                    message = errorText
                )
            }

            notifications.isEmpty() -> {
                VkusEmptyCard(
                    title = "Уведомлений пока нет",
                    message = "Здесь будут отображаться сообщения о готовности и изменении статуса заказа."
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxHeight(0.68f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    notifications.forEach { item ->
                        NotificationSheetItem(
                            item = item,
                            onOpenOrderClick = onOpenOrderClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationSheetItem(
    item: MobileNotificationItemDto,
    onOpenOrderClick: (Long) -> Unit
) {
    val background = if (item.isRead) VkusSurfaceSoft else VkusOrangeSoft
    val border = if (item.isRead) VkusBorder else VkusOrange.copy(alpha = 0.35f)
    val orderId = item.orderId

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = background,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = VkusBlueDark,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VkusText
                    )
                }

                if (!item.isRead) {
                    VkusChip("Новое", selected = true)
                }
            }

            Text(
                text = item.createdAt ?: "Время не указано",
                style = MaterialTheme.typography.bodySmall,
                color = VkusTextMuted
            )

            if (orderId != null) {
                VkusSecondaryButton(
                    text = "Открыть заказ",
                    onClick = { onOpenOrderClick(orderId) }
                )
            }
        }
    }
}

@Composable
private fun OverlaySheet(
    onCloseClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VkusBlueDark.copy(alpha = 0.22f))
            .clickable(onClick = onCloseClick)
            .padding(18.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = {}),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = VkusSurface
            ),
            border = BorderStroke(1.dp, VkusBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clickable(onClick = onCloseClick),
                        shape = CircleShape,
                        color = VkusSurfaceSoft,
                        border = BorderStroke(1.dp, VkusBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "×",
                                color = VkusBlueDark,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                content()
            }
        }
    }
}

@Composable
private fun LoadingRow(
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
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

@Composable
private fun HomeBottomBar(
    isBuyer: Boolean,
    isSeller: Boolean,
    onOpenMenuClick: () -> Unit,
    onOpenCombosClick: () -> Unit,
    onOpenCartClick: () -> Unit,
    onOpenOrdersClick: () -> Unit,
    onOpenSellerOrdersClick: (() -> Unit)?,
    onOpenSellerStocksClick: (() -> Unit)?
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
            if (isBuyer) {
                BottomNavItem(
                    title = "Главная",
                    icon = "🏠",
                    modifier = Modifier.weight(1f),
                    selected = true,
                    onClick = {}
                )

                BottomNavItem(
                    title = "Меню",
                    icon = "🍽",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMenuClick
                )

                BottomNavItem(
                    title = "Комбо",
                    icon = "🥪",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenCombosClick
                )

                BottomNavItem(
                    title = "Корзина",
                    icon = "🛒",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenCartClick
                )

                BottomNavItem(
                    title = "Заказы",
                    icon = "🧾",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenOrdersClick
                )
            } else if (isSeller) {
                BottomNavItem(
                    title = "Главная",
                    icon = "🏠",
                    modifier = Modifier.weight(1f),
                    selected = true,
                    onClick = {}
                )

                BottomNavItem(
                    title = "Заказы",
                    icon = "📦",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onOpenSellerOrdersClick?.invoke()
                    }
                )

                BottomNavItem(
                    title = "Склад",
                    icon = "📊",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onOpenSellerStocksClick?.invoke()
                    }
                )
            } else {
                BottomNavItem(
                    title = "Главная",
                    icon = "🏠",
                    modifier = Modifier.weight(1f),
                    selected = true,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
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
        shape = MaterialTheme.shapes.large,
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

private fun buildWebOnlyMessage(roleCodes: List<String>): String {
    val roleNames = roleCodes
        .distinct()
        .map { code ->
            when (code) {
                "warehouse" -> "сотрудник склада"
                "db_admin" -> "администратор БД"
                else -> code
            }
        }

    return if (roleNames.size == 1) {
        "Функции роли «${roleNames.first()}» доступны только в веб-версии."
    } else {
        "Функции ролей ${roleNames.joinToString(", ") { "«$it»" }} доступны только в веб-версии."
    }
}