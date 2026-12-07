package com.goldencrust.app.testing

import com.goldencrust.app.domain.onboarding.OnboardingRepository
import kotlin.jvm.JvmName

class FakeOnboardingRepository(
    @set:JvmName("setCompletedValue")
    var completed: Boolean = false
) : OnboardingRepository {
    override fun isCompleted(): Boolean = completed
    override fun setCompleted(completed: Boolean) {
        this.completed = completed
    }
}