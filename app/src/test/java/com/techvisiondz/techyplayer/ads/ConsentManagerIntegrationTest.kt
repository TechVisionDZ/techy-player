package com.techvisiondz.techyplayer.ads

import com.appodeal.consent.ConsentDebugGeography
import com.appodeal.consent.ConsentDebugSettings
import com.appodeal.consent.ConsentManagerError
import com.appodeal.consent.ConsentStatus
import com.appodeal.consent.PrivacyOptionsRequirementStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentManagerIntegrationTest {

    @Test
    fun testPrivacyOptionsPolicyMappings() {
        assertEquals(
            PrivacyOptionsAvailability.REQUIRED,
            PrivacyOptionsPolicy.availability(PrivacyOptionsRequirementStatus.Required)
        )
        assertEquals(
            PrivacyOptionsAvailability.NOT_REQUIRED,
            PrivacyOptionsPolicy.availability(PrivacyOptionsRequirementStatus.NotRequired)
        )
        assertEquals(
            PrivacyOptionsAvailability.UNKNOWN,
            PrivacyOptionsPolicy.availability(PrivacyOptionsRequirementStatus.Unknown)
        )
        assertEquals(
            PrivacyOptionsAvailability.UNKNOWN,
            PrivacyOptionsPolicy.availability(null)
        )
    }

    @Test
    fun testPrivacyOptionsOutcomeClassification() {
        assertEquals(
            PrivacyOptionsOutcome.DISMISSED,
            PrivacyOptionsPolicy.classifyOutcome(null)
        )
        assertEquals(
            PrivacyOptionsOutcome.NOT_AVAILABLE,
            PrivacyOptionsPolicy.classifyOutcome(ConsentManagerError.FormPresentationNotRequired)
        )
        assertEquals(
            PrivacyOptionsOutcome.ERROR,
            PrivacyOptionsPolicy.classifyOutcome(ConsentManagerError.FormAlreadyShown)
        )
        assertEquals(
            PrivacyOptionsOutcome.ERROR,
            PrivacyOptionsPolicy.classifyOutcome(ConsentManagerError.InternalError())
        )
    }

    @Test
    fun testDebugSettingsInstantiation() {
        val eeaSettings = ConsentDebugSettings(
            geography = ConsentDebugGeography.EEA,
            testDeviceIds = listOf("TEST_DEVICE_1")
        )
        assertEquals(ConsentDebugGeography.EEA, eeaSettings.geography)
        assertEquals(listOf("TEST_DEVICE_1"), eeaSettings.testDeviceIds)

        val usSettings = ConsentDebugSettings(
            geography = ConsentDebugGeography.REGULATED_US_STATE,
            testDeviceIds = listOf("TEST_DEVICE_2")
        )
        assertEquals(ConsentDebugGeography.REGULATED_US_STATE, usSettings.geography)

        val otherSettings = ConsentDebugSettings(
            geography = ConsentDebugGeography.OTHER,
            testDeviceIds = emptyList()
        )
        assertEquals(ConsentDebugGeography.OTHER, otherSettings.geography)
    }

    @Test
    fun testDebugGeographySafetyInManager() {
        // Verifies setDebugGeography call completes cleanly without throwing exceptions
        AppodealInterstitialManager.setDebugGeography(ConsentDebugGeography.EEA, listOf("EMULATOR_1"))
        AppodealInterstitialManager.setDebugGeography(null)
    }
}
