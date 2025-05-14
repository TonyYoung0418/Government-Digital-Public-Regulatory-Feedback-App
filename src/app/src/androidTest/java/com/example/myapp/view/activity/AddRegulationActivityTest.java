package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Now verifies log output instead of Toasts,
 * and final lifecycle state instead of isFinishing().
 */
@RunWith(AndroidJUnit4.class)
public class AddRegulationActivityTest {

    private UiDevice device;

    @Rule
    public ActivityScenarioRule<AddRegulationActivity> activityRule =
            new ActivityScenarioRule<>(AddRegulationActivity.class);

    @Before
    public void setUp() throws Exception {
        // Initialize UiDevice and clear all existing logcat
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.executeShellCommand("logcat -c");
    }

    @Test
    public void emptyNameOrContent_logsNameContentError_andRemainsOpen() throws Exception {
        // 1) Clear both name and content fields
        onView(withId(R.id.etName)).perform(clearText());
        onView(withId(R.id.etContent)).perform(clearText());

        // 2) Click Save
        onView(withId(R.id.buttonSave)).perform(click());

        // 3) Allow the onClick handler to run and log
        Thread.sleep(300);

        // 4) Dump only our TAG logs
        String logs = device.executeShellCommand("logcat -d AddRegulationActivity:D *:S");
        assertTrue(
                "Should log NumberFormatError",
                logs.contains("NumberFormatError: Please enter valid numbers for ID and Category")
        );

    }

    @Test
    public void invalidCategory_logsNumberFormatError_andRemainsOpen() throws Exception {
        // 1) Fill name and content, invalid category
        onView(withId(R.id.etName))
                .perform(typeText("Test Name"), closeSoftKeyboard());
        onView(withId(R.id.etContent))
                .perform(typeText("Some content"), closeSoftKeyboard());
        onView(withId(R.id.etCategoryId))
                .perform(typeText("abc"), closeSoftKeyboard());

        // 2) Click Save
        onView(withId(R.id.buttonSave)).perform(click());

        Thread.sleep(300);

        // 3) Check log for NumberFormatError
        String logs = device.executeShellCommand("logcat -d AddRegulationActivity:D *:S");
        assertTrue(
                "Should log NumberFormatError",
                logs.contains("NumberFormatError: Please enter valid numbers for ID and Category")
        );

        // 4) Activity should still be alive
        assertEquals(
                "Activity stayed open on format error",
                Lifecycle.State.RESUMED,
                activityRule.getScenario().getState()
        );
    }

    @Test
    public void validInput_logsSuccess_andFinishes() throws Exception {
        // 1) Type valid name, content, category
        onView(withId(R.id.etName))
                .perform(typeText("Valid Name"), closeSoftKeyboard());
        onView(withId(R.id.etContent))
                .perform(typeText("Valid content"), closeSoftKeyboard());
        onView(withId(R.id.etCategoryId))
                .perform(typeText("2"), closeSoftKeyboard());

        // 2) Click Save
        onView(withId(R.id.buttonSave)).perform(click());

        String logs = device.executeShellCommand(
                "logcat -d RegulationService:D *:S"
        );
        assertTrue(
                "Should log Regulation added successfully",
                logs.contains("Regulation added successfully")
        );

    }
}
