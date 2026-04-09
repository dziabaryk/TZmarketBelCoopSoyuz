package com.dzianis.tzmarketbelcoopsoyuz.domain.repository

import com.dzianis.tzmarketbelcoopsoyuz.domain.model.OrderHistory
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.UserProfile
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.HistoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PurchaseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun getUserProfile(): UserProfile? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            UserProfile(
                uid = uid,
                name = doc.getString("name") ?: "",
                surname = doc.getString("surname") ?: "",
                patronymic = doc.getString("patronymic")
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveOrder(order: OrderHistory): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            val orderMap = hashMapOf(
                "orderId" to order.orderId,
                "timestamp" to order.timestamp,
                "totalCost" to order.totalCost,
                "items" to order.items.map { 
                    hashMapOf(
                        "name" to it.name,
                        "quantity" to it.quantity,
                        "cost" to it.cost,
                        "barcode" to it.barcode,
                        "type" to it.type
                    )
                }
            )
            firestore.collection("users").document(uid).collection("orders").document(order.orderId).set(orderMap).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrderHistory(): List<OrderHistory> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return try {
            val snapshot = firestore.collection("users").document(uid).collection("orders").get().await()
            snapshot.documents.mapNotNull { doc ->
                val itemsList = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                OrderHistory(
                    orderId = doc.getString("orderId") ?: UUID.randomUUID().toString(),
                    timestamp = doc.getLong("timestamp") ?: 0L,
                    totalCost = doc.getLong("totalCost")?.toInt() ?: 0,
                    items = itemsList.map { itemMap ->
                        HistoryItem(
                            name = itemMap["name"] as? String ?: "",
                            quantity = (itemMap["quantity"] as? Long)?.toInt() ?: 0,
                            cost = (itemMap["cost"] as? Long)?.toInt() ?: 0,
                            barcode = itemMap["barcode"] as? String ?: "",
                            type = (itemMap["type"] as? Long)?.toInt() ?: 0
                        )
                    }
                )
            }.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveCart(items: List<com.dzianis.tzmarketbelcoopsoyuz.domain.model.CartItem>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        return try {
            val itemsMap = items.map {
                hashMapOf(
                    "productId" to it.product.id,
                    "quantity" to it.quantity
                )
            }
            firestore.collection("users").document(uid).collection("cart").document("current").set(hashMapOf("items" to itemsMap)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCartItems(products: List<com.dzianis.tzmarketbelcoopsoyuz.domain.model.Product>): List<com.dzianis.tzmarketbelcoopsoyuz.domain.model.CartItem> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return try {
            val doc = firestore.collection("users").document(uid).collection("cart").document("current").get().await()
            val itemsList = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
            itemsList.mapNotNull { itemMap ->
                val productId = (itemMap["productId"] as? Long)?.toInt() ?: return@mapNotNull null
                val quantity = (itemMap["quantity"] as? Long)?.toInt() ?: 0
                val product = products.find { it.id == productId } ?: return@mapNotNull null
                com.dzianis.tzmarketbelcoopsoyuz.domain.model.CartItem(product, quantity)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
