package com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.CartItem
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.OrderHistory
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.Product
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.HistoryItem
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.UserProfile
import com.dzianis.tzmarketbelcoopsoyuz.domain.repository.PurchaseRepository
import com.dzianis.tzmarketbelcoopsoyuz.domain.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

class ShopViewModel(
    shopRepository: ShopRepository,
    private val purchaseRepository: PurchaseRepository
) : ViewModel() {

    val products = shopRepository.getAllProducts()
    
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    private val _orderHistory = MutableStateFlow<List<OrderHistory>>(emptyList())
    val orderHistory = _orderHistory.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    private val _paymentResult = MutableStateFlow<String?>(null)
    val paymentResult = _paymentResult.asStateFlow()

    init {
        loadUserProfile()
        loadOrderHistory()
        loadCart()
    }

    private fun loadCart() {
        viewModelScope.launch {
            val localProducts = products.first { it.isNotEmpty() }
            val savedCart = purchaseRepository.getCartItems(localProducts)
            _cartItems.value = savedCart
        }
    }

    private fun saveCartToFirebase() {
        viewModelScope.launch {
            purchaseRepository.saveCart(_cartItems.value)
        }
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            _userProfile.value = purchaseRepository.getUserProfile()
        }
    }

    fun loadOrderHistory() {
        viewModelScope.launch {
            _orderHistory.value = purchaseRepository.getOrderHistory()
        }
    }

    fun addToCart(product: Product, quantity: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val existing = currentList[index]
            currentList[index] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            currentList.add(CartItem(product, quantity))
        }
        _cartItems.value = currentList
        saveCartToFirebase()
    }
    fun updateCartQuantity(product: Product, quantity: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val existing = currentList[index]
            if (quantity <= 0) {
                currentList.removeAt(index)
            } else {
                currentList[index] = existing.copy(quantity = quantity)
            }
            _cartItems.value = currentList
            saveCartToFirebase()
        }
    }

    fun removeFromCart(product: Product) {
        val currentList = _cartItems.value.toMutableList()
        currentList.removeAll { it.product.id == product.id }
        _cartItems.value = currentList
        saveCartToFirebase()
    }

    fun clearPaymentResult() {
        _paymentResult.value = null
    }

    fun payCartItems() {
        if (_cartItems.value.isEmpty()) return
        
        viewModelScope.launch {
            val total = _cartItems.value.sumOf { it.totalKopecks }
            val items = _cartItems.value.map {
                HistoryItem(
                    name = it.product.name,
                    quantity = it.quantity,
                    cost = it.product.finalPriceKopecks,
                    barcode = it.product.barcode,
                    type = it.product.type
                )
            }
            val order = OrderHistory(
                orderId = UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                totalCost = total,
                items = items
            )
            
            val result = purchaseRepository.saveOrder(order)
            if (result.isSuccess) {
                _cartItems.value = emptyList()
                saveCartToFirebase()
                val totalString = String.format("%.2f", total / 100f)
                _paymentResult.value = "Покупка успешна! Потрачено: $totalString руб."
                loadOrderHistory()
            } else {
                _paymentResult.value = "Ошибка при оплате"
            }
        }
    }
}