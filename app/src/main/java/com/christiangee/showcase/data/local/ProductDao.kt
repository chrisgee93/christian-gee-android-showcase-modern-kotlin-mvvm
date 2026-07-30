package com.christiangee.showcase.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.paging.PagingSource
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("SELECT * FROM products ORDER BY remoteIndex ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query(
        "SELECT * FROM products " +
            "WHERE (:query = '' OR title LIKE '%' || :query || '%') " +
            "ORDER BY remoteIndex ASC"
    )
    fun getPagedProducts(query: String): PagingSource<Int, ProductEntity>

    @Query("DELETE FROM products")
    suspend fun clearProducts()
}
