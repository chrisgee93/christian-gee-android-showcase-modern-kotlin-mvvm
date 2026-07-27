package com.christiangee.showcase.domain.model

data class ProductDetails(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val brand: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val thumbnailUrl: String,
    val imageUrls: List<String>
)
