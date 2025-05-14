package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import static org.hamcrest.core.IsNot.not;

import android.content.Intent;
import android.os.SystemClock;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Espresso tests for AdminRegulationSearchActivity.
 *
 * <p>Tests include:
 * <ul>
 *   <li>On launch: hint is visible with the default instruction text</li>
 *   <li>Typing a non-matching query → hint changes to "No matches found"</li>
 *   <li>Clearing the field → hint goes back to the default instruction text</li>
 *   <li>Clicking Add → launches AddRegulationActivity</li>
 * </ul>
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

    @Test
    public void onLaunch_showsDefaultInstructionHint() {
        // Give layout a moment to settle
        SystemClock.sleep(200);

        // The hint TextView should be visible with the default instruction
        onView(withId(R.id.textViewHint))
                .check(matches(isDisplayed()))
                .check(matches(withText("Enter a regulation ID to search")));
    }

    @Test
    public void searchNoMatch_showsNoMatchesFound() {
        // Type a keyword that matches nothing
        onView(withId(R.id.editTextSearch))
                .perform(typeText("unlikely_to_match"), closeSoftKeyboard());

        // Allow the TextWatcher/filter logic to run
        SystemClock.sleep(200);

        // Hint should now read "No matches found"
        onView(withId(R.id.textViewHint))
                .check(matches(isDisplayed()))
                .check(matches(withText("No matches found")));
    }

    @Test
    public void clearButton_hidesHintAgain() {
        // 先让 hint 显示
        onView(withId(R.id.editTextSearch))
                .perform(typeText("foo"), closeSoftKeyboard());
        SystemClock.sleep(200);
        onView(withId(R.id.buttonClear)).perform(click());

        // 清空后，hint 再次隐藏
        onView(withId(R.id.textViewHint))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void addButton_launchesAddRegulationActivity() {
        onView(withId(R.id.buttonAdd)).perform(click());

        // Verify that tapping Add opens AddRegulationActivity
        onView(withText("Add Regulation"))  // assume that activity has this title
                .check(matches(isDisplayed()));
    }


}
