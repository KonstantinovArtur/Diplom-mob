package com.example.vkusmobile

import android.Manifest
import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "VkusMobile"
        private const val NOTIFICATIONS_POLL_INTERVAL_MS = 20_000L
    }

    private val sessionManager = SessionManager(application)
    private val appContext = application.applicationContext

    private var notificationsPollingJob: Job? = null
    private var lastObservedUnreadNotificationId: Long? = null

    var isLoggedIn by mutableStateOf(sessionManager.isLoggedIn())
        private set
    var fullName by mutableStateOf(sessionManager.getFullName())
        private set
    var email by mutableStateOf(sessionManager.getEmail())
        private set
    var roles by mutableStateOf(sessionManager.getRoles())
        private set
    var currentBuffetId by mutableStateOf(sessionManager.getDefaultBuffetId())
        private set
    var loginErrorText by mutableStateOf<String?>(null)
        private set

    var screen by mutableStateOf(AppScreen.HOME)
        private set

    var search by mutableStateOf("")
        private set
    var selectedCategoryId by mutableStateOf<Long?>(null)
        private set
    var menuCategories by mutableStateOf<List<MobileMenuCategoryDto>>(emptyList())
        private set
    var menuItems by mutableStateOf<List<MobileMenuItemDto>>(emptyList())
        private set
    var menuLoading by mutableStateOf(false)
        private set
    var menuError by mutableStateOf<String?>(null)
        private set

    var recommendedItems by mutableStateOf<List<MobileRecommendedProductDto>>(emptyList())
        private set
    var showRecommendations by mutableStateOf(false)
        private set
    var addingRecommendedProductId by mutableStateOf<Long?>(null)
        private set

    var buffets by mutableStateOf<List<MobileBuffetOptionDto>>(emptyList())
        private set
    var buffetsLoading by mutableStateOf(false)
        private set
    var changingBuffet by mutableStateOf(false)
        private set

    var cart by mutableStateOf<MobileCartResponse?>(null)
        private set
    var cartLoading by mutableStateOf(false)
        private set
    var cartError by mutableStateOf<String?>(null)
        private set

    var combos by mutableStateOf<List<MobileComboSummaryDto>>(emptyList())
        private set
    var combosLoading by mutableStateOf(false)
        private set
    var combosError by mutableStateOf<String?>(null)
        private set

    var selectedComboId by mutableStateOf<Long?>(null)
        private set
    var comboDetail by mutableStateOf<MobileComboDetailResponse?>(null)
        private set
    var comboDetailLoading by mutableStateOf(false)
        private set
    var comboDetailError by mutableStateOf<String?>(null)
        private set

    var checkoutLoading by mutableStateOf(false)
        private set

    var orders by mutableStateOf<List<MobileOrderSummaryDto>>(emptyList())
        private set
    var ordersLoading by mutableStateOf(false)
        private set
    var ordersError by mutableStateOf<String?>(null)
        private set

    var selectedOrderId by mutableStateOf<Long?>(null)
        private set
    var orderDetail by mutableStateOf<MobileOrderDetailResponse?>(null)
        private set
    var orderDetailLoading by mutableStateOf(false)
        private set
    var orderDetailError by mutableStateOf<String?>(null)
        private set
    var orderPaying by mutableStateOf(false)
        private set

    var orderReceipt by mutableStateOf<MobileOrderReceiptResponse?>(null)
        private set
    var orderReceiptLoading by mutableStateOf(false)
        private set
    var orderReceiptError by mutableStateOf<String?>(null)
        private set

    var sellerOrders by mutableStateOf<List<MobileSellerOrderSummaryDto>>(emptyList())
        private set
    var sellerOrdersLoading by mutableStateOf(false)
        private set
    var sellerOrdersError by mutableStateOf<String?>(null)
        private set

    var selectedSellerOrderId by mutableStateOf<Long?>(null)
        private set
    var sellerOrderDetail by mutableStateOf<MobileSellerOrderDetailResponse?>(null)
        private set
    var sellerOrderDetailLoading by mutableStateOf(false)
        private set
    var sellerOrderDetailError by mutableStateOf<String?>(null)
        private set
    var sellerOrderActionLoading by mutableStateOf(false)
        private set

    var sellerStocksResponse by mutableStateOf<MobileSellerStocksResponse?>(null)
        private set
    var sellerStocksLoading by mutableStateOf(false)
        private set
    var sellerStocksError by mutableStateOf<String?>(null)
        private set

    var sellerStockSelectedWarehouseUserId by mutableStateOf<Long?>(null)
        private set
    var sellerStockMailSubject by mutableStateOf("")
        private set
    var sellerStockMailBody by mutableStateOf("")
        private set
    var sellerStockMailSending by mutableStateOf(false)
        private set

    var monthlyDiscountCategories by mutableStateOf<List<MobileMonthlyDiscountCategoryDto>>(emptyList())
        private set
    var monthlyDiscountLoading by mutableStateOf(false)
        private set
    var monthlyDiscountSaving by mutableStateOf(false)
        private set
    var monthlyDiscountError by mutableStateOf<String?>(null)
        private set

    var notifications by mutableStateOf<List<MobileNotificationItemDto>>(emptyList())
        private set
    var notificationsLoading by mutableStateOf(false)
        private set
    var notificationsError by mutableStateOf<String?>(null)
        private set
    var notificationsUnreadCount by mutableStateOf(0L)
        private set

    init {
        if (isLoggedIn) {
            validateCurrentSession()
            startNotificationsPolling()
        }
    }

    fun onLoginSuccess(token: String, me: MobileUserDto) {
        clearLoginError()
        saveSession(token, me)
        isLoggedIn = true
        screen = AppScreen.HOME
        startNotificationsPolling()
    }

    fun showLoginError(message: String) {
        loginErrorText = message
    }

    fun clearLoginError() {
        loginErrorText = null
    }

    private fun validateCurrentSession() {
        val rawToken = sessionManager.getAccessToken()

        if (rawToken.isNullOrBlank()) {
            return
        }

        viewModelScope.launch {
            try {
                val me = ApiClient.api.getMe("Bearer $rawToken")

                if (me.status.equals("blocked", ignoreCase = true)) {
                    logoutBecauseBlocked()
                    return@launch
                }

                saveSession(rawToken, me)
            } catch (e: Exception) {
                if (isBlockedApiError(e)) {
                    logoutBecauseBlocked()
                }
            }
        }
    }

    fun updateSearch(value: String) {
        search = value
    }

    fun selectCategory(categoryId: Long?) {
        selectedCategoryId = categoryId
        loadMenu()
    }

    fun dismissRecommendations() {
        showRecommendations = false
        recommendedItems = emptyList()
        addingRecommendedProductId = null
    }

    fun openHome() {
        screen = AppScreen.HOME
    }

    fun handleSystemBack() {
        when (screen) {
            AppScreen.HOME -> {
                showToast("Вы уже на главной странице", Toast.LENGTH_SHORT)
            }

            AppScreen.MENU,
            AppScreen.COMBOS,
            AppScreen.MONTHLY_DISCOUNT,
            AppScreen.CART,
            AppScreen.ORDERS,
            AppScreen.NOTIFICATIONS,
            AppScreen.SELLER_ORDERS,
            AppScreen.SELLER_STOCKS -> {
                openHome()
            }

            AppScreen.COMBO_DETAIL -> {
                openCombos()
            }

            AppScreen.ORDER_DETAIL -> {
                goBackToOrders()
            }

            AppScreen.ORDER_RECEIPT -> {
                goBackToOrderDetail()
            }

            AppScreen.SELLER_ORDER_DETAIL -> {
                goBackToSellerOrders()
            }
        }
    }

    fun openMenu() {
        screen = AppScreen.MENU
        loadMenu()
    }

    fun openCombos() {
        screen = AppScreen.COMBOS
        loadCombos()
    }

    fun openComboDetail(comboId: Long) {
        screen = AppScreen.COMBO_DETAIL
        loadComboDetail(comboId)
    }

    fun openMonthlyDiscount() {
        screen = AppScreen.MONTHLY_DISCOUNT
        loadMonthlyDiscountCategories()
    }

    fun openCart() {
        screen = AppScreen.CART
        loadCart()
    }

    fun openOrders() {
        screen = AppScreen.ORDERS
        loadOrders()
    }

    fun openOrderDetail(orderId: Long) {
        screen = AppScreen.ORDER_DETAIL
        loadOrderDetail(orderId)
    }

    fun openOrderReceipt(orderId: Long) {
        screen = AppScreen.ORDER_RECEIPT
        loadOrderReceipt(orderId)
    }

    fun goBackToOrderDetail() {
        val orderId = selectedOrderId
        if (orderId == null) {
            openOrders()
            return
        }

        screen = AppScreen.ORDER_DETAIL
        loadOrderDetail(orderId)
    }

    fun goBackToOrders() {
        screen = AppScreen.ORDERS
        loadOrders()
    }

    fun openNotifications() {
        screen = AppScreen.NOTIFICATIONS
        loadNotifications(markReadAfterLoad = true, notifyOnNew = false)
    }

    fun openSellerOrders() {
        if (!hasSellerAccess()) {
            showToast("Нет доступа к заказам продавца")
            return
        }

        screen = AppScreen.SELLER_ORDERS
        loadSellerOrders()
    }

    fun openSellerOrderDetail(orderId: Long) {
        if (!hasSellerAccess()) {
            showToast("Нет доступа к заказам продавца")
            return
        }

        screen = AppScreen.SELLER_ORDER_DETAIL
        loadSellerOrderDetail(orderId)
    }

    fun goBackToSellerOrders() {
        screen = AppScreen.SELLER_ORDERS
        loadSellerOrders()
    }

    fun openSellerStocks() {
        if (!hasSellerAccess()) {
            showToast("Нет доступа к остаткам продавца")
            return
        }

        screen = AppScreen.SELLER_STOCKS
        loadSellerStocks()
    }

    fun loadBuffets() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                buffetsLoading = true
                buffets = ApiClient.api.getBuffets(token)
            } catch (e: Exception) {
                Log.e(TAG, "Buffets load error", e)
                showToast("Ошибка загрузки буфетов: ${extractApiErrorMessage(e)}")
            } finally {
                buffetsLoading = false
            }
        }
    }

    fun changeBuffet(buffetId: Long) {
        val token = bearerTokenOrNull() ?: run {
            showToast("Сессия истекла")
            return
        }

        viewModelScope.launch {
            try {
                changingBuffet = true

                val authResponse = ApiClient.api.selectBuffet(
                    bearerToken = token,
                    request = MobileSelectBuffetRequest(buffetId)
                )

                saveSession(
                    token = authResponse.accessToken,
                    me = authResponse.user,
                    forcedBuffetId = buffetId
                )

                resetMenuState()
                resetCartState()
                resetComboState()
                resetOrderState()
                resetSellerOrderState()
                resetSellerStockState()
                resetMonthlyDiscountState()

                if (hasBuyerAccess()) {
                    loadMenu()
                    loadCart()
                    loadCombos()
                    loadMonthlyDiscountCategories()
                    loadOrders()
                }

                if (hasSellerAccess()) {
                    loadSellerOrders()
                    loadSellerStocks()
                }

                loadNotifications(
                    markReadAfterLoad = false,
                    notifyOnNew = false
                )

                showToast("Буфет изменён")
            } catch (e: Exception) {
                Log.e(TAG, "Buffet change error", e)
                showToast("Ошибка смены буфета: ${extractApiErrorMessage(e)}")
            } finally {
                changingBuffet = false
            }
        }
    }

    fun loadMenu() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                menuLoading = true
                menuError = null

                val response = ApiClient.api.getMenu(
                    bearerToken = token,
                    q = search.ifBlank { null },
                    categoryId = selectedCategoryId
                )

                menuCategories = response.categories
                menuItems = response.items
            } catch (e: Exception) {
                Log.e(TAG, "Menu load error", e)
                menuError = extractApiErrorMessage(e)
            } finally {
                menuLoading = false
            }
        }
    }

    fun loadRecommendations(productId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                Log.d(TAG, "Loading recommendations for productId=$productId")

                val result = ApiClient.api.getRecommendations(
                    bearerToken = token,
                    productId = productId
                )

                Log.d(TAG, "Recommendations count=${result.size}")

                recommendedItems = result
                showRecommendations = result.isNotEmpty()

                Log.d(TAG, "showRecommendations=$showRecommendations")
            } catch (e: Exception) {
                Log.e(TAG, "Recommendations load error", e)
                recommendedItems = emptyList()
                showRecommendations = false
            }
        }
    }

    fun loadCombos() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                combosLoading = true
                combosError = null
                combos = ApiClient.api.getCombos(token).combos
            } catch (e: Exception) {
                Log.e(TAG, "Combos load error", e)
                combosError = extractApiErrorMessage(e)
            } finally {
                combosLoading = false
            }
        }
    }

    fun loadComboDetail(comboId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                comboDetailLoading = true
                comboDetailError = null
                selectedComboId = comboId
                comboDetail = ApiClient.api.getComboDetail(token, comboId)
            } catch (e: Exception) {
                Log.e(TAG, "Combo detail load error", e)
                comboDetailError = extractApiErrorMessage(e)
            } finally {
                comboDetailLoading = false
            }
        }
    }

    fun loadCart() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                cartLoading = true
                cartError = null
                cart = ApiClient.api.getCart(token)
            } catch (e: Exception) {
                Log.e(TAG, "Cart load error", e)
                cartError = extractApiErrorMessage(e)
            } finally {
                cartLoading = false
            }
        }
    }

    fun addToCart(item: MobileMenuItemDto) {
        val token = bearerTokenOrNull() ?: run {
            showToast("Сессия истекла")
            return
        }

        viewModelScope.launch {
            try {
                val result = ApiClient.api.addToCart(
                    bearerToken = token,
                    request = MobileAddToCartRequest(
                        productId = item.productId,
                        qty = 1
                    )
                )

                showToast(result.message, Toast.LENGTH_SHORT)
                loadRecommendations(item.productId)
            } catch (e: Exception) {
                Log.e(TAG, "Add to cart error", e)
                showToast("Ошибка добавления в корзину: ${extractApiErrorMessage(e)}")
            }
        }
    }

    fun addRecommendedToCart(productId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                addingRecommendedProductId = productId

                val result = ApiClient.api.addToCart(
                    bearerToken = token,
                    request = MobileAddToCartRequest(
                        productId = productId,
                        qty = 1
                    )
                )

                showToast(result.message, Toast.LENGTH_SHORT)
            } catch (e: Exception) {
                Log.e(TAG, "Add recommended to cart error", e)
                showToast("Ошибка добавления рекомендации: ${extractApiErrorMessage(e)}")
            } finally {
                addingRecommendedProductId = null
            }
        }
    }

    fun addComboToCart(qty: Int, selections: List<MobileComboSelectionDto>) {
        val token = bearerTokenOrNull() ?: return
        val comboId = selectedComboId ?: return

        viewModelScope.launch {
            try {
                val result = ApiClient.api.addComboToCart(
                    bearerToken = token,
                    comboId = comboId,
                    request = MobileAddComboToCartRequest(
                        qty = qty,
                        selections = selections
                    )
                )

                showToast(result.message)
                screen = AppScreen.CART
                loadCart()
            } catch (e: Exception) {
                Log.e(TAG, "Add combo to cart error", e)
                showToast("Ошибка добавления комбо: ${extractApiErrorMessage(e)}")
            }
        }
    }

    fun updateCartQty(item: MobileCartItemDto, newQty: Int) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                ApiClient.api.updateCartQty(
                    bearerToken = token,
                    request = MobileUpdateCartQtyRequest(
                        cartItemId = item.cartItemId,
                        qty = newQty
                    )
                )
                loadCart()
            } catch (e: Exception) {
                Log.e(TAG, "Update cart qty error", e)
                showToast("Ошибка изменения количества: ${extractApiErrorMessage(e)}")
            }
        }
    }

    fun removeCartItem(item: MobileCartItemDto) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                ApiClient.api.removeCartItem(
                    bearerToken = token,
                    request = MobileRemoveCartItemRequest(item.cartItemId)
                )
                loadCart()
            } catch (e: Exception) {
                Log.e(TAG, "Remove cart item error", e)
                showToast("Ошибка удаления товара: ${extractApiErrorMessage(e)}")
            }
        }
    }

    fun removeCartCombo(combo: MobileCartComboDto) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                ApiClient.api.removeCartCombo(
                    bearerToken = token,
                    request = MobileRemoveCartComboRequest(combo.cartComboId)
                )
                loadCart()
            } catch (e: Exception) {
                Log.e(TAG, "Remove cart combo error", e)
                showToast("Ошибка удаления комбо: ${extractApiErrorMessage(e)}")
            }
        }
    }

    fun loadOrders() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                ordersLoading = true
                ordersError = null
                orders = ApiClient.api.getMyOrders(token)
            } catch (e: Exception) {
                Log.e(TAG, "Orders load error", e)
                ordersError = extractApiErrorMessage(e)
            } finally {
                ordersLoading = false
            }
        }
    }

    fun loadOrderDetail(orderId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                orderDetailLoading = true
                orderDetailError = null
                selectedOrderId = orderId
                orderDetail = ApiClient.api.getOrderDetail(token, orderId)
            } catch (e: Exception) {
                Log.e(TAG, "Order detail load error", e)
                orderDetailError = extractApiErrorMessage(e)
            } finally {
                orderDetailLoading = false
            }
        }
    }

    fun loadOrderReceipt(orderId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                orderReceiptLoading = true
                orderReceiptError = null
                selectedOrderId = orderId
                orderReceipt = ApiClient.api.getOrderReceipt(token, orderId)
            } catch (e: Exception) {
                Log.e(TAG, "Order receipt load error", e)
                orderReceipt = null
                orderReceiptError = extractApiErrorMessage(e)
            } finally {
                orderReceiptLoading = false
            }
        }
    }

    fun checkoutOrder() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                checkoutLoading = true
                val result = ApiClient.api.checkout(token)

                showToast(result.message)
                selectedOrderId = result.orderId
                screen = AppScreen.ORDER_DETAIL
                loadOrderDetail(result.orderId)
            } catch (e: Exception) {
                Log.e(TAG, "Checkout error", e)
                showToast("Ошибка оформления заказа: ${extractApiErrorMessage(e)}")
            } finally {
                checkoutLoading = false
            }
        }
    }

    fun payOrder(orderId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                orderPaying = true
                val result = ApiClient.api.payOrder(token, orderId)

                showToast(result.message)
                loadOrderDetail(orderId)
                loadOrders()
            } catch (e: Exception) {
                Log.e(TAG, "Pay order error", e)
                showToast("Ошибка оплаты: ${extractApiErrorMessage(e)}")
            } finally {
                orderPaying = false
            }
        }
    }

    fun loadSellerOrders() {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerOrdersLoading = true
                sellerOrdersError = null
                sellerOrders = ApiClient.api.getSellerOrders(token)
            } catch (e: Exception) {
                Log.e(TAG, "Seller orders load error", e)
                sellerOrdersError = extractApiErrorMessage(e)
            } finally {
                sellerOrdersLoading = false
            }
        }
    }

    fun loadSellerOrderDetail(orderId: Long) {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerOrderDetailLoading = true
                sellerOrderDetailError = null
                selectedSellerOrderId = orderId
                sellerOrderDetail = ApiClient.api.getSellerOrderDetail(token, orderId)
            } catch (e: Exception) {
                Log.e(TAG, "Seller order detail load error", e)
                sellerOrderDetailError = extractApiErrorMessage(e)
            } finally {
                sellerOrderDetailLoading = false
            }
        }
    }

    fun sellerToAssembling(orderId: Long) {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerOrderActionLoading = true
                val result = ApiClient.api.sellerToAssembling(token, orderId)
                showToast(result.message)
                loadSellerOrderDetail(orderId)
                loadSellerOrders()
            } catch (e: Exception) {
                Log.e(TAG, "Seller to assembling error", e)
                showToast("Ошибка перевода в сборку: ${extractApiErrorMessage(e)}")
            } finally {
                sellerOrderActionLoading = false
            }
        }
    }

    fun sellerToReady(orderId: Long) {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerOrderActionLoading = true
                val result = ApiClient.api.sellerToReady(token, orderId)
                showToast(result.message)
                loadSellerOrderDetail(orderId)
                loadSellerOrders()
            } catch (e: Exception) {
                Log.e(TAG, "Seller to ready error", e)
                showToast("Ошибка перевода в готов: ${extractApiErrorMessage(e)}")
            } finally {
                sellerOrderActionLoading = false
            }
        }
    }

    fun sellerIssueOrder(orderId: Long, pickupCode: String) {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerOrderActionLoading = true
                val result = ApiClient.api.sellerIssueOrder(
                    bearerToken = token,
                    orderId = orderId,
                    request = MobileSellerIssueOrderRequest(
                        pickupCode = pickupCode
                    )
                )
                showToast(result.message)
                loadSellerOrderDetail(orderId)
                loadSellerOrders()
            } catch (e: Exception) {
                Log.e(TAG, "Seller issue error", e)
                showToast("Ошибка выдачи заказа: ${extractApiErrorMessage(e)}")
            } finally {
                sellerOrderActionLoading = false
            }
        }
    }

    fun sellerCancelOrder(orderId: Long) {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerOrderActionLoading = true
                val result = ApiClient.api.sellerCancelOrder(token, orderId)
                showToast(result.message)
                loadSellerOrderDetail(orderId)
                loadSellerOrders()
            } catch (e: Exception) {
                Log.e(TAG, "Seller cancel error", e)
                showToast("Ошибка отмены заказа: ${extractApiErrorMessage(e)}")
            } finally {
                sellerOrderActionLoading = false
            }
        }
    }

    fun loadSellerStocks() {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        viewModelScope.launch {
            try {
                sellerStocksLoading = true
                sellerStocksError = null

                val response = ApiClient.api.getSellerStocks(token)
                sellerStocksResponse = response

                val selectedStillExists = response.warehouseUsers.any {
                    it.id == sellerStockSelectedWarehouseUserId
                }

                if (!selectedStillExists) {
                    sellerStockSelectedWarehouseUserId = response.warehouseUsers.firstOrNull()?.id
                }

                if (sellerStockMailSubject.isBlank()) {
                    sellerStockMailSubject = response.defaultSubject
                }

                if (sellerStockMailBody.isBlank()) {
                    sellerStockMailBody = response.defaultBody
                }
            } catch (e: Exception) {
                Log.e(TAG, "Seller stocks load error", e)
                sellerStocksError = extractApiErrorMessage(e)
            } finally {
                sellerStocksLoading = false
            }
        }
    }

    fun selectSellerWarehouseUser(userId: Long) {
        sellerStockSelectedWarehouseUserId = userId
    }

    fun updateSellerStockMailSubject(value: String) {
        sellerStockMailSubject = value
    }

    fun updateSellerStockMailBody(value: String) {
        sellerStockMailBody = value
    }

    fun sendSellerWarehouseRequest() {
        val token = bearerTokenOrNull() ?: return
        if (!hasSellerAccess()) return

        val warehouseUserId = sellerStockSelectedWarehouseUserId
        if (warehouseUserId == null) {
            showToast("Выберите сотрудника склада")
            return
        }

        if (sellerStockMailSubject.isBlank()) {
            showToast("Тема обязательна")
            return
        }

        if (sellerStockMailBody.isBlank()) {
            showToast("Текст письма обязателен")
            return
        }

        viewModelScope.launch {
            try {
                sellerStockMailSending = true

                val result = ApiClient.api.sendSellerWarehouseRequest(
                    bearerToken = token,
                    request = MobileSellerWarehouseMailRequest(
                        warehouseUserId = warehouseUserId,
                        subject = sellerStockMailSubject.trim(),
                        body = sellerStockMailBody.trim()
                    )
                )

                showToast(result.message)
            } catch (e: Exception) {
                Log.e(TAG, "Seller warehouse request error", e)
                showToast("Ошибка отправки письма: ${extractApiErrorMessage(e)}")
            } finally {
                sellerStockMailSending = false
            }
        }
    }

    fun loadMonthlyDiscountCategories() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                monthlyDiscountLoading = true
                monthlyDiscountError = null
                val response = ApiClient.api.getMonthlyDiscountCategories(token)
                monthlyDiscountCategories = response.categories
            } catch (e: Exception) {
                Log.e(TAG, "Monthly discount load error", e)
                monthlyDiscountError = extractApiErrorMessage(e)
            } finally {
                monthlyDiscountLoading = false
            }
        }
    }

    fun chooseMonthlyDiscountCategory(offerItemId: Long) {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                monthlyDiscountSaving = true

                val result = ApiClient.api.chooseMonthlyDiscountCategory(
                    bearerToken = token,
                    request = MobileChooseMonthlyDiscountRequest(offerItemId)
                )

                showToast(result.message)
                loadMonthlyDiscountCategories()
                resetMenuState()
                loadMenu()
            } catch (e: Exception) {
                Log.e(TAG, "Monthly discount save error", e)
                showToast("Ошибка сохранения выбора: ${extractApiErrorMessage(e)}")
            } finally {
                monthlyDiscountSaving = false
            }
        }
    }

    fun loadNotifications(
        markReadAfterLoad: Boolean = false,
        notifyOnNew: Boolean = false
    ) {
        if (!isLoggedIn) return

        viewModelScope.launch {
            loadNotificationsInternal(
                markReadAfterLoad = markReadAfterLoad,
                notifyOnNew = notifyOnNew
            )
        }
    }

    fun clearReadNotifications() {
        val token = bearerTokenOrNull() ?: return

        viewModelScope.launch {
            try {
                ApiClient.api.clearReadNotifications(token)
                loadNotificationsInternal(
                    markReadAfterLoad = false,
                    notifyOnNew = false
                )
                showToast("Прочитанные уведомления очищены")
            } catch (e: Exception) {
                Log.e(TAG, "Clear notifications error", e)
                showToast("Ошибка очистки уведомлений: ${extractApiErrorMessage(e)}")
            }
        }
    }

    fun logout() {
        stopNotificationsPolling()
        sessionManager.clear()

        isLoggedIn = false
        fullName = ""
        email = ""
        roles = emptyList()
        currentBuffetId = null
        screen = AppScreen.HOME

        resetMenuState()
        resetCartState()
        resetComboState()
        resetOrderState()
        resetSellerOrderState()
        resetSellerStockState()
        resetMonthlyDiscountState()
        resetNotificationState()

        buffets = emptyList()
        buffetsLoading = false
        changingBuffet = false
        loginErrorText = null

        showToast("Вы вышли из аккаунта")
    }

    private suspend fun loadNotificationsInternal(
        markReadAfterLoad: Boolean,
        notifyOnNew: Boolean
    ) {
        val token = bearerTokenOrNull() ?: return
        if (notificationsLoading) return

        try {
            notificationsLoading = true
            notificationsError = null

            var response = ApiClient.api.getNotifications(token)

            if (notifyOnNew) {
                processFreshNotifications(response.items)
            }

            notifications = response.items
            notificationsUnreadCount = response.unreadCount

            if (markReadAfterLoad && response.unreadCount > 0) {
                ApiClient.api.readAllNotifications(token)
                response = ApiClient.api.getNotifications(token)
                notifications = response.items
                notificationsUnreadCount = response.unreadCount
            }
        } catch (e: Exception) {
            Log.e(TAG, "Notifications load error", e)
            notificationsError = extractApiErrorMessage(e)
        } finally {
            notificationsLoading = false
        }
    }

    private fun startNotificationsPolling() {
        stopNotificationsPolling()

        notificationsPollingJob = viewModelScope.launch {
            loadNotificationsInternal(
                markReadAfterLoad = false,
                notifyOnNew = true
            )

            while (isActive && isLoggedIn) {
                delay(NOTIFICATIONS_POLL_INTERVAL_MS)
                loadNotificationsInternal(
                    markReadAfterLoad = false,
                    notifyOnNew = true
                )
            }
        }
    }

    private fun stopNotificationsPolling() {
        notificationsPollingJob?.cancel()
        notificationsPollingJob = null
    }

    private fun processFreshNotifications(items: List<MobileNotificationItemDto>) {
        val unread = items
            .filter { !it.isRead }
            .sortedBy { it.id }

        if (unread.isEmpty()) return

        val newestUnreadId = unread.maxOf { it.id }
        val previousObservedId = lastObservedUnreadNotificationId

        if (previousObservedId == null) {
            lastObservedUnreadNotificationId = newestUnreadId
            return
        }

        unread
            .filter { it.id > previousObservedId }
            .forEach { showSystemNotification(it) }

        if (newestUnreadId > previousObservedId) {
            lastObservedUnreadNotificationId = newestUnreadId
        }
    }

    private fun showSystemNotification(item: MobileNotificationItemDto) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) return
        }

        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            appContext,
            item.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = item.message.ifBlank { item.title }

        val notification = NotificationCompat.Builder(
            appContext,
            MainActivity.ORDER_READY_CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(item.title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(appContext)
            .notify(item.id.toInt(), notification)
    }

    private fun saveSession(
        token: String,
        me: MobileUserDto,
        forcedBuffetId: Long? = null
    ) {
        val actualBuffetId = forcedBuffetId ?: me.defaultBuffetId

        sessionManager.saveAuth(
            accessToken = token,
            fullName = me.fullName,
            email = me.email,
            roles = me.roles,
            defaultBuffetId = actualBuffetId
        )

        fullName = me.fullName
        email = me.email
        roles = me.roles
        currentBuffetId = actualBuffetId
    }

    private fun resetMenuState() {
        search = ""
        selectedCategoryId = null
        menuCategories = emptyList()
        menuItems = emptyList()
        menuLoading = false
        menuError = null

        recommendedItems = emptyList()
        showRecommendations = false
        addingRecommendedProductId = null
    }

    private fun resetCartState() {
        cart = null
        cartLoading = false
        cartError = null
    }

    private fun resetComboState() {
        combos = emptyList()
        combosLoading = false
        combosError = null
        selectedComboId = null
        comboDetail = null
        comboDetailLoading = false
        comboDetailError = null
    }

    private fun resetOrderState() {
        checkoutLoading = false
        orders = emptyList()
        ordersLoading = false
        ordersError = null
        selectedOrderId = null
        orderDetail = null
        orderDetailLoading = false
        orderDetailError = null
        orderPaying = false
        orderReceipt = null
        orderReceiptLoading = false
        orderReceiptError = null
    }

    private fun resetSellerOrderState() {
        sellerOrders = emptyList()
        sellerOrdersLoading = false
        sellerOrdersError = null
        selectedSellerOrderId = null
        sellerOrderDetail = null
        sellerOrderDetailLoading = false
        sellerOrderDetailError = null
        sellerOrderActionLoading = false
    }

    private fun resetSellerStockState() {
        sellerStocksResponse = null
        sellerStocksLoading = false
        sellerStocksError = null
        sellerStockSelectedWarehouseUserId = null
        sellerStockMailSubject = ""
        sellerStockMailBody = ""
        sellerStockMailSending = false
    }

    private fun resetMonthlyDiscountState() {
        monthlyDiscountCategories = emptyList()
        monthlyDiscountLoading = false
        monthlyDiscountSaving = false
        monthlyDiscountError = null
    }

    private fun resetNotificationState() {
        notifications = emptyList()
        notificationsLoading = false
        notificationsError = null
        notificationsUnreadCount = 0L
        lastObservedUnreadNotificationId = null
    }

    private fun hasBuyerAccess(): Boolean {
        return roles.any {
            it.equals("buyer", ignoreCase = true)
        }
    }

    private fun hasSellerAccess(): Boolean {
        return roles.any {
            it.equals("seller", ignoreCase = true) ||
                    it.equals("buffet_admin", ignoreCase = true)
        }
    }

    private fun logoutBecauseBlocked() {
        stopNotificationsPolling()
        sessionManager.clear()

        isLoggedIn = false
        fullName = ""
        email = ""
        roles = emptyList()
        currentBuffetId = null
        screen = AppScreen.HOME

        resetMenuState()
        resetCartState()
        resetComboState()
        resetOrderState()
        resetSellerOrderState()
        resetSellerStockState()
        resetMonthlyDiscountState()
        resetNotificationState()

        buffets = emptyList()
        buffetsLoading = false
        changingBuffet = false

        loginErrorText = "Ваш аккаунт заблокирован. Обратитесь к администратору."

        showToast(loginErrorText ?: "Ваш аккаунт заблокирован")
    }

    private fun isBlockedApiError(error: Throwable): Boolean {
        if (error is HttpException && error.code() == 403) {
            val body = try {
                error.response()?.errorBody()?.string().orEmpty()
            } catch (_: Exception) {
                ""
            }

            return body.contains("blocked", ignoreCase = true)
                    || body.contains("user_blocked", ignoreCase = true)
                    || body.contains("USER_BLOCKED", ignoreCase = true)
                    || body.contains("заблок", ignoreCase = true)
                    || body.isBlank()
                    || body.contains("Forbidden", ignoreCase = true)
        }

        val message = error.message.orEmpty()

        return message.contains("blocked", ignoreCase = true)
                || message.contains("user_blocked", ignoreCase = true)
                || message.contains("USER_BLOCKED", ignoreCase = true)
                || message.contains("заблок", ignoreCase = true)
    }

    private fun bearerTokenOrNull(): String? {
        val token = sessionManager.getAccessToken()
        return if (token.isNullOrBlank()) null else "Bearer $token"
    }

    private fun extractApiErrorMessage(e: Throwable): String {
        if (isBlockedApiError(e)) {
            logoutBecauseBlocked()
            return loginErrorText ?: "Ваш аккаунт заблокирован. Обратитесь к администратору."
        }

        return when (e) {
            is HttpException -> {
                val body = try {
                    e.response()?.errorBody()?.string()?.trim()
                } catch (_: Exception) {
                    null
                }

                when {
                    !body.isNullOrBlank() -> body
                    else -> "HTTP ${e.code()}"
                }
            }

            else -> e.message ?: "Неизвестная ошибка"
        }
    }

    private fun showToast(message: String, duration: Int = Toast.LENGTH_LONG) {
        Toast.makeText(appContext, message, duration).show()
    }

    override fun onCleared() {
        stopNotificationsPolling()
        super.onCleared()
    }
}