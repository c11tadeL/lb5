package com.example.lb5.data.api

import com.example.lb5.data.model.Category
import com.example.lb5.data.model.Product
import com.example.lb5.data.model.Promotion
import retrofit2.http.GET

interface ApiService {

    @GET("products.json")
    suspend fun getAllData(): ProductsResponse
}

data class ProductsResponse(
    val categories: List<Category>,
    val products: List<Product>,
    val promotions: List<Promotion>
)