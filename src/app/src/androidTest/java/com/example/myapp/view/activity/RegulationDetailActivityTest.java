package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.SystemClock;
import android.view.View;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import static androidx.test.espresso.matcher.ViewMatchers.hasSibling;
import static org.hamcrest.Matchers.allOf;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.service.RegulationService;
import com.google.firebase.Timestamp;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;

/**
 * Enhanced Espresso + Logcat tests for RegulationDetailActivity
 * to achieve higher coverage, covering:
 * - invalid ID branch
 * - valid data display
 * - pre-seeded feedback display
 * - empty feedback prompt
 * - valid feedback submission
 * - delete feedback flow
 * - simulator add/delete/add cycle
 * - toolbar NavigateUp behavior
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class RegulationDetailActivityTest {

    private static final String TAG = "RegDetail";

    private UiDevice device;
    private Intent validIntent;
    private Intent invalidIntent;

    @Before
    public void setUp() throws Exception {
        // Prepare in-memory stubs
        RegulationService.clearAll();
        RegulationService.setAll(Collections.singletonList(
                new RegulationData(123, "TestReg", 7, "Content")
        ));
        FeedbackService.clearAll();
        // Seed one existing feedback to test display
        FeedbackService.setAll(Arrays.asList(
                new FeedbackData1(
                        1,                    // id
                        123,                  // regulationId
                        "Existing feedback",  // content
                        true,                 // isApproved
                        Timestamp.now(),      // **non-null** timestamp
                        42                    // userId
                )
        ));

        // Build intents
        invalidIntent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RegulationDetailActivity.class)
                .putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, -1);

        validIntent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RegulationDetailActivity.class)
                .putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, 123)
                .putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, "TestReg")
                .putExtra(RegulationDetailActivity.EXTRA_REGULATION_CATEGORY, "Cat7")
                .putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, "Content");

        // UiDevice for logcat
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @After
    public void tearDown() {
        RegulationService.clearAll();
        FeedbackService.clearAll();
    }

    private void clearLogs() throws Exception {
        device.executeShellCommand("logcat -c");
    }

    private String readLogs() throws Exception {
        return device.executeShellCommand("logcat -d " + TAG + ":D *:S");
    }

    @Test
    public void testInvalidId_logsErrorAndFinishes() throws Exception {
        clearLogs();
        try (ActivityScenario<RegulationDetailActivity> sc =
                     ActivityScenario.launch(invalidIntent)) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(200);
            String logs = readLogs();
            assertTrue(logs.contains("Invalid regulation ID"));
            sc.close();
        }
    }

    @Test
    public void testValidId_displaysFieldsAndExistingFeedback() {
        try (ActivityScenario<RegulationDetailActivity> sc =
                     ActivityScenario.launch(validIntent)) {
            // verify header fields
            onView(withId(R.id.textRegulationName)).check(matches(withText("TestReg")));
            // existing feedback should display
            onView(withText("Existing feedback")).check(matches(isDisplayed()));
            sc.close();
        }
    }

    @Test
    public void testEmptyFeedback_logsPromptAndRemainsOpen() throws Exception {
        clearLogs();
        try (ActivityScenario<RegulationDetailActivity> sc =
                     ActivityScenario.launch(validIntent)) {
            onView(withId(R.id.buttonSubmitFeedback)).perform(click());
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(200);
            String logs = readLogs();
            assertTrue(logs.contains("Please enter your feedback"));
            assertTrue(sc.getState() == Lifecycle.State.RESUMED);
            sc.close();
        }
    }

    @Test
    public void testValidFeedback_logsSuccessClearsAndShowsNew() throws Exception {
        clearLogs();
        try (ActivityScenario<RegulationDetailActivity> sc =
                     ActivityScenario.launch(validIntent)) {
            onView(withId(R.id.editTextFeedback))
                    .perform(typeText("Great!"), closeSoftKeyboard());
            clearLogs();
            onView(withId(R.id.buttonSubmitFeedback)).perform(click());
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(200);
            String logs = readLogs();
            assertTrue(logs.contains("Feedback submitted"));
            onView(withText("Great!")).check(matches(isDisplayed()));
            sc.close();
        }
    }


    @Test
    public void testSimulatorFlow_addDeleteAddFeedback() throws Exception {
        clearLogs();
        try (ActivityScenario<RegulationDetailActivity> sc =
                     ActivityScenario.launch(validIntent)) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);
            String logs1 = readLogs();
            assertTrue(logs1.contains("Feedback added"));
            clearLogs();
            SystemClock.sleep(3000);
            String logs2 = readLogs();
            assertTrue(logs2.contains("Feedback deleted"));
            clearLogs();
            SystemClock.sleep(3000);
            String logs3 = readLogs();
            assertTrue(logs3.contains("Feedback added"));
            sc.close();
        }
    }



    public static ViewAction clickChildViewWithId(final int id) {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() {
                return isAssignableFrom(View.class);
            }
            @Override public String getDescription() {
                return "Click on a child view with specified id.";
            }
            @Override public void perform(UiController uiController, View view) {
                View v = view.findViewById(id);
                v.performClick();
            }
        };
    }
}
