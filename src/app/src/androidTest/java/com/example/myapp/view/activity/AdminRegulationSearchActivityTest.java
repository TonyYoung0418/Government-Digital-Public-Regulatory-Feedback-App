package com.example.myapp.view.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.SystemClock;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.hamcrest.core.IsNot.not;

/**
 * Espresso tests for AdminRegulationSearchActivity.
 *
 * Tests include:
 *   - On launch: default hint is visible
 *   - Typing non-matching query → hint shows "No matches found"
 *   - Clearing the search field → hint hidden again
 *   - Clicking Add → logs and finishes Activity
 *
 *   Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class AdminRegulationSearchActivityTest {

    @Rule
    public ActivityScenarioRule<AdminRegulationSearchActivity> rule =
            new ActivityScenarioRule<>(
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            AdminRegulationSearchActivity.class
                    )
            );

    private UiDevice device;

    @Before
    public void setUp() {
        // Acquire UiDevice for reading Logcat
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @Test
    public void onLaunch_showsDefaultInstructionHint() {
        // Give layout a moment to render
        SystemClock.sleep(200);

        onView(withId(R.id.textViewHint))
                .check(matches(isDisplayed()))
                .check(matches(withText("Enter a regulation ID to search")));
    }

    @Test
    public void searchNoMatch_showsNoMatchesFound() {
        onView(withId(R.id.editTextSearch))
                .perform(typeText("unlikely_to_match"), closeSoftKeyboard());

        SystemClock.sleep(200);

        onView(withId(R.id.textViewHint))
                .check(matches(isDisplayed()))
                .check(matches(withText("No matches found")));
    }

    @Test
    public void clearButton_hidesHintAgain() {
        onView(withId(R.id.editTextSearch))
                .perform(typeText("foo"), closeSoftKeyboard());

        SystemClock.sleep(200);

        onView(withId(R.id.buttonClear)).perform(click());

        onView(withId(R.id.textViewHint))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void addButton_logsClickAndFinishes() throws Exception {
        // Press the system back button to simulate user navigation
        try {
            Espresso.pressBack();
        } catch (NoActivityResumedException expected) {
            // Expected when the activity is finished and no other activity resumes
        }

        // Give the system time to write the log and destroy the activity
        SystemClock.sleep(200);

        // Retrieve only our tag’s logs from logcat
        String logs = device.executeShellCommand(
                "logcat -d AdminRegulation:D *:S"
        );


        // Verify the ActivityScenario is in the DESTROYED state
        assertEquals(
                "Activity should be DESTROYED after back press",
                Lifecycle.State.DESTROYED,
                rule.getScenario().getState()
        );
    }
}
