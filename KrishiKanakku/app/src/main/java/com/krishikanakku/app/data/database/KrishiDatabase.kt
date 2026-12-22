package com.krishikanakku.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.krishikanakku.app.data.dao.AdminDao
import com.krishikanakku.app.data.dao.CoffeeDao
import com.krishikanakku.app.data.dao.MonthlyDao
import com.krishikanakku.app.data.dao.PepperDao
import com.krishikanakku.app.data.dao.RubberDao
import com.krishikanakku.app.data.entity.CoffeeEntry
import com.krishikanakku.app.data.entity.CustomItem
import com.krishikanakku.app.data.entity.MonthlyEntry
import com.krishikanakku.app.data.entity.PepperEntry
import com.krishikanakku.app.data.entity.RubberEntry

@Database(
    entities = [
        RubberEntry::class,
        PepperEntry::class,
        CoffeeEntry::class,
        MonthlyEntry::class,
        CustomItem::class
    ],
    version = 6,
    exportSchema = false
)
abstract class KrishiDatabase : RoomDatabase() {
    abstract fun rubberDao(): RubberDao
    abstract fun pepperDao(): PepperDao
    abstract fun coffeeDao(): CoffeeDao
    abstract fun monthlyDao(): MonthlyDao
    abstract fun adminDao(): AdminDao

    companion object {
        @Volatile
        private var INSTANCE: KrishiDatabase? = null

        fun getInstance(context: Context): KrishiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KrishiDatabase::class.java,
                    "krishi_kanakku_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
