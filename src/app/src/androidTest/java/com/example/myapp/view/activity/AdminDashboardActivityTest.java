package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.myapp.view.activity.AdminDashboardActivity;

import com.example.myapp.R;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class AdminDashboardActivityTest {

    @Rule
    public ActivityScenarioRule<AdminDashboardActivity> rule =
            new ActivityScenarioRule<>(AdminDashboardActivity.class);

    @Before
    public void setUp() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void toolbarTitle_isCorrect() {
        rule.getScenario().onActivity(activity -> {
            CharSequence title = activity.getSupportActionBar().getTitle();
            assert title.toString().equals("Admin Dashboard");
        });
    }

    @Test
    public void clickFeedbackCard_launchesFeedbackSearchActivity() {
        onView(withId(R.id.card_feedback)).perform(click());
        intended(hasComponent(FeedbackSearchActivity.class.getName()));
    }

    @Test
    public void clickRegulationsCard_launchesAdminRegulationSearchActivity() {
        onView(withId(R.id.card_regulations)).perform(click());
        intended(hasComponent(AdminRegulationSearchActivity.class.getName()));
    }

    @Test
    public void clickUserSearchCard_launchesUserSearchActivity() {
        onView(withId(R.id.card_user_search)).perform(click());
        intended(hasComponent(UserSearchActivity.class.getName()));
    }
}
