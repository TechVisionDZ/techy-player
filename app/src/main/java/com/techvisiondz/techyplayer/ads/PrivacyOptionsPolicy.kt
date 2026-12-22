package com.techvisiondz.techyplayer.ads

import com.appodeal.consent.ConsentManagerError
import com.appodeal.consent.PrivacyOptionsRequirementStatus

/** Whether the active CMP configuration requires an in-app privacy options entry. */
enum class PrivacyOptionsAvailability {
    REQUIRED,
    NOT_REQUIRED,
    UNKNOWN
}

/** Safe outcome of a privacy options request. */
enum class PrivacyOptionsOutcome {
    DISMISSED,
    NOT_AVAILABLE,
    ERROR
}

/**
 * Pure-JVM mapping around Appodeal's consent APIs so UI and tests do not need
 * to interpret SDK enum values or error subtypes directly.
 */
object PrivacyOptionsPolicy {

    fun availability(status: PrivacyOptionsRequirementStatus?): PrivacyOptionsAvailability =
        when (status) {
            PrivacyOptionsRequirementStatus.Required -> PrivacyOptionsAvailability.REQUIRED
            PrivacyOptionsRequirementStatus.NotRequired -> PrivacyOptionsAvailability.NOT_REQUIRED
            else -> PrivacyOptionsAvailability.UNKNOWN
        }

    fun isEntryVisible(status: PrivacyOptionsRequirementStatus?): Boolean =
        availability(status) == PrivacyOptionsAvailability.REQUIRED

    fun classifyOutcome(error: ConsentManagerError?): PrivacyOptionsOutcome =
        when (error) {
            null -> PrivacyOptionsOutcome.DISMISSED
            is ConsentManagerError.FormPresentationNotRequired -> PrivacyOptionsOutcome.NOT_AVAILABLE
            else -> PrivacyOptionsOutcome.ERROR
        }
}
