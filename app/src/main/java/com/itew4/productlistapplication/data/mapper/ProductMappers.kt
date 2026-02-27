package com.itew4.productlistapplication.data.mapper

import com.itew4.productlistapplication.data.local.ProductEntity
import com.itew4.productlistapplication.data.local.SyncStatus
import com.itew4.productlistapplication.data.remote.ProductDto
import com.itew4.productlistapplication.domain.model.Product

/** Mappers to convert between different layers of the application (Entity, DTO, Domain Model)
 * This helps to keep the layers decoupled and allows for flexibility in data representation.
 * - `toDomain()`: Converts a `ProductEntity` to a `Product` domain model.
 * - `toEntity()`: Converts a `ProductDto` to a `ProductEntity`, with an optional `SyncStatus` parameter to indicate the synchronization state of the entity.
 * - `toDto()`: Converts a `ProductEntity` to a `ProductDto` for remote data transfer.
 */
fun ProductEntity.toDomain(): Product =
    Product(
        id = id,
        description = description,
        price = price,
        updatedAt = updatedAt
    )

fun ProductDto.toEntity(syncStatus: SyncStatus = SyncStatus.SYNCED): ProductEntity =
    ProductEntity(
        id = id,
        description = description,
        price = price,
        updatedAt = updatedAt,
        syncStatus = syncStatus
    )

fun ProductEntity.toDto(): ProductDto =
    ProductDto(
        id = id,
        description = description,
        price = price,
        updatedAt = updatedAt
    )