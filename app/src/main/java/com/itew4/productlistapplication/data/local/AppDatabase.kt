package com.itew4.productlistapplication.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * This class defines the Room database for the application.
 * It includes the entities, version, and type converters.
 * - `entities`: Specifies the data entities (tables) in the database, in this case, `ProductEntity`.
 * - `version`: Indicates the version of the database schema. This is important for handling migrations when the schema changes.
 * - `exportSchema`: If true, Room will export the database schema to a folder. This is useful for version control and documentation.
 * - `TypeConverters`: Specifies the type converters used to convert custom data types to and from types that can be stored in the database.
 */
@Database(
    entities = [ProductEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
}