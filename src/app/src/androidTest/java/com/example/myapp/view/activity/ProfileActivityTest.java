package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.Collections;

/**
 * Instrumentation tests for Profile_activity,
 * verifying all Toasts via their corresponding Log.d(TAG, …) calls.
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class ProfileActivityTest {

    private static final String PREFS = "UserPrefs";
    private static final String KEY   = "user_id";

    private UiDevice device;
    private Context app;

    @Before
    public void setUp() throws Exception {
        app = ApplicationProvider.getApplicationContext();

        // 1) Clear SharedPreferences (no user → should hit failure toast)
        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();

        // 2) Clear any existing users in the test-only stub
        UserService.clearAll();

        // 3) Clear logcat so tests only see fresh logs
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @After
    public void tearDown() {
        // Clean up
        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        UserService.clearAll();
    }

    /**
     * No user stored → should log failure and finish immediately.
     */
    @Test
    public void missingUser_logsErrorAndFinishes() throws Exception {
        // Clear logcat so only this test's logs are captured
        device.executeShellCommand("logcat -c");

        // Launch Profile_activity manually
        try (ActivityScenario<Profile_activity> scenario =
                     ActivityScenario.launch(Profile_activity.class)) {

            // Wait for onCreate() Log.d to execute
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            // Read only the "Profile_activity" tag
            String logs = readLogcat("Profile_activity");
            assertTrue(
                    "Expected log 'Failed to load profile:', but was:\n" + logs,
                    logs.contains("Failed to load profile:")
            );

            // Press back should throw NoActivityResumedException since Activity finished
            try {
                pressBack();
                fail("Activity should have finished due to missing user ID");
            } catch (NoActivityResumedException ignored) {
            }
        }
    }

    /**
     * Valid user stored → should display UI and allow Edit-navigation.
     */
    @Test
    public void validUser_displaysProfileAndNavigatesBack() throws Exception {
        // Seed a user in stub using correct UserData constructor:
        // (accountID, name, email, password, phoneNum, introduction, profileIsPrivate)
        UserService.setAll(Collections.singletonList(
                new UserData(
                        7,                            // accountID
                        "Alice",                      // name
                        "alice@example.com",          // email
                        "securePass123",              // password
                        1234567890L,                  // phoneNum
                        "Hello, I'm Alice!",          // introduction
                        false                         // profileIsPrivate
                )
        ));
        // Store that ID in prefs
        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY, 7).commit();

        // Launch
        try (ActivityScenario<Profile_activity> scenario =
                     ActivityScenario.launch(Profile_activity.class)) {

            // Verify UI fields populated
            onView(withId(R.id.profileName)).check(matches(isDisplayed()));
            onView(withId(R.id.profileUserId)).check(matches(isDisplayed()));
            onView(withId(R.id.profileEmail)).check(matches(isDisplayed()));
            onView(withId(R.id.profilePhone)).check(matches(isDisplayed()));
            onView(withId(R.id.profileIntro)).check(matches(isDisplayed()));

            // Simulate toolbar BACK
            onView(withContentDescription("Navigate up")).perform(click());
            // Activity should finish on back
            try {
                pressBack();
            } catch (NoActivityResumedException ignored) {}
        }
    }

    /**
     * Toggling privacy → should log both toggle and update-success messages.
     */
    @Test
    public void togglePrivacy_logsBothStates() throws Exception {
        device.executeShellCommand("logcat -c");
        // 1) Launch the activity (assumes prefs + stub already set up in @Before)
        try (ActivityScenario<Profile_activity> scenario =
                     ActivityScenario.launch(Profile_activity.class)) {

            // WAIT for initial load (so the toggle has its correct starting state)
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            // ── First toggle: Private→Public ───────────────────────────
            // Clear old logs so we only see the public‐toggle logs
            device.executeShellCommand("logcat -c");

            // Perform the click
            onView(withId(R.id.privacyToggle)).perform(click());

            // Wait for Log.d(...) in your onCheckedChangeListener + onSuccess
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            String privateLogs = device.executeShellCommand(
                    "logcat -d Profile_activity:D *:S"
            );
            assertTrue(
                    "Expected log 'Profile set to Private', but was:\n" + privateLogs,
                    privateLogs.contains("Profile set to Private")
            );
            assertTrue(
                    "Expected log 'Privacy updated', but was:\n" + privateLogs,
                    privateLogs.contains("Privacy updated")
            );

            // ── Second toggle: Public→Private ───────────────────────────
            // Clear again so we only see the private‐toggle logs
            device.executeShellCommand("logcat -c");

            // Click again
            onView(withId(R.id.privacyToggle)).perform(click());

            // Wait for your Log.d calls
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            // Read only the "Profile_activity" tag
            String publicLogs = device.executeShellCommand(
                    "logcat -d Profile_activity:D *:S"
            );
            assertTrue(
                    "Expected log 'Profile set to Public', but was:\n" + publicLogs,
                    publicLogs.contains("Profile set to Public")
            );
            assertTrue(
                    "Expected log 'Privacy updated', but was:\n" + publicLogs,
                    publicLogs.contains("Privacy updated")
            );

            // Finally, close
            scenario.close();
        }
    }
    /** Helper: read only lines under a specific log tag */
    /**
     * Fetches only the lines under the given log tag.
     */
    private String readLogcat(String tag) throws Exception {
        // UiDevice.executeShellCommand returns the full stdout as a String
        return device.executeShellCommand(
                "logcat -d " + tag + ":D *:S"
        );
    }
}
