package com.evelolvetech.momproj.features.mom.store.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.store.data.models.*
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

interface IRemoteStoreDataSource {
    suspend fun getProducts(page: Int = 0, size: Int = 20): Result<List<ProductResponseModel>>
    suspend fun getProductsByCategory(categoryId: String): Result<List<ProductResponseModel>>
    suspend fun searchProducts(query: String): Result<List<ProductResponseModel>>
    suspend fun getCategories(): Result<List<CategoryResponseModel>>
    suspend fun getCart(): Result<CartResponseModel>
    suspend fun addToCart(skuId: String, offerId: String, qty: Int): Result<CartResponseModel>
    suspend fun updateCartItem(skuId: String, qty: Int): Result<CartResponseModel>
    suspend fun removeCartItem(skuId: String): Result<Unit>
    suspend fun clearCart(): Result<Unit>
    suspend fun placeOrderFromCart(): Result<OrderResponseModel>
    suspend fun getOrders(): Result<List<OrderResponseModel>>
}

class KtorRemoteStoreDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemoteStoreDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun getProducts(page: Int, size: Int): Result<List<ProductResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Products.ALL}?page=$page&size=$size")
            val baseResponse = response.body<BaseResponse<List<ProductResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load products")
        }

    override suspend fun getProductsByCategory(categoryId: String): Result<List<ProductResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Products.byCategory(categoryId)}")
            val baseResponse = response.body<BaseResponse<List<ProductResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load products")
        }

    override suspend fun searchProducts(query: String): Result<List<ProductResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Products.SEARCH}?q=$query")
            val baseResponse = response.body<BaseResponse<List<ProductResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Search failed")
        }

    override suspend fun getCategories(): Result<List<CategoryResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Categories.ALL}")
            val baseResponse = response.body<BaseResponse<List<CategoryResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load categories")
        }

    override suspend fun getCart(): Result<CartResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Cart.GET}")
            val baseResponse = response.body<BaseResponse<CartResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load cart")
        }

    override suspend fun addToCart(skuId: String, offerId: String, qty: Int): Result<CartResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Cart.ADD}") {
                contentType(ContentType.Application.Json)
                setBody(AddToCartRequestModel(skuId = skuId, offerId = offerId, qty = qty))
            }
            val baseResponse = response.body<BaseResponse<CartResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Add to cart failed")
        }

    override suspend fun updateCartItem(skuId: String, qty: Int): Result<CartResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.put("$baseUrl${ApiEndpoints.Cart.updateItem(skuId)}") {
                contentType(ContentType.Application.Json)
                setBody(UpdateCartItemRequestModel(qty = qty))
            }
            val baseResponse = response.body<BaseResponse<CartResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Update failed")
        }

    override suspend fun removeCartItem(skuId: String): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.delete("$baseUrl${ApiEndpoints.Cart.removeItem(skuId)}")
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Remove failed")
        }

    override suspend fun clearCart(): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.delete("$baseUrl${ApiEndpoints.Cart.CLEAR}")
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Clear failed")
        }

    override suspend fun placeOrderFromCart(): Result<OrderResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Orders.FROM_CART}")
            val baseResponse = response.body<BaseResponse<OrderResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Order failed")
        }

    override suspend fun getOrders(): Result<List<OrderResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Orders.ALL}")
            val baseResponse = response.body<BaseResponse<List<OrderResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load orders")
        }
}
