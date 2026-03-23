package com.evelolvetech.momproj.features.mom.store.domain.repositories

import com.evelolvetech.momproj.features.mom.store.domain.models.*

interface IStoreRepository {
    suspend fun getProducts(page: Int = 0): Result<List<ProductDomainModel>>
    suspend fun getProductsByCategory(categoryId: String): Result<List<ProductDomainModel>>
    suspend fun searchProducts(query: String): Result<List<ProductDomainModel>>
    suspend fun getCategories(): Result<List<CategoryDomainModel>>
    suspend fun getCart(): Result<CartDomainModel>
    suspend fun addToCart(skuId: String, offerId: String, qty: Int): Result<CartDomainModel>
    suspend fun updateCartItem(skuId: String, qty: Int): Result<CartDomainModel>
    suspend fun removeCartItem(skuId: String): Result<Unit>
    suspend fun clearCart(): Result<Unit>
    suspend fun placeOrderFromCart(): Result<OrderDomainModel>
    suspend fun getOrders(): Result<List<OrderDomainModel>>
}
