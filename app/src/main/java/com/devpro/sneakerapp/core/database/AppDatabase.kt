package com.devpro.sneakerapp.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.cart.data.local.CartDao
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import com.devpro.sneakerapp.feature.favourie.data.local.FavoriteDao
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem

@Database(entities = [CartItem::class, FavoriteItem::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cartDao(): CartDao
    abstract fun favoriteDao(): FavoriteDao // Mở kho Favorite

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    Constants.DATABASE_NAME
                )
                    .fallbackToDestructiveMigration() // Xóa data cũ khi update version
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}