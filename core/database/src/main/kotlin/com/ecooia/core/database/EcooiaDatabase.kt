package com.ecooia.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ecooia.core.database.dao.UserDao
import com.ecooia.core.database.entity.UserEntity

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = true
)
abstract class EcooiaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
