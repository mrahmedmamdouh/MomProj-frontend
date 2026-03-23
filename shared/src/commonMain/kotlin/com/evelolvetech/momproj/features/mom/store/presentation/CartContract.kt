package com.evelolvetech.momproj.features.mom.store.presentation

import com.evelolvetech.momproj.features.mom.store.domain.models.*
import com.evelolvetech.momproj.features.mom.store.domain.repositories.IStoreRepository
import com.evelolvetech.momproj.presentation.base.*

data class CartUiState(
    val isLoading: Boolean = false,
    val cart: CartDomainModel? = null,
    val orders: List<OrderDomainModel> = emptyList(),
    val selectedTab: CartTab = CartTab.CART,
    val checkoutInProgress: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null
) : UiState()

enum class CartTab { CART, ORDERS }

sealed class CartEvent : Event() {
    data object LoadCart : CartEvent()
    data object LoadOrders : CartEvent()
    data class UpdateQuantity(val skuId: String, val qty: Int) : CartEvent()
    data class RemoveItem(val skuId: String) : CartEvent()
    data object ClearCart : CartEvent()
    data object Checkout : CartEvent()
    data class TabSelected(val tab: CartTab) : CartEvent()
    data object DismissSnackbar : CartEvent()
}

sealed class CartEffect : Effect() {
    data class OrderPlaced(val orderNo: String) : CartEffect()
}

class CartViewModel(
    private val storeRepository: IStoreRepository
) : BaseViewModel<CartUiState, CartEffect, CartEvent>(
    initialState = CartUiState()
) {

    override fun handleEvent(event: CartEvent) {
        when (event) {
            is CartEvent.LoadCart -> loadCart()
            is CartEvent.LoadOrders -> loadOrders()
            is CartEvent.UpdateQuantity -> updateQuantity(event.skuId, event.qty)
            is CartEvent.RemoveItem -> removeItem(event.skuId)
            is CartEvent.ClearCart -> clearCart()
            is CartEvent.Checkout -> checkout()
            is CartEvent.TabSelected -> {
                updateState(currentState.copy(selectedTab = event.tab))
                when (event.tab) {
                    CartTab.CART -> loadCart()
                    CartTab.ORDERS -> loadOrders()
                }
            }
            is CartEvent.DismissSnackbar -> updateState(currentState.copy(snackbarMessage = null))
        }
    }

    private fun loadCart() {
        updateState(currentState.copy(isLoading = true, error = null))
        launchCoroutine {
            storeRepository.getCart()
                .onSuccess { cart -> updateState(currentState.copy(isLoading = false, cart = cart)) }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun loadOrders() {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            storeRepository.getOrders()
                .onSuccess { orders -> updateState(currentState.copy(isLoading = false, orders = orders)) }
                .onFailure { error -> updateState(currentState.copy(isLoading = false, error = error.message)) }
        }
    }

    private fun updateQuantity(skuId: String, qty: Int) {
        launchCoroutine {
            storeRepository.updateCartItem(skuId, qty)
                .onSuccess { cart -> updateState(currentState.copy(cart = cart)) }
                .onFailure { error -> updateState(currentState.copy(snackbarMessage = error.message)) }
        }
    }

    private fun removeItem(skuId: String) {
        launchCoroutine {
            storeRepository.removeCartItem(skuId)
                .onSuccess {
                    updateState(currentState.copy(snackbarMessage = "Item removed"))
                    loadCart()
                }
                .onFailure { error -> updateState(currentState.copy(snackbarMessage = error.message)) }
        }
    }

    private fun clearCart() {
        launchCoroutine {
            storeRepository.clearCart()
                .onSuccess {
                    updateState(currentState.copy(cart = null, snackbarMessage = "Cart cleared"))
                }
                .onFailure { error -> updateState(currentState.copy(snackbarMessage = error.message)) }
        }
    }

    private fun checkout() {
        updateState(currentState.copy(checkoutInProgress = true))
        launchCoroutine {
            storeRepository.placeOrderFromCart()
                .onSuccess { order ->
                    updateState(currentState.copy(
                        checkoutInProgress = false, cart = null,
                        snackbarMessage = "Order ${order.orderNo} placed!"
                    ))
                    sendEffect(CartEffect.OrderPlaced(order.orderNo))
                }
                .onFailure { error ->
                    updateState(currentState.copy(checkoutInProgress = false, snackbarMessage = error.message))
                }
        }
    }
}
