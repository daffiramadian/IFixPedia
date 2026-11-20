package com.ifixpedia.app.feature.client.technician_profile

import com.ifixpedia.app.feature.client.technician_profile.domain.model.RatingDistribution
import com.ifixpedia.app.feature.client.technician_profile.domain.model.ReviewItem
import org.junit.Assert.assertEquals
import org.junit.Test

class RatingDistributionTest {
    @Test
    fun emptyReviewsHaveAllStarsAndZeroFractions() {
        val distribution = RatingDistribution.from(emptyList())

        assertEquals((1..5).toSet(), distribution.counts.keys)
        assertEquals(0, distribution.total)
        (1..5).forEach {
            assertEquals(0, distribution.countOf(it))
            assertEquals(0f, distribution.fractionOf(it), 0f)
        }
    }

    @Test
    fun mixedRatingsProduceCountsAndFractions() {
        val distribution = RatingDistribution.from(reviews(1, 2, 3, 4, 5, 5))

        assertEquals(mapOf(1 to 1, 2 to 1, 3 to 1, 4 to 1, 5 to 2), distribution.counts)
        assertEquals(6, distribution.total)
        assertEquals(1f / 6, distribution.fractionOf(1), 0.000001f)
        assertEquals(2f / 6, distribution.fractionOf(5), 0.000001f)
    }

    @Test
    fun identicalRatingsHaveFullFractionForThatStar() {
        val distribution = RatingDistribution.from(reviews(4, 4, 4))

        assertEquals(mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 3, 5 to 0), distribution.counts)
        assertEquals(3, distribution.total)
        assertEquals(1f, distribution.fractionOf(4), 0f)
        assertEquals(0f, distribution.fractionOf(5), 0f)
    }

    @Test
    fun invalidRatingsAreIgnored() {
        val distribution = RatingDistribution.from(reviews(-1, 0, 5, 6, Int.MAX_VALUE))

        assertEquals(mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 1), distribution.counts)
        assertEquals(1, distribution.total)
        assertEquals(0, distribution.countOf(6))
        assertEquals(0f, distribution.fractionOf(6), 0f)
        assertEquals(1f, distribution.fractionOf(5), 0f)
    }

    @Test
    fun onlyInvalidRatingsHaveZeroTotal() {
        val distribution = RatingDistribution.from(reviews(0, 6))

        assertEquals(0, distribution.total)
        (1..5).forEach { assertEquals(0f, distribution.fractionOf(it), 0f) }
    }

    private fun reviews(vararg ratings: Int): List<ReviewItem> =
        ratings.mapIndexed { index, rating ->
            ReviewItem("request-$index", "Klien", rating, "", null)
        }
}
