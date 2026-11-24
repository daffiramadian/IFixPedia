package com.ifixpedia.app.domain.model

object Role {
    const val CLIENT = "client"
    const val TEKNISI = "teknisi"
    const val ADMIN = "admin"
}

object DeviceCategory {
    const val LAPTOP = "laptop"
    const val HP = "hp"
}

object VerificationStatus {
    const val PENDING = "pending"
    const val NEEDS_REVISION = "needs_revision"
    const val ACTIVE = "active"
    const val REJECTED = "rejected"
    const val SUSPENDED = "suspended"
}

object ServiceStatus {
    const val PENDING = "pending"
    const val CANCELLED = "cancelled"
    const val REJECTED = "rejected"
    const val NEGOTIATING = "negotiating"
    const val PRICE_AGREED = "price_agreed"
    const val DEVICE_RECEIVED = "device_received"
    const val IN_PROGRESS = "in_progress"
    const val AWAITING_RETURN = "awaiting_return"
    const val COMPLETED = "completed"
}