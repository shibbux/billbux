package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("BillBux", appName)
    }

    @Test
    fun `onboarding persistence lifecycle test`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferences(context)
        prefs.clear()

        // Fresh install: onboarding not complete
        assertFalse(prefs.isOnboardingCompleted())
        assertEquals("", prefs.getUserName())

        // Save onboarding
        val saved = prefs.saveOnboarding("Shivam")
        assertTrue(saved)
        assertTrue(prefs.isOnboardingCompleted())
        assertEquals("Shivam", prefs.getUserName())

        // Reopen app (new instance reading prefs): remains complete
        val prefsReopened = UserPreferences(context)
        assertTrue(prefsReopened.isOnboardingCompleted())
        assertEquals("Shivam", prefsReopened.getUserName())

        // Update profile name
        prefsReopened.updateUserName("Shivam Gupta")
        assertEquals("Shivam Gupta", prefsReopened.getUserName())
        assertTrue(prefsReopened.isOnboardingCompleted())
    }
}
