package com.subtrack.core.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddEditSubscriptionAutoSavePolicyTest {

    @Test
    fun newSubscription_onFirstStep_doesNotAutoSave() {
        assertFalse(
            shouldAutoSaveSubscriptionForm(
                isEditingExisting = false,
                hasVisitedSecondStep = false,
                currentStepIndex = 0
            )
        )
    }

    @Test
    fun newSubscription_whenOnSecondStep_autoSaves() {
        assertTrue(
            shouldAutoSaveSubscriptionForm(
                isEditingExisting = false,
                hasVisitedSecondStep = true,
                currentStepIndex = 1
            )
        )
    }

    @Test
    fun newSubscription_returningToFirstStepAfterVisitingSecond_keepsAutoSaveActive() {
        assertTrue(
            shouldAutoSaveSubscriptionForm(
                isEditingExisting = false,
                hasVisitedSecondStep = true,
                currentStepIndex = 0
            )
        )
    }

    @Test
    fun editingExistingSubscription_onFirstStep_autoSavesNormally() {
        assertTrue(
            shouldAutoSaveSubscriptionForm(
                isEditingExisting = true,
                hasVisitedSecondStep = false,
                currentStepIndex = 0
            )
        )
    }
}
