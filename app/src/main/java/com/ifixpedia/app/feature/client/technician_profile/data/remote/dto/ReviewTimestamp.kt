package com.ifixpedia.app.feature.client.technician_profile.data.remote.dto

import java.time.Instant
import java.time.OffsetDateTime

internal fun parseReviewTimestamp(value: String): Instant? =
    runCatching { OffsetDateTime.parse(value).toInstant() }.getOrNull()
