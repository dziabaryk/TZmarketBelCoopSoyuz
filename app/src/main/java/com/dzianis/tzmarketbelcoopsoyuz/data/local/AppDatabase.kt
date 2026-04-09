package com.dzianis.tzmarketbelcoopsoyuz.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UnitEntity::class, PackEntity::class, PackPriceEntity::class, BarcodeEntity::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun shopDao(): ShopDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shop_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            populate()
        }

        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
            super.onDestructiveMigration(db)
            populate()
        }

        private fun populate() {
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulate(database.shopDao())
                }
            }
        }

        fun prepopulate(dao: ShopDao) {
            // Units
            val u1 = UnitEntity(1, "Шт")
            val u2 = UnitEntity(2, "Кг")
            dao.insertUnits(listOf(u1, u2))

            // Packs (type 0 = piece, 1 = weight (1000g))
            val p1 = PackEntity(1, 1, "Молоко 1л", 0, 1)
            val p2 = PackEntity(2, 2, "Яблоки Семеренко", 1, 1000)
            val p3 = PackEntity(3, 1, "Хлеб Бородинский", 0, 1)
            val p4 = PackEntity(4, 1, "Вино красное", 0, 1)
            val p5 = PackEntity(5, 2, "Бананы Эквадор", 1, 1000)
            val p6 = PackEntity(6, 2, "Колбаса", 1, 1000)
            dao.insertPacks(listOf(p1, p2, p3, p4, p5, p6))

            val pp1 = PackPriceEntity(1, 1, 200, 20)
            val pp2 = PackPriceEntity(2, 2, 450, 0)
            val pp3 = PackPriceEntity(3, 3, 150, 15)
            val pp4 = PackPriceEntity(4, 4, 1500, 200)
            val pp5 = PackPriceEntity(5, 5, 650, 0)
            val pp6 = PackPriceEntity(6, 6, 1200, 100)
            dao.insertPackPrices(listOf(pp1, pp2, pp3, pp4, pp5, pp6))

            // Barcodes
            val b1 = BarcodeEntity(1, 1, "481000000001")
            val b2 = BarcodeEntity(2, 2, "481000000002")
            val b3 = BarcodeEntity(3, 3, "481000000003")
            val b4 = BarcodeEntity(4, 4, "481000000004")
            val b5 = BarcodeEntity(5, 5, "481000000005")
            val b6 = BarcodeEntity(6, 6, "481000000006")
            dao.insertBarcodes(listOf(b1, b2, b3, b4, b5, b6))
        }
    }
}
