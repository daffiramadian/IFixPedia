package com.ifixpedia.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_estimations")
data class CachedEstimationEntity(
    @PrimaryKey val id: String,
    val clientId: String,
    val category: String,
    val brand: String,
    val model: String,
    val urgency: String,
    val description: String,
    val problemHeadline: String,
    val aiSummary: String,
    val costFactorsJoined: String,
    val estimatedMin: Long,
    val estimatedMax: Long,
    val createdAtEpochMs: Long
)
