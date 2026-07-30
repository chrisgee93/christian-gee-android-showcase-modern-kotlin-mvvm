package com.christiangee.showcase.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val thumbnailUrl: String,
    val remoteIndex: Int
)
