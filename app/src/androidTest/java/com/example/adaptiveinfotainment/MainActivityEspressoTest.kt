package com.example.adaptiveinfotainment

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityEspressoTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun currentSpeedCard_isDisplayed() {
        onView(withId(R.id.currentSpeedValue))
            .check(matches(isDisplayed()))
    }

    @Test
    fun speedLimitCard_showsDefaultInitially() {
        onView(withId(R.id.speedLimitValue))
            .check(matches(isDisplayed()))
    }

    @Test
    fun setCustomLimitButton_isClickable() {
        onView(withId(R.id.btnSetLimit))
            .check(matches(isClickable()))
    }

    @Test
    fun settingCustomLimit_updatesSpeedLimitCard() {
        // Open Dialog
        onView(withId(R.id.btnSetLimit)).perform(click())

        // Insert a new value
        onView(withId(R.id.inputSpeedLimit))
            .perform(replaceText("80"))

        // Confirm with save
        onView(withText("Save")).perform(click())

        // Check if a new value appear on card
        onView(withId(R.id.speedLimitValue))
            .check(matches(withText("80 MPH")))

        onView(withId(R.id.speedLimitSource))
            .check(matches(withText("Custom")))
    }
}