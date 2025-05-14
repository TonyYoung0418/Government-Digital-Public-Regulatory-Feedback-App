package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

/**
 * Now asserts on logcat entries instead of Toasts.
 */
@RunWith(AndroidJUnit4.class)
public class FeedbackDetailActivityTest {

    // UIAutomator device to read logcat
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<FeedbackDetailActivity> rule =
            new ActivityScenarioRule<>(
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            FeedbackDetailActivity.class
                    )
                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, 1)
                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, "Sample")
                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, 99)
                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP, 0L)
                            .putExtra(FeedbackDetailActivity.EXTRA_REGULATION_NAME, "TestReg")
            );

    @Before
    public void setUp() throws IOException {
        // 1) Initialize UiDevice and clear existing logcat
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.executeShellCommand("logcat -c");
    }

    @Test
    public void invalidId_logsErrorAndFinishes() throws Exception {
        // 1) Clear logcat
        device.executeShellCommand("logcat -c");

        // 2) Launch with invalid ID (no TEST_MODE needed, we expect finish())
        Intent badIntent = new Intent(
                ApplicationProvider.getApplicationContext(),
                FeedbackDetailActivity.class
        ).putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, -1);

        try (ActivityScenario<FeedbackDetailActivity> scenario =
                     ActivityScenario.launch(badIntent)) {

            // 3) Give it a moment to run onCreate() and log
            Thread.sleep(200);

            // 4) Grab only our tag’s entries from logcat
            String logs =
                    device.executeShellCommand(
                            "logcat -d FeedbackDetailActivity:D *:S"
                    );
            assertTrue(
                    "Should have logged invalid‐ID error",
                    logs.contains("Error: Invalid feedback ID")
            );

            // 5) Assert that the Activity is now destroyed
            assertEquals(
                    "Activity should have been destroyed on invalid ID",
                    Lifecycle.State.DESTROYED,
                    scenario.getState()
            );
        }
    }

    @Test
    public void emptyComment_logsPrompt() throws Exception {
        // 1) Click Submit without typing any comment
        onView(withId(R.id.buttonSubmitComment)).perform(click());

        // small pause
        Thread.sleep(200);

        // 2) Check that logcat has our prompt
        String logs = device.executeShellCommand("logcat -d FeedbackDetailActivity:D *:S");
        assertTrue(logs.contains("Prompt: Please enter your comment"));
    }

    @Test
    public void validComment_logsSuccessAndClearsInput() throws Exception {
        // 1) Type text then submit
        onView(withId(R.id.editTextComment))
                .perform(typeText("Looks good"), closeSoftKeyboard());
        onView(withId(R.id.buttonSubmitComment)).perform(click());

        Thread.sleep(200);

        // 2) Assert log contains success
        String logs = device.executeShellCommand("logcat -d FeedbackDetailActivity:D *:S");
        assertTrue(logs.contains("Success: Comment submitted successfully"));

        // 3) And verify that the EditText was cleared
        onView(withId(R.id.editTextComment))
                .check(matches(withText("")));
    }
}
