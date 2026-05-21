package com.example.vkusmobile

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler

@Composable
fun VkusApp(
    viewModel: MainViewModel,
    onGoogleLoginClick: () -> Unit,
    onFakeLoginClick: () -> Unit
) {
    BackHandler(enabled = viewModel.isLoggedIn) {
        viewModel.handleSystemBack()
    }
    if (!viewModel.isLoggedIn) {
        LoginScreen(
            onGoogleLoginClick = onGoogleLoginClick,
            onFakeLoginClick = onFakeLoginClick,
            loginErrorText = viewModel.loginErrorText
        )
        return
    }

    when (viewModel.screen) {
        AppScreen.HOME -> {
            HomeScreen(
                fullName = viewModel.fullName,
                email = viewModel.email,
                roles = viewModel.roles,
                currentBuffetId = viewModel.currentBuffetId,
                buffets = viewModel.buffets,
                isBuffetsLoading = viewModel.buffetsLoading,
                isChangingBuffet = viewModel.changingBuffet,
                notificationsUnreadCount = viewModel.notificationsUnreadCount,
                notifications = viewModel.notifications,
                notificationsLoading = viewModel.notificationsLoading,
                notificationsError = viewModel.notificationsError,
                onLoadBuffetsClick = viewModel::loadBuffets,
                onSelectBuffetClick = viewModel::changeBuffet,
                onLoadNotificationsClick = {
                    viewModel.loadNotifications(
                        markReadAfterLoad = true,
                        notifyOnNew = false
                    )
                },
                onRefreshNotificationsClick = {
                    viewModel.loadNotifications(
                        markReadAfterLoad = false,
                        notifyOnNew = false
                    )
                },
                onClearReadNotificationsClick = viewModel::clearReadNotifications,
                onOpenOrderFromNotificationClick = viewModel::openOrderDetail,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenMonthlyDiscountClick = viewModel::openMonthlyDiscount,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders,
                onOpenSellerOrdersClick = { viewModel.openSellerOrders() },
                onOpenSellerStocksClick = { viewModel.openSellerStocks() },
                onLogoutClick = viewModel::logout
            )
        }

        AppScreen.MENU -> {
            MenuScreen(
                search = viewModel.search,
                selectedCategoryId = viewModel.selectedCategoryId,
                categories = viewModel.menuCategories,
                items = viewModel.menuItems,
                isLoading = viewModel.menuLoading,
                errorText = viewModel.menuError,
                recommendedItems = viewModel.recommendedItems,
                showRecommendations = viewModel.showRecommendations,
                addingRecommendedProductId = viewModel.addingRecommendedProductId,
                onSearchChange = viewModel::updateSearch,
                onSearchClick = viewModel::loadMenu,
                onSelectCategory = viewModel::selectCategory,
                onRefreshClick = viewModel::loadMenu,
                onAddToCartClick = viewModel::addToCart,
                onAddRecommendedClick = viewModel::addRecommendedToCart,
                onDismissRecommendations = viewModel::dismissRecommendations,
                onOpenCartClick = viewModel::openCart,
                onOpenCombosClick = viewModel::openCombos,
                onOpenOrdersClick = viewModel::openOrders,
                onBackClick = viewModel::openHome
            )
        }

        AppScreen.COMBOS -> {
            ComboListScreen(
                combos = viewModel.combos,
                isLoading = viewModel.combosLoading,
                errorText = viewModel.combosError,
                onBackClick = viewModel::openHome,
                onRefreshClick = viewModel::loadCombos,
                onOpenComboClick = viewModel::openComboDetail,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.COMBO_DETAIL -> {
            ComboDetailScreen(
                combo = viewModel.comboDetail,
                isLoading = viewModel.comboDetailLoading,
                errorText = viewModel.comboDetailError,
                onBackClick = viewModel::openCombos,
                onRefreshClick = {
                    viewModel.selectedComboId?.let(viewModel::loadComboDetail)
                },
                onAddToCartClick = viewModel::addComboToCart,
                onHomeClick = viewModel::openHome,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.MONTHLY_DISCOUNT -> {
            MonthlyDiscountScreen(
                categories = viewModel.monthlyDiscountCategories,
                isLoading = viewModel.monthlyDiscountLoading,
                isSaving = viewModel.monthlyDiscountSaving,
                errorText = viewModel.monthlyDiscountError,
                onBackClick = viewModel::openHome,
                onRefreshClick = viewModel::loadMonthlyDiscountCategories,
                onSaveClick = viewModel::chooseMonthlyDiscountCategory,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.CART -> {
            CartScreen(
                cart = viewModel.cart,
                isLoading = viewModel.cartLoading,
                errorText = viewModel.cartError,
                isCheckoutLoading = viewModel.checkoutLoading,
                onBackClick = viewModel::openHome,
                onRefreshClick = viewModel::loadCart,
                onIncreaseQty = { item -> viewModel.updateCartQty(item, item.qty + 1) },
                onDecreaseQty = { item ->
                    if (item.qty > 1) {
                        viewModel.updateCartQty(item, item.qty - 1)
                    }
                },
                onRemoveClick = viewModel::removeCartItem,
                onRemoveComboClick = viewModel::removeCartCombo,
                onCheckoutClick = viewModel::checkoutOrder,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.ORDERS -> {
            OrdersScreen(
                orders = viewModel.orders,
                isLoading = viewModel.ordersLoading,
                errorText = viewModel.ordersError,
                onBackClick = viewModel::openHome,
                onRefreshClick = viewModel::loadOrders,
                onOpenOrderClick = viewModel::openOrderDetail,
                onOpenReceiptClick = viewModel::openOrderReceipt,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenCartClick = viewModel::openCart
            )
        }

        AppScreen.ORDER_DETAIL -> {
            OrderDetailScreen(
                order = viewModel.orderDetail,
                isLoading = viewModel.orderDetailLoading,
                errorText = viewModel.orderDetailError,
                onBackClick = viewModel::goBackToOrders,
                onRefreshClick = {
                    viewModel.selectedOrderId?.let(viewModel::loadOrderDetail)
                },
                onOpenReceiptClick = viewModel::openOrderReceipt,
                onHomeClick = viewModel::openHome,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.ORDER_RECEIPT -> {
            OrderReceiptScreen(
                receipt = viewModel.orderReceipt,
                isLoading = viewModel.orderReceiptLoading,
                errorText = viewModel.orderReceiptError,
                onBackClick = viewModel::goBackToOrderDetail,
                onRefreshClick = {
                    viewModel.selectedOrderId?.let(viewModel::loadOrderReceipt)
                },
                onHomeClick = viewModel::openHome,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.NOTIFICATIONS -> {
            NotificationScreen(
                notifications = viewModel.notifications,
                unreadCount = viewModel.notificationsUnreadCount,
                isLoading = viewModel.notificationsLoading,
                errorText = viewModel.notificationsError,
                onBackClick = viewModel::openHome,
                onRefreshClick = {
                    viewModel.loadNotifications(
                        markReadAfterLoad = false,
                        notifyOnNew = false
                    )
                },
                onClearReadClick = viewModel::clearReadNotifications,
                onOpenOrderClick = viewModel::openOrderDetail,
                onOpenMenuClick = viewModel::openMenu,
                onOpenCombosClick = viewModel::openCombos,
                onOpenCartClick = viewModel::openCart,
                onOpenOrdersClick = viewModel::openOrders
            )
        }

        AppScreen.SELLER_ORDERS -> {
            SellerOrdersScreen(
                orders = viewModel.sellerOrders,
                isLoading = viewModel.sellerOrdersLoading,
                errorText = viewModel.sellerOrdersError,
                onBackClick = viewModel::openHome,
                onRefreshClick = viewModel::loadSellerOrders,
                onOpenOrderClick = viewModel::openSellerOrderDetail,
                onOpenSellerStocksClick = viewModel::openSellerStocks
            )
        }

        AppScreen.SELLER_ORDER_DETAIL -> {
            SellerOrderDetailScreen(
                order = viewModel.sellerOrderDetail,
                isLoading = viewModel.sellerOrderDetailLoading,
                isActionLoading = viewModel.sellerOrderActionLoading,
                errorText = viewModel.sellerOrderDetailError,
                onBackClick = viewModel::goBackToSellerOrders,
                onRefreshClick = {
                    viewModel.selectedSellerOrderId?.let { viewModel.loadSellerOrderDetail(it) }
                },
                onToAssemblingClick = viewModel::sellerToAssembling,
                onToReadyClick = viewModel::sellerToReady,
                onIssueClick = viewModel::sellerIssueOrder,
                onCancelClick = viewModel::sellerCancelOrder,
                onHomeClick = viewModel::openHome,
                onOpenSellerOrdersClick = viewModel::openSellerOrders,
                onOpenSellerStocksClick = viewModel::openSellerStocks
            )
        }


        AppScreen.SELLER_STOCKS -> {
            SellerStockScreen(
                response = viewModel.sellerStocksResponse,
                isLoading = viewModel.sellerStocksLoading,
                errorText = viewModel.sellerStocksError,
                onBackClick = viewModel::openHome,
                onRefreshClick = viewModel::loadSellerStocks,
                onOpenSellerOrdersClick = viewModel::openSellerOrders
            )
        }
    }
}