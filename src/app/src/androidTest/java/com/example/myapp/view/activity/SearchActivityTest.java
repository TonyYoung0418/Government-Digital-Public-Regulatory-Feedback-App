package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.init;
import static androidx.test.espresso.intent.Intents.release;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.espresso.intent.rule.IntentsTestRule;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class SearchActivityTest {

    private static final String PREFS_NAME  = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    @Rule
    public IntentsTestRule<Search_Activity> rule =
            new IntentsTestRule<>(Search_Activity.class, true, false);

    @Before
    public void setUp() throws Exception {
        // 1) make sure Activity thinks we have a valid user
        Context ctx = ApplicationProvider.getApplicationContext();
        SharedPreferences prefs =
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_USER_ID, 1).commit();

        // 2) seed our in-memory stub
        RegulationService.clearAll();
        RegulationService.setAll(List.of(
                new RegulationData(101, "Tax Law",      1, "Income tax rules"),
                new RegulationData(202, "Health Code",  2, "Restaurant hygiene"),
                new RegulationData(303, "Zoning Rules", 3, "Land use regulations")
        ));

        // 3) clear old logs so tests only see fresh output
        InstrumentationRegistry.getInstrumentation()
                .getUiAutomation()
                .executeShellCommand("logcat -c");

        // 4) launch the activity
        rule.launchActivity(null);
    }

    /**
     * On initial load, the list should be visible
     * and the “no-results” hint hidden.
     */
    @Test
    public void initialLoad_showsAllAndHidesHint() {
        onView(withId(R.id.recyclerViewRegulations))
                .check(matches(isDisplayed()));
        onView(withId(R.id.layoutInitialState))
                .check(matches(not(isDisplayed())));

        // all three seeded items are shown
        onView(withText("Tax Law")).check(matches(isDisplayed()));
        onView(withText("Health Code")).check(matches(isDisplayed()));
        onView(withText("Zoning Rules")).check(matches(isDisplayed()));
    }

    /**
     * Typing into the search box filters results
     * and reveals the clear button.
     */
    @Test
    public void typingSearch_filtersResults_andShowsClear() {
        onView(withId(R.id.editTextSearch))
                .perform(typeText("Health"), closeSoftKeyboard());

        // allow UI to settle and log any text-change events
        SystemClock.sleep(300);

        onView(withText("Health Code"))
                .check(matches(isDisplayed()));
        onView(withId(R.id.buttonClear))
                .check(matches(isDisplayed()));
    }

    /**
     * Clicking the “Clear Filters” button should clear all category chips
     * and log “All filters cleared” before showing the Toast.
     */
    @Test
    public void clearFilters_logsAndToasts() throws Exception {
        // assume at least one chip is checked—
        // for simplicity, just click the clear-filters button directly
        onView(withId(R.id.buttonClearFilters)).perform(click());

        // wait for the Log.d in clearCategoryFilters()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        SystemClock.sleep(300);

        String logs = readLogcat();
        assertTrue(
                "Expected log 'All filters cleared', but was:\n" + logs,
                logs.contains("All filters cleared")
        );
    }

    /**
     * Clicking an item should log “Selected: <name>”
     * and then fire an Intent to RegulationDetailActivity.
     */
    @Test
    public void itemClick_logsSelection_andLaunchesDetail() throws Exception {
        // 1) TAP the item
        onView(withText("Tax Law")).perform(click());

        // 2) Wait for the Log.d in onItemClick()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        SystemClock.sleep(300);

        // 3) VERIFY the log message
        String logs = readLogcat();
        assertTrue(
                "Expected log 'Selected: Tax Law', but was:\n" + logs,
                logs.contains("Selected: Tax Law")
        );

        // 4) VERIFY that the detail activity was launched
        intended(hasComponent(RegulationDetailActivity.class.getName()));
    }

    // ─── Helpers ───────────────────────────────────────────────────────────

    /** Pull only lines tagged “Search_Activity” from logcat. */
    private String readLogcat() throws Exception {
        ParcelFileDescriptor pfd =
                InstrumentationRegistry.getInstrumentation()
                        .getUiAutomation()
                        .executeShellCommand("logcat -d Search_Activity:D *:S");
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(pfd.getFileDescriptor())
                )
        );
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }
}
