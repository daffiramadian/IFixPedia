package com.ifixpedia.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppLocalDao {
    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    fun observePreferences(): Flow<UserPreferencesEntity?>

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreferences(): UserPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(entity: UserPreferencesEntity)

    @Query("SELECT * FROM cached_estimations WHERE clientId = :clientId OR clientId = '' ORDER BY createdAtEpochMs DESC")
    suspend fun getCachedEstimations(clientId: String): List<CachedEstimationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedEstimations(items: List<CachedEstimationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedEstimation(item: CachedEstimationEntity)

    @Query("DELETE FROM cached_estimations WHERE id = :id")
    suspend fun deleteCachedEstimation(id: String)

    suspend fun updateDarkMode(enabled: Boolean) {
        val current = getPreferences() ?: UserPreferencesEntity()
        savePreferences(current.copy(isDarkMode = enabled))
    }

    suspend fun updateOnboardingCompleted(completed: Boolean) {
        val current = getPreferences() ?: UserPreferencesEntity()
        savePreferences(current.copy(hasCompletedOnboarding = completed))
    }

    suspend fun updateNotificationPrefs(serviceUpdates: Boolean, estimateTips: Boolean) {
        val current = getPreferences() ?: UserPreferencesEntity()
        savePreferences(
            current.copy(
                notifServiceUpdates = serviceUpdates,
                notifEstimateTips = estimateTips
            )
        )
    }

    suspend fun updateLocalAvatarPath(path: String?) {
        val current = getPreferences() ?: UserPreferencesEntity()
        savePreferences(current.copy(localAvatarPath = path))
    }
}
