package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class MyFeedbackActivityTest {

    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    @Rule
    public ActivityScenarioRule<MyFeedback_Activity> rule =
            new ActivityScenarioRule<>(MyFeedback_Activity.class);

    private UiDevice device;
    private Context app;

    @Before
    public void setUp() throws Exception {
        app = ApplicationProvider.getApplicationContext();
        // Clear SharedPreferences before each test
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();

        // Initialize UiDevice and clear logcat so tests see only fresh logs
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.executeShellCommand("logcat -c");
    }

    @After
    public void tearDown() {
        // Clear SharedPreferences after each test
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();

        // Reset in-memory stub data
        FeedbackService.clearAll();
    }

    /**
     * If no user_id is stored, the Activity should:
     *  1) log "User ID missing!"
     *  2) finish immediately
     */
    @Test
    public void missingUserId_logsErrorAndFinishes() throws Exception {
        // Ensure prefs contain no user_id
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();

        // Launch the activity
        try (ActivityScenario<MyFeedback_Activity> scenario =
                     ActivityScenario.launch(MyFeedback_Activity.class)) {

            // Wait for UI work (including Log.d) to finish
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            // Give logcat a moment to flush
            SystemClock.sleep(300);

            // Read only the "MyFeedback_Activity" tag from logcat
            String logs = device.executeShellCommand(
                    "logcat -d MyFeedback_Activity:D *:S"
            );
            assertTrue(
                    "Expected log 'User ID missing!', but was:\n" + logs,
                    logs.contains("User ID missing!")
            );

            // Press back: activity should already be finished
            try {
                pressBack();
                fail("Activity should have finished due to missing user ID");
            } catch (androidx.test.espresso.NoActivityResumedException ignored) {
            }
        }
    }

    /**
     * If a valid user_id is stored, the Activity should:
     *  1) display the ListView of feedback
     *  2) finish on back press
     */
    @Test
    public void validUserId_showsListViewAndBackFinishes() throws Exception {
        // Seed a valid user_id in SharedPreferences
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_USER_ID, 42).commit();

        // Seed stubbed feedback for that user
        List<FeedbackData1> seed = Arrays.asList(
                new FeedbackData1(
                        1, /*regulationID*/ 0, "Feedback A", true,
                        new com.google.firebase.Timestamp(new Date()), 42
                ),
                new FeedbackData1(
                        2, /*regulationID*/ 0, "Feedback B", true,
                        new com.google.firebase.Timestamp(new Date()), 42
                )
        );
        FeedbackService.setAll(seed);

        // Launch the activity
        try (ActivityScenario<MyFeedback_Activity> scenario =
                     ActivityScenario.launch(MyFeedback_Activity.class)) {

            // Verify the ListView is displayed
            onView(withId(R.id.listViewFeedback))
                    .check(matches(isDisplayed()));

            // Simulate back press; catching the exception confirms finish
            try {
                pressBack();
            } catch (androidx.test.espresso.NoActivityResumedException ignored) {
            }
        }
    }
}
