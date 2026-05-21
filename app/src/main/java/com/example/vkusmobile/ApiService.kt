package com.example.vkusmobile

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface ApiService {

    @POST("api/mobile/auth/google")
    suspend fun authWithGoogleRaw(
        @Body request: GoogleTokenRequest
    ): Response<MobileAuthResponse>

    @GET("api/mobile/me")
    suspend fun getMe(
        @Header("Authorization") bearerToken: String
    ): MobileUserDto

    @GET("api/mobile/menu")
    suspend fun getMenu(
        @Header("Authorization") bearerToken: String,
        @Query("q") q: String? = null,
        @Query("categoryId") categoryId: Long? = null
    ): MobileMenuResponse

    @GET("api/mobile/buffets")
    suspend fun getBuffets(
        @Header("Authorization") bearerToken: String
    ): List<MobileBuffetOptionDto>

    @POST("api/mobile/buffet/select")
    suspend fun selectBuffet(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileSelectBuffetRequest
    ): MobileAuthResponse

    @GET("api/mobile/cart")
    suspend fun getCart(
        @Header("Authorization") bearerToken: String
    ): MobileCartResponse

    @POST("api/mobile/cart/add")
    suspend fun addToCart(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileAddToCartRequest
    ): MobileCartActionResponse

    @POST("api/mobile/cart/update-qty")
    suspend fun updateCartQty(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileUpdateCartQtyRequest
    ): MobileCartActionResponse

    @POST("api/mobile/cart/remove")
    suspend fun removeCartItem(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileRemoveCartItemRequest
    ): MobileCartActionResponse

    @POST("api/mobile/cart/remove-combo")
    suspend fun removeCartCombo(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileRemoveCartComboRequest
    ): MobileCartActionResponse

    @GET("api/mobile/combos")
    suspend fun getCombos(
        @Header("Authorization") bearerToken: String
    ): MobileComboListResponse

    @GET("api/mobile/combos/{comboId}")
    suspend fun getComboDetail(
        @Header("Authorization") bearerToken: String,
        @Path("comboId") comboId: Long
    ): MobileComboDetailResponse

    @POST("api/mobile/combos/{comboId}/add-to-cart")
    suspend fun addComboToCart(
        @Header("Authorization") bearerToken: String,
        @Path("comboId") comboId: Long,
        @Body request: MobileAddComboToCartRequest
    ): MobileCartActionResponse
    @POST("api/mobile/orders/checkout")
    suspend fun checkout(
        @Header("Authorization") bearerToken: String
    ): MobileCheckoutResponse

    @GET("api/mobile/orders/my")
    suspend fun getMyOrders(
        @Header("Authorization") bearerToken: String
    ): List<MobileOrderSummaryDto>

    @GET("api/mobile/orders/{orderId}")
    suspend fun getOrderDetail(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobileOrderDetailResponse

    @GET("api/mobile/orders/{orderId}/receipt")
    suspend fun getOrderReceipt(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobileOrderReceiptResponse

    @POST("api/mobile/orders/{orderId}/pay")
    suspend fun payOrder(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobilePayOrderResponse
    @GET("api/mobile/monthly-discount/categories")
    suspend fun getMonthlyDiscountCategories(
        @Header("Authorization") bearerToken: String
    ): MobileMonthlyDiscountResponse

    @POST("api/mobile/monthly-discount/choose")
    suspend fun chooseMonthlyDiscountCategory(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileChooseMonthlyDiscountRequest
    ): MobileChooseMonthlyDiscountResponse
    @GET("api/mobile/products/{productId}/recommendations")
    suspend fun getRecommendations(
        @Header("Authorization") bearerToken: String,
        @Path("productId") productId: Long
    ): List<MobileRecommendedProductDto>
    @GET("api/mobile/notifications")
    suspend fun getNotifications(
        @Header("Authorization") bearerToken: String
    ): MobileNotificationsResponse

    @POST("api/mobile/notifications/read-all")
    suspend fun readAllNotifications(
        @Header("Authorization") bearerToken: String
    ): MobileNotificationActionResponse

    @POST("api/mobile/notifications/clear-read")
    suspend fun clearReadNotifications(
        @Header("Authorization") bearerToken: String
    ): MobileNotificationActionResponse

    @GET("api/mobile/seller/orders")
    suspend fun getSellerOrders(
        @Header("Authorization") bearerToken: String
    ): List<MobileSellerOrderSummaryDto>

    @GET("api/mobile/seller/orders/{orderId}")
    suspend fun getSellerOrderDetail(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobileSellerOrderDetailResponse

    @POST("api/mobile/seller/orders/{orderId}/assembling")
    suspend fun sellerToAssembling(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobileSellerOrderActionResponse

    @POST("api/mobile/seller/orders/{orderId}/ready")
    suspend fun sellerToReady(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobileSellerOrderActionResponse

    @POST("api/mobile/seller/orders/{orderId}/issue")
    suspend fun sellerIssueOrder(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long,
        @Body request: MobileSellerIssueOrderRequest
    ): MobileSellerOrderActionResponse

    @POST("api/mobile/seller/orders/{orderId}/cancel")
    suspend fun sellerCancelOrder(
        @Header("Authorization") bearerToken: String,
        @Path("orderId") orderId: Long
    ): MobileSellerOrderActionResponse

    @GET("api/mobile/seller/stocks")
    suspend fun getSellerStocks(
        @Header("Authorization") bearerToken: String
    ): MobileSellerStocksResponse

    @POST("api/mobile/seller/stocks/request-warehouse")
    suspend fun sendSellerWarehouseRequest(
        @Header("Authorization") bearerToken: String,
        @Body request: MobileSellerWarehouseMailRequest
    ): MobileSellerWarehouseMailResponse
}