package com.christiangee.showcase.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        ProductRemoteKey::class
    ],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun productRemoteKeyDao(): ProductRemoteKeyDao
}
