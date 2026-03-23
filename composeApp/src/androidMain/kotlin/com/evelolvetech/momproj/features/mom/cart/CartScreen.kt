package com.evelolvetech.momproj.features.mom.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.mom.store.presentation.CartEvent
import com.evelolvetech.momproj.features.mom.store.presentation.CartTab
import com.evelolvetech.momproj.features.mom.store.presentation.CartViewModel
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: CartViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.handleEvent(CartEvent.LoadCart)
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        TopAppBar(title = { Text("My Cart") })

        TabRow(selectedTabIndex = if (uiState.selectedTab == CartTab.CART) 0 else 1) {
            Tab(selected = uiState.selectedTab == CartTab.CART,
                onClick = { viewModel.handleEvent(CartEvent.TabSelected(CartTab.CART)) },
                text = { Text("Cart") })
            Tab(selected = uiState.selectedTab == CartTab.ORDERS,
                onClick = { viewModel.handleEvent(CartEvent.TabSelected(CartTab.ORDERS)) },
                text = { Text("Orders") })
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else when (uiState.selectedTab) {
            CartTab.CART -> CartContent(uiState, viewModel)
            CartTab.ORDERS -> OrdersContent(uiState, viewModel)
        }
    }
}

@Composable
private fun CartContent(
    uiState: com.evelolvetech.momproj.features.mom.store.presentation.CartUiState,
    viewModel: CartViewModel
) {
    val cart = uiState.cart
    if (cart == null || cart.items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(MomProjIcons.cart, contentDescription = null, modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Your cart is empty", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Browse the store to add items", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(cart.items) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.productName.ifBlank { item.skuId }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(item.skuTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${item.priceSnapshot} USD", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                if (item.qty > 1) viewModel.handleEvent(CartEvent.UpdateQuantity(item.skuId, item.qty - 1))
                            }) { Text("-", style = MaterialTheme.typography.titleLarge) }
                            Text("${item.qty}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = {
                                viewModel.handleEvent(CartEvent.UpdateQuantity(item.skuId, item.qty + 1))
                            }) { Text("+", style = MaterialTheme.typography.titleLarge) }
                        }
                        IconButton(onClick = { viewModel.handleEvent(CartEvent.RemoveItem(item.skuId)) }) {
                            Icon(MomProjIcons.delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        HorizontalDivider()
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Total (${cart.totalItems} items)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.weight(1f))
                Text("${String.format("%.2f", cart.totalPrice)} USD", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { viewModel.handleEvent(CartEvent.Checkout) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.checkoutInProgress
            ) {
                if (uiState.checkoutInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Place Order")
            }
            TextButton(
                onClick = { viewModel.handleEvent(CartEvent.ClearCart) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clear Cart", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun OrdersContent(
    uiState: com.evelolvetech.momproj.features.mom.store.presentation.CartUiState,
    viewModel: CartViewModel
) {
    LaunchedEffect(Unit) { viewModel.handleEvent(CartEvent.LoadOrders) }

    if (uiState.orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No orders yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(uiState.orders) { order ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row {
                            Text(order.orderNo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.weight(1f))
                            AssistChip(onClick = { }, label = { Text(order.status) })
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${order.items.size} item(s)", style = MaterialTheme.typography.bodySmall)
                        Row {
                            Spacer(modifier = Modifier.weight(1f))
                            Text("${String.format("%.2f", order.grandTotal)} ${order.currency}",
                                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
