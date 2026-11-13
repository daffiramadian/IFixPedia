package com.ifixpedia.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UserPreferencesEntity::class, CachedEstimationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class IFixPediaDatabase : RoomDatabase() {
    abstract fun appLocalDao(): AppLocalDao
}
