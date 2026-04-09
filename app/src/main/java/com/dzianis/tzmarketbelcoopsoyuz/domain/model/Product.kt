package com.dzianis.tzmarketbelcoopsoyuz.domain.model

data class Product(
    val id: Int,
    val name: String,
    val unitName: String,
    val type: Int,
    val quant: Int,
    val priceKopecks: Int,
    val bonusKopecks: Int,
    val barcode: String,
    val imageUrl: String = "https://via.placeholder.com/150"
) {
    val finalPriceKopecks get() = priceKopecks - bonusKopecks
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val totalKopecks: Int
        get() = if (product.type == 0) {
            product.finalPriceKopecks * quantity
        } else {
            (product.finalPriceKopecks * quantity) / 1000
        }
}

data class UserProfile(
    val uid: String,
    val name: String,
    val surname: String,
    val patronymic: String?
)

data class OrderHistory(
    val orderId: String,
    val timestamp: Long,
    val totalCost: Int,
    val items: List<HistoryItem>
)

data class HistoryItem(
    val name: String,
    val quantity: Int,
    val cost: Int,
    val barcode: String,
    val type: Int = 0
) {
    val totalCostKopecks: Int
        get() = if (type == 0) {
            cost * quantity
        } else {
            (cost * quantity) / 1000
        }
}