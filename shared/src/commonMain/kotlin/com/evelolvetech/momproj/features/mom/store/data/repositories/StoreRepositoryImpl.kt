package com.evelolvetech.momproj.features.mom.store.data.repositories

import com.evelolvetech.momproj.features.mom.store.data.datasources.remote.IRemoteStoreDataSource
import com.evelolvetech.momproj.features.mom.store.data.models.*
import com.evelolvetech.momproj.features.mom.store.domain.models.*
import com.evelolvetech.momproj.features.mom.store.domain.repositories.IStoreRepository

class StoreRepositoryImpl(
    private val remoteDataSource: IRemoteStoreDataSource
) : IStoreRepository {

    override suspend fun getProducts(page: Int) =
        remoteDataSource.getProducts(page).map { it.map { p -> p.toDomain() } }

    override suspend fun getProductsByCategory(categoryId: String) =
        remoteDataSource.getProductsByCategory(categoryId).map { it.map { p -> p.toDomain() } }

    override suspend fun searchProducts(query: String) =
        remoteDataSource.searchProducts(query).map { it.map { p -> p.toDomain() } }

    override suspend fun getCategories() =
        remoteDataSource.getCategories().map { it.map { c -> CategoryDomainModel(c.id, c.name, c.slug) } }

    override suspend fun getCart() = remoteDataSource.getCart().map { it.toDomain() }

    override suspend fun addToCart(skuId: String, offerId: String, qty: Int) =
        remoteDataSource.addToCart(skuId, offerId, qty).map { it.toDomain() }

    override suspend fun updateCartItem(skuId: String, qty: Int) =
        remoteDataSource.updateCartItem(skuId, qty).map { it.toDomain() }

    override suspend fun removeCartItem(skuId: String) = remoteDataSource.removeCartItem(skuId)

    override suspend fun clearCart() = remoteDataSource.clearCart()

    override suspend fun placeOrderFromCart() = remoteDataSource.placeOrderFromCart().map { it.toDomain() }

    override suspend fun getOrders() =
        remoteDataSource.getOrders().map { it.map { o -> o.toDomain() } }
}

private fun ProductResponseModel.toDomain() = ProductDomainModel(
    id = id, name = name, slug = slug, description = description, status = status,
    categoryIds = categoryIds, minSessionsToPurchase = minSessionsToPurchase,
    averageRating = averageRating, ratingCount = ratingCount
)

private fun CartResponseModel.toDomain() = CartDomainModel(
    id = id, momId = momId, totalItems = totalItems, totalPrice = totalPrice,
    items = items.map { CartItemDomainModel(it.skuId, it.qty, it.priceSnapshot, it.offerId, it.productName, it.skuTitle) }
)

private fun OrderResponseModel.toDomain() = OrderDomainModel(
    id = id, orderNo = orderNo, status = status, currency = currency,
    subtotal = subtotal, grandTotal = grandTotal, createdAt = createdAt,
    items = items.map { OrderItemDomainModel(it.skuId, it.productName, it.qty, it.unitPrice, it.lineTotal) }
)
