package com.example.myapp.view.activity;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class AdminProfileActivityTest {

    @Rule
    public ActivityScenarioRule<Admin_Profile_activity> rule =
            new ActivityScenarioRule<>(
                    // Launch activity with an invalid user_id and TEST_MODE=true
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            Admin_Profile_activity.class)
                            .putExtra("user_id", -1)
                            .putExtra("TEST_MODE", true)
            );

    private UiDevice device;

    @Before
    public void setUp() {
        // Obtain UiDevice instance for reading Logcat
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @Test
    public void invalidUserId_logsErrorAndFinishes() throws Exception {
        // Wait briefly so onCreate() can log and call finish()
        Thread.sleep(200);

        // Dump only our tag’s logs from Logcat
        String logs = device.executeShellCommand(
                "logcat -d AdminProfile:D *:S"
        );

        // Verify that we logged the expected error message
        assertTrue(
                "Expected to find log message 'Invalid user ID' when input is invalid",
                logs.contains("Invalid user ID")
        );

        // Verify that the Activity has finished and is in the DESTROYED state
        assertEquals(
                "Activity should finish on invalid user_id and be DESTROYED",
                Lifecycle.State.DESTROYED,
                rule.getScenario().getState()
        );
    }

    @Test
    public void navigateUp_finishesActivity() throws Exception {
        // Close the initial scenario before relaunching
        rule.getScenario().close();

        // Launch the activity with a valid user_id and TEST_MODE=true
        ActivityScenario<Admin_Profile_activity> scenario =
                ActivityScenario.launch(
                        new Intent(
                                ApplicationProvider.getApplicationContext(),
                                Admin_Profile_activity.class)
                                .putExtra("user_id", 123)
                                .putExtra("TEST_MODE", true)
                );

        try {
            Espresso.pressBack();
        } catch (NoActivityResumedException expected) {
        }

        Thread.sleep(200);

        assertEquals(
                "Activity should finish when Navigate Up (back) is clicked",
                Lifecycle.State.DESTROYED,
                scenario.getState()
        );
    }
}
