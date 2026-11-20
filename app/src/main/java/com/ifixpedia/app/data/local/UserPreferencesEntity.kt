package com.ifixpedia.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val hasCompletedOnboarding: Boolean = false,
    val isDarkMode: Boolean = false,
    val notifServiceUpdates: Boolean = true,
    val notifEstimateTips: Boolean = true,
    val localAvatarPath: String? = null
)
