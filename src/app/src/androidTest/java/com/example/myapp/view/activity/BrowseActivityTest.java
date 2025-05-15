package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withTagValue;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.action.ViewActions.click;
import static org.hamcrest.Matchers.is;

import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Espresso tests for BrowseActivity.
 *
 * <p>Tests include:
 * <ul>
 *   <li>Clicking each category view → launches RegulationsActivity with correct "categoryID" extra</li>
 * </ul>
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class BrowseActivityTest {

    @Rule
    public ActivityScenarioRule<BrowseActivity> rule =
            new ActivityScenarioRule<>(
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            BrowseActivity.class
                    )
            );

    @Before
    public void setUp() {
        // Initialize Espresso-Intents before each test
        Intents.init();
    }

    @After
    public void tearDown() {
        // Release Espresso-Intents
        Intents.release();
    }

    private void clickCategoryAndAssertIntent(String tag, int expectedId) {
        // Click the view with the given tag
        onView(withTagValue(is((Object) tag)))
                .perform(click());

        // Verify RegulationsActivity is started with correct extra
        intended(hasComponent(RegulationsActivity.class.getName()));
        intended(hasExtra("categoryID", expectedId));
    }

    @Test
    public void raisingKidCategory_launchesRegulations_withId1() {
        clickCategoryAndAssertIntent("raising_kid", 1);
    }

    @Test
    public void livingArrangementCategory_launchesRegulations_withId2() {
        clickCategoryAndAssertIntent("living_arrangement", 2);
    }

    @Test
    public void ageingCategory_launchesRegulations_withId3() {
        clickCategoryAndAssertIntent("ageing", 3);
    }

    @Test
    public void workCategory_launchesRegulations_withId4() {
        clickCategoryAndAssertIntent("work", 4);
    }

    @Test
    public void educationCategory_launchesRegulations_withId5() {
        clickCategoryAndAssertIntent("education", 5);
    }

    @Test
    public void healthCategory_launchesRegulations_withId6() {
        clickCategoryAndAssertIntent("health", 6);
    }


}
