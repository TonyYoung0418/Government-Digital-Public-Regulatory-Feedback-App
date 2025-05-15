package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import android.content.Intent;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;
import com.example.myapp.service.CommentService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumentation tests for FeedbackDetailActivity,
 * verifying all Toast-based interactions by asserting on Logcat output
 * and using the in-memory CommentService stub (no Firebase network calls).
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class FeedbackDetailActivityTest {

    private static final String TAG = "FeedbackDetailActivity";

    private UiDevice device;
    private Intent validIntent;

    @Before
    public void setUp() throws Exception {
        // 1) Obtain UiDevice and clear previous logcat entries
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.executeShellCommand("logcat -c");

        // 2) Reset the in-memory CommentService stub
        CommentService.clearAll();

        // 3) Prepare a valid Intent for launching the Activity
        validIntent = new Intent(
                ApplicationProvider.getApplicationContext(),
                FeedbackDetailActivity.class
        )
                .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, 1)
                .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, "Sample feedback")
                .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, 99)
                .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP, 1620000000000L)
                .putExtra(FeedbackDetailActivity.EXTRA_REGULATION_NAME, "TestRegulation");
    }

    /**
     * Launching with an invalid feedback ID should:
     * 1) log "Error: Invalid feedback ID"
     * 2) finish immediately (pressBack → NoActivityResumedException)
     */
    @Test
    public void testInvalidId_logsErrorAndFinishes() throws Exception {
        // Clear logs again to isolate this test
        device.executeShellCommand("logcat -c");

        Intent badIntent = new Intent(validIntent)
                .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, -1);

        try (ActivityScenario<FeedbackDetailActivity> scenario =
                     ActivityScenario.launch(badIntent)) {

            // Allow onCreate() and Log.d() to execute
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(200);

            // Read only our TAG from logcat
            String logs = device.executeShellCommand(
                    "logcat -d " + TAG + ":D *:S"
            );
            assertTrue(
                    "Expected log 'Error: Invalid feedback ID', but was:\n" + logs,
                    logs.contains("Error: Invalid feedback ID")
            );

            // Activity should have been destroyed
            try {
                pressBack();
                fail("Activity should have finished on invalid ID");
            } catch (androidx.test.espresso.NoActivityResumedException ignored) {
            }
        }
    }

    /**
     * Tapping Submit with an empty comment should:
     * 1) log "Prompt: Please enter your comment"
     * 2) leave the Activity open
     */
    @Test
    public void testEmptyComment_logsPromptAndRemainsOpen() throws Exception {
        try (ActivityScenario<FeedbackDetailActivity> scenario =
                     ActivityScenario.launch(validIntent)) {

            // Clear logs to capture only this interaction
            device.executeShellCommand("logcat -c");

            // Click Submit without typing
            onView(withId(R.id.buttonSubmitComment)).perform(click());

            // Allow the click handler to run and log
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(200);

            String logs = device.executeShellCommand(
                    "logcat -d " + TAG + ":D *:S"
            );
            assertTrue(
                    "Expected log 'Prompt: Please enter your comment', but was:\n" + logs,
                    logs.contains("Prompt: Please enter your comment")
            );

            // Activity should still be resumed
            assertEquals(
                    "Activity should remain open on empty comment",
                    androidx.lifecycle.Lifecycle.State.RESUMED,
                    scenario.getState()
            );
        }
    }

    /**
     * Typing a valid comment and tapping Submit should:
     * 1) log "Success: Comment submitted successfully"
     * 2) clear the input field
     * 3) display the new comment in the RecyclerView
     */
    @Test
    public void testValidComment_logsSuccessClearsInputAndDisplays() throws Exception {
        try (ActivityScenario<FeedbackDetailActivity> scenario =
                     ActivityScenario.launch(validIntent)) {

            // Enter comment text
            onView(withId(R.id.editTextComment))
                    .perform(typeText("Looks good"), closeSoftKeyboard());
            // Clear logs to capture only this submission
            device.executeShellCommand("logcat -c");

            // Click Submit
            onView(withId(R.id.buttonSubmitComment)).perform(click());

            // Allow the submit logic to run and log
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(200);

            String logs = device.executeShellCommand(
                    "logcat -d " + TAG + ":D *:S"
            );
            assertTrue(
                    "Expected log 'Success: Comment submitted successfully', but was:\n" + logs,
                    logs.contains("Success: Comment submitted successfully")
            );

            // Verify that the input field was cleared
            onView(withId(R.id.editTextComment)).check(matches(withText("")));

            // Finally, the new comment should appear in the list
            onView(withText("Looks good")).check(matches(isDisplayed()));
        }
    }
}
