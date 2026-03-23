package com.evelolvetech.momproj.features.mom.store.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ProductResponseModel(
    val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val status: String,
    val defaultSellerId: String,
    val categoryIds: List<String> = emptyList(),
    val minSessionsToPurchase: Int = 0,
    val averageRating: Double = 0.0,
    val ratingCount: Int = 0,
    val createdAt: Long = 0
)

@Serializable
data class CategoryResponseModel(
    val id: String,
    val name: String,
    val slug: String,
    val createdAt: Long = 0
)

@Serializable
data class SkuOfferResponseModel(
    val id: String,
    val skuId: String,
    val sellerId: String,
    val listPrice: Double,
    val salePrice: Double,
    val currency: String = "USD",
    val isActive: Boolean = true
)

@Serializable
data class CartResponseModel(
    val id: String,
    val momId: String,
    val items: List<CartItemResponseModel> = emptyList(),
    val totalItems: Int = 0,
    val totalPrice: Double = 0.0,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)

@Serializable
data class CartItemResponseModel(
    val skuId: String,
    val qty: Int,
    val priceSnapshot: Double,
    val offerId: String,
    val productName: String = "",
    val skuTitle: String = "",
    val addedAt: Long = 0
)

@Serializable
data class AddToCartRequestModel(
    val skuId: String,
    val offerId: String,
    val qty: Int = 1
)

@Serializable
data class UpdateCartItemRequestModel(
    val qty: Int
)

@Serializable
data class OrderResponseModel(
    val id: String,
    val orderNo: String,
    val momId: String,
    val status: String,
    val currency: String = "USD",
    val subtotal: Double,
    val grandTotal: Double,
    val items: List<OrderItemResponseModel> = emptyList(),
    val createdAt: Long = 0
)

@Serializable
data class OrderItemResponseModel(
    val skuId: String,
    val productId: String,
    val qty: Int,
    val unitPrice: Double,
    val lineTotal: Double,
    val productName: String = ""
)
