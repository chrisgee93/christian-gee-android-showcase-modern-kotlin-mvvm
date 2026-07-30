package com.christiangee.showcase.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "product_remote_keys")
data class ProductRemoteKey(
    @PrimaryKey
    val query: String,
    val nextSkip: Int?
)
