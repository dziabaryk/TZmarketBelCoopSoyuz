package com.dzianis.tzmarketbelcoopsoyuz.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {
    @androidx.room.Insert
    fun insertUnits(units: List<UnitEntity>)

    @androidx.room.Insert
    fun insertPacks(packs: List<PackEntity>)

    @androidx.room.Insert
    fun insertPackPrices(prices: List<PackPriceEntity>)

    @androidx.room.Insert
    fun insertBarcodes(barcodes: List<BarcodeEntity>)

    @Query("""
        SELECT p.id, p.name, p.type, p.quant, pr.price as priceKopecks, 
               pr.bonus as bonusKopecks, u.name as unitName, b.body as barcode 
        FROM pack p 
        INNER JOIN pack_price pr ON p.id = pr.pack_id 
        INNER JOIN unit u ON p.unit_id = u.id 
        INNER JOIN barcode b ON p.id = b.pack_id
    """)
    fun getAllProducts(): Flow<List<ProductDto>>
}

// Вспомогательный DTO для получения данных из запроса
data class ProductDto(
    val id: Int, val name: String, val type: Int, val quant: Int,
    val priceKopecks: Int, val bonusKopecks: Int, val unitName: String, val barcode: String
)