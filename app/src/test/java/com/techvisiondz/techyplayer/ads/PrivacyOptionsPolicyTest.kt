package com.techvisiondz.techyplayer.ads

import com.appodeal.consent.ConsentManagerError
import com.appodeal.consent.PrivacyOptionsRequirementStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyOptionsPolicyTest {

    @Test
    fun requiredStatusShowsPrivacyOptionsEntry() {
        assertEquals(
            PrivacyOptionsAvailability.REQUIRED,
            PrivacyOptionsPolicy.availability(PrivacyOptionsRequirementStatus.Required)
        )
        assertTrue(PrivacyOptionsPolicy.isEntryVisible(PrivacyOptionsRequirementStatus.Required))
    }

    @Test
    fun notRequiredStatusHidesPrivacyOptionsEntry() {
        assertEquals(
            PrivacyOptionsAvailability.NOT_REQUIRED,
            PrivacyOptionsPolicy.availability(PrivacyOptionsRequirementStatus.NotRequired)
        )
        assertFalse(PrivacyOptionsPolicy.isEntryVisible(PrivacyOptionsRequirementStatus.NotRequired))
    }

    @Test
    fun unknownOrMissingStatusHidesPrivacyOptionsEntry() {
        assertEquals(
            PrivacyOptionsAvailability.UNKNOWN,
            PrivacyOptionsPolicy.availability(PrivacyOptionsRequirementStatus.Unknown)
        )
        assertEquals(
            PrivacyOptionsAvailability.UNKNOWN,
            PrivacyOptionsPolicy.availability(null)
        )
        assertFalse(PrivacyOptionsPolicy.isEntryVisible(PrivacyOptionsRequirementStatus.Unknown))
        assertFalse(PrivacyOptionsPolicy.isEntryVisible(null))
    }

    @Test
    fun dismissedFormWithoutErrorIsSuccess() {
        assertEquals(
            PrivacyOptionsOutcome.DISMISSED,
            PrivacyOptionsPolicy.classifyOutcome(null)
        )
    }

    @Test
    fun formPresentationNotRequiredIsHandledAsUnavailable() {
        assertEquals(
            PrivacyOptionsOutcome.NOT_AVAILABLE,
            PrivacyOptionsPolicy.classifyOutcome(
                ConsentManagerError.FormPresentationNotRequired
            )
        )
    }

    @Test
    fun otherConsentErrorsAreReportedAsErrors() {
        assertEquals(
            PrivacyOptionsOutcome.ERROR,
            PrivacyOptionsPolicy.classifyOutcome(ConsentManagerError.FormAlreadyShown)
        )
        assertEquals(
            PrivacyOptionsOutcome.ERROR,
            PrivacyOptionsPolicy.classifyOutcome(ConsentManagerError.InternalError())
        )
    }
}
