package com.itew4.productlistapplication.data.remote

/**
 * Data Transfer Object (DTO) representing a product as received from the API.
 * This class is used to parse the JSON response from the API and can be converted
 * to a domain model (Product) for use within the application.
 */
data class ProductDto(
    val id: Int,
    val description: String,
    val price: Double,
    val updatedAt: Long
)