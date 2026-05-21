package com.example.vkusmobile

data class GoogleTokenRequest(
    val idToken: String
)

data class MobileUserDto(
    val id: Long,
    val email: String,
    val fullName: String,
    val status: String,
    val defaultBuffetId: Long?,
    val roles: List<String>
)

data class MobileAuthResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresInSeconds: Long,
    val user: MobileUserDto
)

data class MobileMenuCategoryDto(
    val id: Long,
    val name: String
)

data class MobileMenuItemDto(
    val productId: Long,
    val name: String,
    val description: String?,
    val categoryName: String?,
    val basePrice: Double,
    val finalPrice: Double,
    val promoPercent: Double?,
    val promoText: String?,
    val monthlyPercent: Double?,
    val monthlyText: String?,
    val batchPercent: Double?,
    val batchText: String?,
    val stockQty: Long,
    val available: Boolean,
    val hasImage: Boolean,
    val imageUrl: String?
)

data class MobileBuffetOptionDto(
    val id: Long,
    val label: String
)

data class MobileSelectBuffetRequest(
    val buffetId: Long
)

data class MobileMenuResponse(
    val buffetId: Long,
    val q: String?,
    val categoryId: Long?,
    val categories: List<MobileMenuCategoryDto>,
    val items: List<MobileMenuItemDto>
)

data class MobileAddToCartRequest(
    val productId: Long,
    val qty: Int = 1
)

data class MobileCartActionResponse(
    val success: Boolean,
    val message: String
)

data class MobileCartItemDto(
    val cartItemId: Long,
    val productId: Long,
    val name: String,
    val imageUrl: String?,
    val unitPrice: Double,
    val qty: Int,
    val lineTotal: Double
)

data class MobileCartComboSelectionDto(
    val slotName: String,
    val productName: String,
    val extraPrice: Double?
)

data class MobileCartComboDto(
    val cartComboId: Long,
    val comboTemplateId: Long,
    val comboName: String,
    val unitPrice: Double,
    val qty: Int,
    val lineTotal: Double,
    val items: List<MobileCartComboSelectionDto>
)

data class MobileCartResponse(
    val items: List<MobileCartItemDto>,
    val comboItems: List<MobileCartComboDto>,
    val totalItems: Int,
    val totalAmount: Double
)

data class MobileUpdateCartQtyRequest(
    val cartItemId: Long,
    val qty: Int
)

data class MobileRemoveCartItemRequest(
    val cartItemId: Long
)

data class MobileRemoveCartComboRequest(
    val cartComboId: Long
)

data class MobileComboSummaryDto(
    val id: Long,
    val name: String,
    val basePrice: Double,
    val imageUrl: String?
)

data class MobileComboListResponse(
    val buffetId: Long,
    val combos: List<MobileComboSummaryDto>
)

data class MobileComboSlotOptionDto(
    val productId: Long,
    val name: String,
    val imageUrl: String?,
    val extraPrice: Double?
)

data class MobileComboSlotDto(
    val slotId: Long,
    val name: String,
    val requiredQty: Int,
    val sortOrder: Int,
    val options: List<MobileComboSlotOptionDto>
)

data class MobileComboDetailResponse(
    val comboId: Long,
    val name: String,
    val basePrice: Double,
    val imageUrl: String?,
    val slots: List<MobileComboSlotDto>
)

data class MobileComboSelectionDto(
    val slotId: Long,
    val productId: Long
)

data class MobileAddComboToCartRequest(
    val qty: Int = 1,
    val selections: List<MobileComboSelectionDto>
)
data class MobileCheckoutResponse(
    val success: Boolean,
    val message: String,
    val orderId: Long
)

data class MobileOrderSummaryDto(
    val orderId: Long,
    val status: String,
    val createdAt: String?,
    val finalAmount: Double,
    val pickupCode: String?,
    val pickupCodeExpiresAt: String?,
    val paymentStatus: String?
)

data class MobileOrderItemDto(
    val orderItemId: Long,
    val productId: Long,
    val productName: String,
    val qty: Int,
    val unitPrice: Double?,
    val discountAmount: Double?,
    val finalLineAmount: Double?
)

data class MobileOrderComboItemDto(
    val slotName: String,
    val productName: String,
    val qty: Int,
    val extraPrice: Double?
)

data class MobileOrderComboDto(
    val orderComboId: Long,
    val comboName: String,
    val qty: Int,
    val comboPriceSnapshot: Double?,
    val items: List<MobileOrderComboItemDto>
)

data class MobileOrderDetailResponse(
    val orderId: Long,
    val status: String,
    val createdAt: String?,
    val totalAmount: Double?,
    val discountAmount: Double?,
    val finalAmount: Double?,
    val pickupCode: String?,
    val pickupCodeExpiresAt: String?,
    val paymentStatus: String?,
    val paymentProvider: String?,
    val items: List<MobileOrderItemDto>,
    val combos: List<MobileOrderComboDto>
)

data class MobileOrderReceiptItemDto(
    val name: String,
    val qty: Int,
    val unitPrice: Double?,
    val discountAmount: Double?,
    val finalAmount: Double?
)

data class MobileOrderReceiptComboItemDto(
    val slotName: String,
    val productName: String,
    val qty: Int,
    val extraPriceSnapshot: Double?
)

data class MobileOrderReceiptComboDto(
    val comboName: String,
    val qty: Int,
    val comboPriceSnapshot: Double?,
    val items: List<MobileOrderReceiptComboItemDto>
)

data class MobileOrderReceiptResponse(
    val orderId: Long,
    val receiptNumber: String,
    val createdAt: String?,
    val paidAt: String?,
    val buyerName: String?,
    val buyerEmail: String?,
    val buffetName: String?,
    val pickupCode: String?,
    val totalAmount: Double?,
    val discountAmount: Double?,
    val finalAmount: Double?,
    val paymentStatus: String?,
    val paymentProvider: String?,
    val items: List<MobileOrderReceiptItemDto>,
    val combos: List<MobileOrderReceiptComboDto>
)

data class MobilePayOrderResponse(
    val success: Boolean,
    val message: String,
    val paymentStatus: String?
)
data class MobileMonthlyDiscountCategoryDto(
    val offerItemId: Long,
    val categoryId: Long,
    val categoryName: String,
    val percent: Double?,
    val selected: Boolean
)

data class MobileMonthlyDiscountResponse(
    val buffetId: Long,
    val year: Int,
    val month: Int,
    val categories: List<MobileMonthlyDiscountCategoryDto>
)

data class MobileChooseMonthlyDiscountRequest(
    val offerItemId: Long
)

data class MobileChooseMonthlyDiscountResponse(
    val success: Boolean,
    val message: String
)
data class MobileRecommendedProductDto(
    val productId: Long,
    val name: String,
    val description: String?,
    val categoryName: String?,
    val basePrice: Double?,
    val finalPrice: Double?,
    val promoPercent: Double?,
    val promoText: String?,
    val monthlyPercent: Double?,
    val monthlyText: String?,
    val batchPercent: Double?,
    val batchText: String?,
    val hasImage: Boolean
)
data class MobileNotificationItemDto(
    val id: Long,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: String?,
    val orderId: Long?
)

data class MobileNotificationsResponse(
    val unreadCount: Long,
    val items: List<MobileNotificationItemDto>
)

data class MobileNotificationActionResponse(
    val success: Boolean,
    val message: String,
    val affectedCount: Int
)

data class MobileSellerOrderSummaryDto(
    val orderId: Long,
    val buyerName: String,
    val status: String,
    val createdAt: String?,
    val finalAmount: Double,
    val paymentStatus: String?,
    val canToAssembling: Boolean,
    val canToReady: Boolean,
    val canIssue: Boolean,
    val canCancel: Boolean
)

data class MobileSellerOrderDetailResponse(
    val orderId: Long,
    val buyerName: String,
    val buyerEmail: String?,
    val status: String,
    val createdAt: String?,
    val totalAmount: Double?,
    val discountAmount: Double?,
    val finalAmount: Double?,
    val pickupCodeExpiresAt: String?,
    val paymentStatus: String?,
    val paymentProvider: String?,
    val items: List<MobileOrderItemDto>,
    val combos: List<MobileOrderComboDto>,
    val canToAssembling: Boolean,
    val canToReady: Boolean,
    val canIssue: Boolean,
    val canCancel: Boolean
)

data class MobileSellerOrderActionResponse(
    val success: Boolean,
    val message: String,
    val orderId: Long,
    val newStatus: String
)

data class MobileSellerIssueOrderRequest(
    val pickupCode: String
)
data class MobileSellerStockRowDto(
    val productId: Long,
    val name: String,
    val basePrice: Double,
    val qty: Long,
    val available: Boolean
)

data class MobileWarehouseUserDto(
    val id: Long,
    val fullName: String,
    val email: String,
    val label: String
)

data class MobileSellerStocksResponse(
    val buffetId: Long,
    val buffetName: String,
    val rows: List<MobileSellerStockRowDto>,
    val warehouseUsers: List<MobileWarehouseUserDto>,
    val defaultSubject: String,
    val defaultBody: String
)

data class MobileSellerWarehouseMailRequest(
    val warehouseUserId: Long,
    val subject: String,
    val body: String
)

data class MobileSellerWarehouseMailResponse(
    val success: Boolean,
    val message: String
)