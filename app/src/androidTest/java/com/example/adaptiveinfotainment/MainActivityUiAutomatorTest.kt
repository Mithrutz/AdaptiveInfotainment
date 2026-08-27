package com.example.adaptiveinfotainment

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityUiAutomatorTest {

    @Test
    fun appLaunches_andShowsSpeedLimitButton() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = context.packageManager
            .getLaunchIntentForPackage("com.example.adaptiveinfotainment")
        intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)

        device.wait(
            Until.hasObject(By.text("Set Custom Limit")),
            5000
        )

        val button = device.findObject(By.text("Set Custom Limit"))
        assert(button != null)
    }
}