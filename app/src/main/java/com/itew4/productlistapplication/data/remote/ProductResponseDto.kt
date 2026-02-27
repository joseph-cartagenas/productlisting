package com.itew4.productlistapplication.data.remote

/**
 * Data Transfer Object (DTO) representing the response from the API containing a list of products.
 */
data class ProductsResponseDto(
    val products: List<ProductDto>
)