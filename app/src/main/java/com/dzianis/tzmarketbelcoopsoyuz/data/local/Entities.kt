package com.dzianis.tzmarketbelcoopsoyuz.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "unit")
data class UnitEntity(@PrimaryKey val id: Int, val name: String)

@Entity(tableName = "pack")
data class PackEntity(
    @PrimaryKey val id: Int,
    val unit_id: Int,
    val name: String,
    val type: Int,
    val quant: Int
)

@Entity(
    tableName = "pack_price",
    foreignKeys = [ForeignKey(entity = PackEntity::class, parentColumns = ["id"], childColumns = ["pack_id"])]
)
data class PackPriceEntity(@PrimaryKey val id: Int, val pack_id: Int, val price: Int, val bonus: Int)

@Entity(
    tableName = "barcode",
    foreignKeys = [ForeignKey(entity = PackEntity::class, parentColumns = ["id"], childColumns = ["pack_id"])]
)
data class BarcodeEntity(@PrimaryKey val id: Int, val pack_id: Int, val body: String)