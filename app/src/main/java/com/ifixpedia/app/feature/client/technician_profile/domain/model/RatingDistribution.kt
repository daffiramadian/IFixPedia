package com.ifixpedia.app.feature.client.technician_profile.domain.model

data class RatingDistribution(val counts: Map<Int, Int>) {
    init {
        require(counts.keys == (1..5).toSet() && counts.values.all { it >= 0 })
    }

    val total: Int get() = counts.values.sum()

    fun countOf(star: Int): Int = counts[star] ?: 0

    fun fractionOf(star: Int): Float =
        if (total == 0) 0f else countOf(star).toFloat() / total

    companion object {
        fun from(reviews: List<ReviewItem>): RatingDistribution {
            val counts = (1..5).associateWith { 0 }.toMutableMap()
            reviews.forEach { review ->
                if (review.rating in 1..5) {
                    counts[review.rating] = counts.getValue(review.rating) + 1
                }
            }
            return RatingDistribution(counts.toMap())
        }
    }
}
