package com.christiangee.showcase.data.mapper

import com.christiangee.showcase.data.local.ProductEntity
import com.christiangee.showcase.data.remote.dto.ProductDto
import com.christiangee.showcase.data.remote.dto.ProductDetailsDto
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails

fun ProductDto.toDomain(): Product {
    return Product(
        id = id,
        title = title,
        thumbnailUrl = thumbnail
    )
}

fun ProductDetailsDto.toDomain(): ProductDetails {
    return ProductDetails(
        id = id,
        title = title,
        description = description,
        category = category,
        brand = brand,
        price = price,
        discountPercentage = discountPercentage,
        rating = rating,
        stock = stock,
        thumbnailUrl = thumbnail,
        imageUrls = images
    )
}

fun ProductEntity.toDomain(): Product {
    return Product(
        id = id,
        title = title,
        thumbnailUrl = thumbnailUrl
    )
}