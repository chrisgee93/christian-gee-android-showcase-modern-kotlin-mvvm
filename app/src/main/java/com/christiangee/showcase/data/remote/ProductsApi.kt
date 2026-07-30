package com.christiangee.showcase.data.remote

import com.christiangee.showcase.data.remote.dto.ProductsResponseDto
import com.christiangee.showcase.data.remote.dto.ProductDetailsDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductsApi {

    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0,
        @Query("select") fields: String = "id,title,thumbnail"
    ): ProductsResponseDto

    @GET("products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0,
        @Query("select") fields: String = "id,title,thumbnail"
    ): ProductsResponseDto

    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") productId: Int
    ): ProductDetailsDto
}