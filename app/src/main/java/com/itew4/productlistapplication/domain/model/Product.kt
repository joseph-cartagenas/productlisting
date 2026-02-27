package com.itew4.productlistapplication.domain.model

/**
 * Domain model representing a product in the application.
 * This class is used within the application to represent products and can be mapped from
 * a data transfer object (ProductDto) received from the API.
 */
data class Product(
    val id: Int,
    val description: String,
    val price: Double,
    val updatedAt: Long
)