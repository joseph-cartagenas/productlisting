package com.itew4.productlistapplication.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit interface defining the API endpoints for managing products.
 * This interface includes methods for fetching the list of products, creating a new product, and updating an existing product.
 */
interface ProductApi {
    @GET("products")
    suspend fun getProducts(): ProductsResponseDto // Fetches the list of products from the API and returns a `ProductsResponseDto` containing the products.

    @POST("products")
    suspend fun createProduct(@Body product: ProductDto): ProductDto // Creates a new product by sending a POST request with the product details in the request body. The API returns the created product as a `ProductDto`.

    @PUT("products/{id}")
    suspend fun updateProduct( // Updates an existing product by sending a PUT request to the endpoint with the product ID in the path and the updated product details in the request body. The API returns the updated product as a `ProductDto`.
        @Path("id") id: Int,
        @Body product: ProductDto
    ): ProductDto
}