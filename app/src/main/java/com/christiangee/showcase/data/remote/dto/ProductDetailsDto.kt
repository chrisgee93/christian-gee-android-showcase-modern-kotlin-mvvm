package com.christiangee.showcase.data.remote.dto

data class ProductDetailsDto(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val brand: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val thumbnail: String,
    val images: List<String>
)
