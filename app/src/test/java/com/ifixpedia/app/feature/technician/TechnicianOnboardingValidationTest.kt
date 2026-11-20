package com.ifixpedia.app.feature.technician

import com.ifixpedia.app.feature.service_order.domain.model.formatSpecializationSelection
import com.ifixpedia.app.feature.service_order.domain.model.parseSpecializationSelection
import com.ifixpedia.app.feature.service_order.domain.model.validateTechnicianOnboardingStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TechnicianOnboardingValidationTest {

    private fun validate(
        step: Int,
        fullName: String = "Budi Santoso",
        phone: String = "081234567890",
        hasProfilePhoto: Boolean = true,
        hasSelfiePhoto: Boolean = true,
        ktpNumber: String = "3573012345678901",
        hasKtpPhoto: Boolean = true,
        shopName: String = "Budi Tech Repair",
        bio: String = "Spesialis perbaikan laptop dan smartphone berpengalaman.",
        experienceLabel: String = "6 tahun · sejak 2020",
        laptopSelected: Boolean = true,
        hpSelected: Boolean = true,
        serviceHours: String = "Senin–Sabtu · 09.00–18.00 WIB",
        address: String = "Jl. Melati No. 18, Malang",
        latitude: Double = -7.9525,
        longitude: Double = 112.6138,
        agreedDeclaration: Boolean = true
    ): String? = validateTechnicianOnboardingStep(
        step = step,
        fullName = fullName,
        phone = phone,
        hasProfilePhoto = hasProfilePhoto,
        hasSelfiePhoto = hasSelfiePhoto,
        ktpNumber = ktpNumber,
        hasKtpPhoto = hasKtpPhoto,
        shopName = shopName,
        bio = bio,
        experienceLabel = experienceLabel,
        laptopSelected = laptopSelected,
        hpSelected = hpSelected,
        serviceHours = serviceHours,
        address = address,
        latitude = latitude,
        longitude = longitude,
        agreedDeclaration = agreedDeclaration
    )

    @Test
    fun `step 1 enforces name phone 10 to 13 digits and both profile and selfie photos`() {
        assertNull(validate(step = 1))
        assertNotNull(validate(step = 1, phone = "08123"))
        assertNotNull(validate(step = 1, phone = "081234567890123"))
        assertNotNull(validate(step = 1, hasProfilePhoto = false))
        assertNotNull(validate(step = 1, hasSelfiePhoto = false))
    }

    @Test
    fun `step 2 enforces exactly 16 digits NIK and KTP photo`() {
        assertNull(validate(step = 2))
        assertNotNull(validate(step = 2, ktpNumber = "35730123"))
        assertNotNull(validate(step = 2, ktpNumber = "35730123456789012"))
        assertNotNull(validate(step = 2, hasKtpPhoto = false))
    }

    @Test
    fun `step 3 and specialization helpers format and parse laptop and hp choices`() {
        assertNull(validate(step = 3))
        assertNotNull(validate(step = 3, laptopSelected = false, hpSelected = false))

        assertEquals("Laptop", formatSpecializationSelection(laptopSelected = true, hpSelected = false))
        assertEquals("HP", formatSpecializationSelection(laptopSelected = false, hpSelected = true))
        assertEquals("Laptop & HP", formatSpecializationSelection(laptopSelected = true, hpSelected = true))
        assertEquals("", formatSpecializationSelection(laptopSelected = false, hpSelected = false))

        assertEquals(true to false, parseSpecializationSelection("Laptop"))
        assertEquals(false to true, parseSpecializationSelection("Smartphone"))
        assertEquals(true to true, parseSpecializationSelection("Laptop & HP"))
    }

    @Test
    fun `step 4 and step 5 require valid address coordinates and declaration consent`() {
        assertNull(validate(step = 4))
        assertNotNull(validate(step = 4, address = "Pendek"))
        assertNotNull(validate(step = 4, latitude = 0.0, longitude = 0.0))
        assertNotNull(validate(step = 4, latitude = 120.0))

        assertNull(validate(step = 5, agreedDeclaration = true))
        assertNotNull(validate(step = 5, agreedDeclaration = false))
    }
}
