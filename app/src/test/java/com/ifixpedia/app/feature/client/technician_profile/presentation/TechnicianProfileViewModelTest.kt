package com.ifixpedia.app.feature.client.technician_profile.presentation

import androidx.lifecycle.SavedStateHandle
import com.ifixpedia.app.feature.client.technician_profile.domain.TechnicianNotFoundException
import com.ifixpedia.app.feature.client.technician_profile.domain.model.*
import com.ifixpedia.app.feature.client.technician_profile.domain.repository.TechnicianRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TechnicianProfileViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val detail = TechnicianDetail(
        TechnicianProfile("tech", "Bengkel", "", "", 0.0, 0.0, null, 0.0, 0),
        RatingDistribution.from(emptyList()), emptyList()
    )
    private var response = Result.success(detail)
    private var calls = 0
    private val repository = object : TechnicianRepository {
        override suspend fun getTechnicianDetail(technicianId: String): Result<TechnicianDetail> {
            assertEquals("tech", technicianId)
            calls++
            return response
        }
        override suspend fun getTechnicianProfile(technicianId: String): Result<TechnicianProfile> = error("Unexpected call")
        override suspend fun getReviews(technicianId: String): Result<List<ReviewItem>> = error("Unexpected call")
        override suspend fun submitReview(serviceRequestId: String, rating: Int, comment: String): Result<Unit> = error("Unexpected call")
    }

    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun reset() = Dispatchers.resetMain()
    private fun model() = TechnicianProfileViewModel(SavedStateHandle(mapOf("technicianId" to "tech")), repository)

    @Test fun success() = runTest(dispatcher) {
        val vm = model()
        assertEquals(TechnicianProfileUiState(), vm.state.value)
        runCurrent()
        assertEquals(detail, vm.state.value.detail)
        assertEquals(1, calls)
    }

    @Test fun failure() = runTest(dispatcher) {
        response = Result.failure(IllegalStateException())
        val vm = model()
        runCurrent()
        assertNotNull(vm.state.value.message)
        assertFalse(vm.state.value.isNotFound)
    }

    @Test fun notFound() = runTest(dispatcher) {
        response = Result.failure(TechnicianNotFoundException())
        val vm = model()
        runCurrent()
        assertTrue(vm.state.value.isNotFound)
    }

    @Test fun retry() = runTest(dispatcher) {
        response = Result.failure(IllegalStateException())
        val vm = model()
        runCurrent()
        response = Result.success(detail)
        vm.load()
        assertEquals(TechnicianProfileUiState(), vm.state.value)
        runCurrent()
        assertEquals(detail, vm.state.value.detail)
        assertEquals(2, calls)
    }
}
