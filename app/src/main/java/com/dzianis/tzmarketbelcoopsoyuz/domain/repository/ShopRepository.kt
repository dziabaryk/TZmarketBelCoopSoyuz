package com.dzianis.tzmarketbelcoopsoyuz.domain.repository

import com.dzianis.tzmarketbelcoopsoyuz.data.local.ShopDao
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShopRepository(private val dao: ShopDao) {
    fun getAllProducts(): Flow<List<Product>> {
        return dao.getAllProducts().map { dtoList ->
            dtoList.map { dto ->
                val imageUrl = "android.resource://com.dzianis.tzmarketbelcoopsoyuz/drawable/" + when(dto.id) {
                    1 -> "milk"
                    2 -> "apples"
                    3 -> "bread"
                    4 -> "vine"
                    5 -> "bananas"
                    6 -> "sausage"
                    else -> "placeholder"
                }
                
                Product(
                    id = dto.id,
                    name = dto.name,
                    type = dto.type,
                    quant = dto.quant,
                    priceKopecks = dto.priceKopecks,
                    bonusKopecks = dto.bonusKopecks,
                    unitName = dto.unitName,
                    barcode = dto.barcode,
                    imageUrl = imageUrl
                )
            }
        }
    }
}
