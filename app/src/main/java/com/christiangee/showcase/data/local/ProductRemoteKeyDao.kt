package com.christiangee.showcase.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductRemoteKeyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRemoteKey(remoteKey: ProductRemoteKey)

    @Query("SELECT * FROM product_remote_keys WHERE query = :query LIMIT 1")
    suspend fun getRemoteKey(query: String): ProductRemoteKey?

    @Query("DELETE FROM product_remote_keys WHERE query = :query")
    suspend fun deleteRemoteKey(query: String)
}
