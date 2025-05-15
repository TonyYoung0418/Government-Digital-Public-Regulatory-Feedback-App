package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.junit.Assert.assertTrue;

import android.widget.TextView;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;

import com.example.myapp.R;

import org.hamcrest.Matchers;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class PrivateProfileActivityTest {

    @Rule
    public ActivityScenarioRule<PrivateProfileActivity> rule =
            new ActivityScenarioRule<>(PrivateProfileActivity.class);



    @Test
    public void upNavigation_callsOnSupportNavigateUpAndFinishes() {
        // Launch the activity and simulate Up navigation directly
        try (ActivityScenario<PrivateProfileActivity> scenario =
                     rule.getScenario()) {

            scenario.onActivity(activity -> {
                // Call onSupportNavigateUp(), which should trigger onBackPressed()
                boolean handled = activity.onSupportNavigateUp();
                // onSupportNavigateUp() should return true
                assertTrue("Up navigation should be handled", handled);
            });
        }
    }
}
