package com.evelolvetech.momproj.features.mom.store.presentation

import com.evelolvetech.momproj.features.mom.store.domain.models.*
import com.evelolvetech.momproj.features.mom.store.domain.repositories.IStoreRepository
import com.evelolvetech.momproj.presentation.base.*

data class StoreUiState(
    val isLoading: Boolean = false,
    val products: List<ProductDomainModel> = emptyList(),
    val categories: List<CategoryDomainModel> = emptyList(),
    val selectedCategory: CategoryDomainModel? = null,
    val searchQuery: String = "",
    val cart: CartDomainModel? = null,
    val cartItemCount: Int = 0,
    val error: String? = null,
    val snackbarMessage: String? = null
) : UiState()

sealed class StoreEvent : Event() {
    data object LoadProducts : StoreEvent()
    data object LoadCategories : StoreEvent()
    data object LoadCart : StoreEvent()
    data class SelectCategory(val category: CategoryDomainModel?) : StoreEvent()
    data class SearchProducts(val query: String) : StoreEvent()
    data class AddToCart(val skuId: String, val offerId: String, val qty: Int) : StoreEvent()
    data object DismissSnackbar : StoreEvent()
}

sealed class StoreEffect : Effect() {
    data class AddedToCart(val productName: String) : StoreEffect()
}

class StoreViewModel(
    private val storeRepository: IStoreRepository
) : BaseViewModel<StoreUiState, StoreEffect, StoreEvent>(
    initialState = StoreUiState()
) {

    override fun handleEvent(event: StoreEvent) {
        when (event) {
            is StoreEvent.LoadProducts -> loadProducts()
            is StoreEvent.LoadCategories -> loadCategories()
            is StoreEvent.LoadCart -> loadCart()
            is StoreEvent.SelectCategory -> selectCategory(event.category)
            is StoreEvent.SearchProducts -> searchProducts(event.query)
            is StoreEvent.AddToCart -> addToCart(event.skuId, event.offerId, event.qty)
            is StoreEvent.DismissSnackbar -> updateState(currentState.copy(snackbarMessage = null))
        }
    }

    private fun loadProducts() {
        updateState(currentState.copy(isLoading = true, error = null))
        launchCoroutine {
            storeRepository.getProducts()
                .onSuccess { products -> updateState(currentState.copy(isLoading = false, products = products)) }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun loadCategories() {
        launchCoroutine {
            storeRepository.getCategories()
                .onSuccess { categories -> updateState(currentState.copy(categories = categories)) }
                .onFailure { }
        }
    }

    private fun loadCart() {
        launchCoroutine {
            storeRepository.getCart()
                .onSuccess { cart -> updateState(currentState.copy(cart = cart, cartItemCount = cart.totalItems)) }
                .onFailure { }
        }
    }

    private fun selectCategory(category: CategoryDomainModel?) {
        updateState(currentState.copy(isLoading = true, selectedCategory = category))
        launchCoroutine {
            val result = if (category != null) {
                storeRepository.getProductsByCategory(category.id)
            } else {
                storeRepository.getProducts()
            }
            result.onSuccess { products -> updateState(currentState.copy(isLoading = false, products = products)) }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun searchProducts(query: String) {
        updateState(currentState.copy(isLoading = true, searchQuery = query))
        launchCoroutine {
            val result = if (query.isBlank()) storeRepository.getProducts()
            else storeRepository.searchProducts(query)
            result.onSuccess { products -> updateState(currentState.copy(isLoading = false, products = products)) }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun addToCart(skuId: String, offerId: String, qty: Int) {
        launchCoroutine {
            storeRepository.addToCart(skuId, offerId, qty)
                .onSuccess { cart ->
                    updateState(currentState.copy(
                        cart = cart, cartItemCount = cart.totalItems,
                        snackbarMessage = "Added to cart!"
                    ))
                    sendEffect(StoreEffect.AddedToCart(skuId))
                }
                .onFailure { error -> updateState(currentState.copy(snackbarMessage = error.message)) }
        }
    }
}
