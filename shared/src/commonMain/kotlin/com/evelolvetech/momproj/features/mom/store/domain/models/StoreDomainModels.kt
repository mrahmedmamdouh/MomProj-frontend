package com.evelolvetech.momproj.features.mom.store.domain.models

data class ProductDomainModel(
    val id: String, val name: String, val slug: String, val description: String,
    val status: String, val categoryIds: List<String>, val minSessionsToPurchase: Int,
    val averageRating: Double, val ratingCount: Int
)

data class CategoryDomainModel(val id: String, val name: String, val slug: String)

data class CartDomainModel(
    val id: String, val momId: String, val items: List<CartItemDomainModel>,
    val totalItems: Int, val totalPrice: Double
)

data class CartItemDomainModel(
    val skuId: String, val qty: Int, val priceSnapshot: Double,
    val offerId: String, val productName: String, val skuTitle: String
)

data class OrderDomainModel(
    val id: String, val orderNo: String, val status: String, val currency: String,
    val subtotal: Double, val grandTotal: Double,
    val items: List<OrderItemDomainModel>, val createdAt: Long
)

data class OrderItemDomainModel(
    val skuId: String, val productName: String, val qty: Int,
    val unitPrice: Double, val lineTotal: Double
)
