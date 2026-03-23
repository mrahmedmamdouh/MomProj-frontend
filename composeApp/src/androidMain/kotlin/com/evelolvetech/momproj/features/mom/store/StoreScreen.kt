package com.evelolvetech.momproj.features.mom.store

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evelolvetech.momproj.features.mom.store.presentation.StoreEvent
import com.evelolvetech.momproj.features.mom.store.presentation.StoreViewModel
import com.evelolvetech.momproj.shared.theme.MomProjIcons
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    viewModel: StoreViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.handleEvent(StoreEvent.LoadProducts)
        viewModel.handleEvent(StoreEvent.LoadCategories)
        viewModel.handleEvent(StoreEvent.LoadCart)
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        TopAppBar(
            title = { Text("Mom Store") },
            actions = {
                BadgedBox(badge = {
                    if (uiState.cartItemCount > 0) {
                        Badge { Text("${uiState.cartItemCount}") }
                    }
                }) {
                    Icon(MomProjIcons.cart, contentDescription = "Cart")
                }
            }
        )

        var searchText by remember { mutableStateOf("") }
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                viewModel.handleEvent(StoreEvent.SearchProducts(it))
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Search products...") },
            singleLine = true,
            leadingIcon = { Icon(MomProjIcons.search, contentDescription = "Search") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.categories.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategory == null,
                        onClick = { viewModel.handleEvent(StoreEvent.SelectCategory(null)) },
                        label = { Text("All") }
                    )
                }
                items(uiState.categories) { category ->
                    FilterChip(
                        selected = uiState.selectedCategory?.id == category.id,
                        onClick = { viewModel.handleEvent(StoreEvent.SelectCategory(category)) },
                        label = { Text(category.name) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(MomProjIcons.store, contentDescription = null, modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No products found", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(uiState.products) { product ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(product.description, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (product.ratingCount > 0) {
                                    Icon(MomProjIcons.star, contentDescription = null, modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary)
                                    Text(" ${String.format("%.1f", product.averageRating)} (${product.ratingCount})",
                                        style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                if (product.minSessionsToPurchase > 0) {
                                    AssistChip(
                                        onClick = { },
                                        label = { Text("${product.minSessionsToPurchase}+ sessions") }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                FilledTonalButton(
                                    onClick = {
                                        viewModel.handleEvent(StoreEvent.AddToCart(product.id, product.id, 1))
                                    }
                                ) { Text("Add to Cart") }
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.snackbarMessage?.let { message ->
        LaunchedEffect(message) {
            kotlinx.coroutines.delay(2000)
            viewModel.handleEvent(StoreEvent.DismissSnackbar)
        }
    }
}
