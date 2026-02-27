package com.itew4.productlistapplication.ui.productlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itew4.productlistapplication.domain.model.Product
import com.itew4.productlistapplication.domain.sync.SyncState

/**
 * A simple screen to display the list of products, with a header to trigger sync and add local products.
 * Tapping on a product will update its price locally (demo of local edit).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    vm: ProductListViewModel = hiltViewModel()
) {
    val products by vm.products.collectAsStateWithLifecycle()
    val syncState by vm.syncState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        // Initial sync on first entry
        vm.sync()
    }

    LaunchedEffect(syncState) {
        // Show error messages in a Snackbar when sync fails
        if (syncState is SyncState.Error) {
            snackbarHostState.showSnackbar((syncState as SyncState.Error).message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Product List App") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            HeaderActions(
                syncing = syncState is SyncState.Running,
                onSync = vm::sync,
                onAdd = vm::addRandomProduct
            )

            if (products.isEmpty() && syncState is SyncState.Running) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text("Syncing…", modifier = Modifier.padding(top = 12.dp))
                }
            } else {
                ProductList(
                    products = products,
                    onProductClick = { product ->
                        // Demo update: add +1.0 to price on tap
                        // To simply shows how local edits work and will trigger a sync on next sync attempt
                        vm.updateProduct(product, product.price + 1.0)
                    }
                )
            }
        }
    }
}

/**
 * Header with actions to trigger sync and add a random local product.
 * The "Sync Now" button is disabled while syncing is in progress.
 */
@Composable
private fun HeaderActions(
    syncing: Boolean,
    onSync: () -> Unit,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onSync, enabled = !syncing) {
            Text(if (syncing) "Syncing…" else "Sync Now")
        }
        Button(onClick = onAdd) {
            Text("Add Local")
        }
    }
}

/**
 * Displays the list of products in a LazyColumn. Each product is shown in a Card with its details.
 * Tapping on a product triggers the provided onProductClick callback.
 */
@Composable
private fun ProductList(
    products: List<Product>,
    onProductClick: (Product) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(products, key = { it.id }) { product ->
            ProductRow(product = product, onClick = { onProductClick(product) })
        }
    }
}

/**
 * Displays a single product in a Card. Shows the product's ID, description, price, and last update time.
 * The entire card is clickable, triggering the provided onClick callback.
 */
@Composable
private fun ProductRow(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "ID: ${product.id}",
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = product.description,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Price: ${product.price}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "updatedAt: ${product.updatedAt}",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "Tap to +1.0 price (local edit)",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}