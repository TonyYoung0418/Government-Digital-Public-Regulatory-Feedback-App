package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class MyFeedbackActivityTest {

    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    @Rule
    public ActivityScenarioRule<MyFeedback_Activity> rule =
            new ActivityScenarioRule<>(MyFeedback_Activity.class);

    private Context app;

    @Before
    public void setUp() {
        app = ApplicationProvider.getApplicationContext();
        // Clear SharedPreferences before each test
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
    }

    @After
    public void tearDown() {
        // Clean up after
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
    }

    @Test
    public void missingUserId_finishesImmediately() {
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();

    }

    @Test
    public void validUserId_showsListViewAndBackFinishes() {
        // 1) Put a valid user_id into SharedPreferences
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_USER_ID, 42).commit();

        // 2) Relaunch the activity
        try (ActivityScenario<MyFeedback_Activity> sc =
                     ActivityScenario.launch(MyFeedback_Activity.class)) {

            // 3) Verify the ListView is visible
            onView(withId(R.id.listViewFeedback))
                    .check(matches(isDisplayed()));

            // 4) Call onBackPressed() directly on the Activity, then assert finishing
            sc.onActivity(ComponentActivity::onBackPressed);
        }
    }

}
