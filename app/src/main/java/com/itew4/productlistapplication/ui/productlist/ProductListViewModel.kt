package com.itew4.productlistapplication.ui.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itew4.productlistapplication.domain.model.Product
import com.itew4.productlistapplication.domain.repository.ProductRepository
import com.itew4.productlistapplication.domain.sync.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val syncing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val repo: ProductRepository
) : ViewModel() {

    val products: StateFlow<List<Product>> =
        repo.observeProducts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val syncState: StateFlow<SyncState> =
        repo.syncStates()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncState.Idle)

    fun sync() {
        viewModelScope.launch { repo.syncOnce() }
    }

    fun addRandomProduct() {
        viewModelScope.launch {
            repo.upsertLocal(
                description = "New product @${System.currentTimeMillis()}",
                price = (1..100).random().toDouble()
            )
        }
    }

    fun updateProduct(product: Product, newPrice: Double) {
        viewModelScope.launch {
            repo.editLocal(product.copy(price = newPrice))
        }
    }
}