package com.crescenzi.esptoolbox.presentation.onboarding

import androidx.lifecycle.ViewModel
import com.crescenzi.esptoolbox.core.AppPreferences
import com.crescenzi.esptoolbox.presentation.DeviceHardwareStatus


/**
 * Holds device states and permissions
 */
class OnboardingViewModel(
    val deviceHardwareStatus: DeviceHardwareStatus,
    private val appPreferences: AppPreferences
) : ViewModel() {

    fun consumeCrossPromo(): Boolean = appPreferences.consumeCrossPromo()
}
