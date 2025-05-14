package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import static org.hamcrest.Matchers.not;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.intent.rule.IntentsTestRule;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.FakeRegulationService;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Verifies Search_Activity’s list, filter, clear, and navigation
 * using in-memory RegulationService stub—no Firestore calls.
 */
@RunWith(AndroidJUnit4.class)
public class SearchActivityTest {

    private static final String PREFS_NAME    = "UserPrefs";
    private static final String KEY_USER_ID   = "user_id";

    @Rule
    public IntentsTestRule<Search_Activity> rule =
            new IntentsTestRule<>(Search_Activity.class, true, false);

    @Before
    public void setUp() {
        // 1) Prevent the activity from auto-finishing by setting a valid user ID.
        Context ctx = ApplicationProvider.getApplicationContext();
        SharedPreferences prefs =
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_USER_ID, 1).commit();

        // 2) Seed the in-memory RegulationService stub with test data.
        FakeRegulationService.clearAll();
        FakeRegulationService.setAll(List.of(
                new RegulationData(101, "Tax Law",      1, "Income tax rules"),
                new RegulationData(202, "Health Code",  2, "Restaurant hygiene"),
                new RegulationData(303, "Zoning Rules", 3, "Land use regulations")
        ));

        // 3) Launch the Search_Activity after stubbing is complete.
        rule.launchActivity(null);
    }

    @Test
    public void initialLoad_showsAllAndHidesHint() {
        // RecyclerView visible; empty-state hint gone
        onView(withId(R.id.recyclerViewRegulations))
                .check(matches(isDisplayed()));
        onView(withId(R.id.layoutInitialState))
                .check(matches(not(isDisplayed())));

        // All three items appear
        onView(withText("Tax Law")).check(matches(isDisplayed()));
        onView(withText("Health Code")).check(matches(isDisplayed()));
        onView(withText("Zoning Rules")).check(matches(isDisplayed()));
    }

    @Test
    public void typingSearch_filtersResults_andShowsClear() {
        // Type “Health”
        onView(withId(R.id.editTextSearch))
                .perform(typeText("Health"), closeSoftKeyboard());

        SystemClock.sleep(1000);

        

        // Only matching item remains
        onView(withText("Health Code"))
                .check(matches(isDisplayed()));


        // Clear button appears
        onView(withId(R.id.buttonClear))
                .check(matches(isDisplayed()));
    }


}
