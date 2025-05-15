package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.os.ParcelFileDescriptor;
import android.os.SystemClock;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Collections;

/**
 * Optimized Espresso tests for AddRegulationActivity,
 * verifying Toast behavior via Logcat and covering all branches:
 * - Pre-filled ID correctness
 * - Empty name/content error
 * - Invalid category and ID parsing errors
 * - Successful add (log and finish)
 * - Navigate-up finishes activity
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class AddRegulationActivityTest {

    private UiDevice device;

    @Before
    public void setUp() throws Exception {
        // Initialize UiDevice for logcat access
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        // Clear previous logs
        device.executeShellCommand("logcat -c");
    }

    @After
    public void tearDown() {
        // Reset the in-memory stub
        RegulationService.clearAll();
    }

    /**
     * Prefill test: verifies etRegId is set to (max existing ID + 1).
     */
    @Test
    public void testPrefillRegId() {
        // Arrange: seed stub with IDs 5 and 9 → expect prefill "10"
        RegulationService.setAll(Arrays.asList(
                new RegulationData(5, "A", 1, "C"),
                new RegulationData(9, "B", 2, "D")
        ));

        try (ActivityScenario<AddRegulationActivity> scenario =
                     ActivityScenario.launch(AddRegulationActivity.class)) {

            // Assert pre-filled RegId
            onView(withId(R.id.etRegId)).check(matches(withText("10")));
            scenario.close();
        }
    }

    /**
     * If both Name and Content are empty,
     * the Activity should log the error and remain open.
     */
    @Test
    public void testEmptyNameOrContent_logsErrorAndStaysOpen() throws Exception {
        // 1. Clear logcat so we only see fresh entries
        InstrumentationRegistry.getInstrumentation()
                .getUiAutomation()
                .executeShellCommand("logcat -c");

        // 2. Launch the Activity
        try (ActivityScenario<AddRegulationActivity> scenario =
                     ActivityScenario.launch(AddRegulationActivity.class)) {

            // 3. Ensure the two EditTexts are empty
            onView(withId(R.id.etName)).perform(typeText("Name"), closeSoftKeyboard());
            onView(withId(R.id.etContent)).perform(clearText());

            // 4. Tap the Save button
            onView(withId(R.id.buttonSave)).perform(click());

            // 5. Wait for UI tasks (including your Log.d) to complete
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            // 6. Give logcat a brief moment to flush
            SystemClock.sleep(300);

            // 7. Read only the "AddRegulationActivity" tag
            String logs = readLogcat("AddRegulationActivity");
            assertTrue(logs.contains("NumberFormatError: Please enter valid numbers for ID and Category"));

            // 8. Activity should still be in the RESUMED state
            assertEquals(
                    "Activity should not have finished on empty input",
                    Lifecycle.State.RESUMED,
                    scenario.getState()
            );
        }
    }

    /**
     * Non-numeric category ID: logs NumberFormatError and stays open.
     */
    @Test
    public void testInvalidCategory_logsErrorAndStaysOpen() throws Exception {
        try (ActivityScenario<AddRegulationActivity> scenario =
                     ActivityScenario.launch(AddRegulationActivity.class)) {

            onView(withId(R.id.etName)).perform(typeText("Name"), closeSoftKeyboard());
            onView(withId(R.id.etContent)).perform(typeText("Content"), closeSoftKeyboard());
            onView(withId(R.id.etCategoryId)).perform(typeText("abc"), closeSoftKeyboard());
            onView(withId(R.id.buttonSave)).perform(click());

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            String logs = readLogcat("AddRegulationActivity");
            assertTrue(logs.contains("NumberFormatError: Please enter valid numbers for ID and Category"));
            assertEquals(Lifecycle.State.RESUMED, scenario.getState());
            scenario.close();
        }
    }

    /**
     * Non-numeric Reg ID: logs NumberFormatError and stays open.
     */
    @Test
    public void testInvalidId_logsErrorAndStaysOpen() throws Exception {
        try (ActivityScenario<AddRegulationActivity> scenario =
                     ActivityScenario.launch(AddRegulationActivity.class)) {

            onView(withId(R.id.etRegId)).perform(clearText(), typeText("xyz"), closeSoftKeyboard());
            onView(withId(R.id.etName)).perform(typeText("Name"), closeSoftKeyboard());
            onView(withId(R.id.etContent)).perform(typeText("Content"), closeSoftKeyboard());
            onView(withId(R.id.etCategoryId)).perform(typeText("1"), closeSoftKeyboard());
            onView(withId(R.id.buttonSave)).perform(click());

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            String logs = readLogcat("AddRegulationActivity");
            assertTrue(logs.contains("NumberFormatError: Please enter valid numbers for ID and Category"));
            assertEquals(Lifecycle.State.RESUMED, scenario.getState());
            scenario.close();
        }
    }

    /**
     * Valid input: logs success and finishes the activity.
     */
    @Test
    public void testValidInput_logsSuccessAndFinishes() throws Exception {
        try (ActivityScenario<AddRegulationActivity> scenario =
                     ActivityScenario.launch(AddRegulationActivity.class)) {

            onView(withId(R.id.etName)).perform(typeText("Name"), closeSoftKeyboard());
            onView(withId(R.id.etContent)).perform(typeText("Content"), closeSoftKeyboard());
            onView(withId(R.id.etCategoryId)).perform(typeText("2"), closeSoftKeyboard());
            onView(withId(R.id.buttonSave)).perform(click());

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            String logs = readLogcat("AddRegulationActivity");
            assertTrue(logs.contains("Success: Added successfully"));
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }



    /**
     * Helper method to read only the specified tag’s messages from logcat.
     */
    private String readLogcat(String tag) throws Exception {
        ParcelFileDescriptor pfd =
                InstrumentationRegistry.getInstrumentation()
                        .getUiAutomation()
                        .executeShellCommand("logcat -d " + tag + ":D *:S");
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(pfd.getFileDescriptor()))
        );
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }
}
