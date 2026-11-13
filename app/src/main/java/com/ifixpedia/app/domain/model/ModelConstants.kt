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
    const val ACTIVE = "active"
    const val REJECTED = "rejected"
}

object ServiceStatus {
    const val PENDING = "pending"
    const val REJECTED = "rejected"
    const val NEGOTIATING = "negotiating"
    const val PRICE_AGREED = "price_agreed"
    const val IN_PROGRESS = "in_progress"
    const val COMPLETED = "completed"
}

object MessageType {
    const val TEXT = "text"
    const val PRICE_PROPOSAL = "price_offer"
}

object OfferStatus {
    const val PENDING = "pending"
    const val ACCEPTED = "accepted"
    const val REJECTED = "rejected"
}
