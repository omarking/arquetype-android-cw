package com.codeway.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.codeway.core.database.converter.DateConverter
import com.codeway.core.database.dao.UserDao
import com.codeway.core.database.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DateConverter::class)
abstract class CodewayDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "codeway_database"
    }
}
