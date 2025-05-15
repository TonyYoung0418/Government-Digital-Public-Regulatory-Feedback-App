package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.rule.IntentsTestRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumentation tests for UserDashboardActivity.
 *
 * <p>Each test:
 *  1) Writes a valid user_id to SharedPreferences before launch
 *  2) Launches the UserDashboardActivity
 *  3) Performs a click on one dashboard element
 *  4) Verifies the correct Activity is started via an Intent</p>
 *
 *  Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class UserDashboardActivityTest {

    private static final String PREFS_NAME  = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    /**
     * IntentsTestRule will:
     *  - Initialize Espresso-Intents before each test
     *  - Release Espresso-Intents after each test
     * We pass launchActivity=false so we can set SharedPreferences in @Before.
     */
    @Rule
    public IntentsTestRule<UserDashboardActivity> rule =
            new IntentsTestRule<>(
                    UserDashboardActivity.class,
                    /* initialTouchMode */ true,
                    /* launchActivity    */ false
            );

    @Before
    public void setUp() {
        // Write a valid user_id so onCreate() will not finish the Activity immediately
        Context context = ApplicationProvider.getApplicationContext();
        SharedPreferences prefs =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_USER_ID, 123).apply();
    }


    @Test
    public void clickProfileCard_launchesProfileActivity() {
        // Launch the activity
        rule.launchActivity(null);

        // Tap the Profile card and verify Profile_activity is started
        onView(withId(R.id.card_profile)).perform(click());
        intended(hasComponent(Profile_activity.class.getName()));
    }

    @Test
    public void clickFeedbackCard_launchesMyFeedbackActivity() {
        // Launch the activity
        rule.launchActivity(null);

        // Tap the Feedback card and verify MyFeedback_Activity is started
        onView(withId(R.id.card_feedback)).perform(click());
        intended(hasComponent(MyFeedback_Activity.class.getName()));
    }

    @Test
    public void clickRegulationsCard_launchesBrowseActivity() {
        // Launch the activity
        rule.launchActivity(null);

        // Tap the Regulations card and verify BrowseActivity is started
        onView(withId(R.id.card_regulations)).perform(click());
        intended(hasComponent(BrowseActivity.class.getName()));
    }

    @Test
    public void clickSearchCard_launchesSearchActivity() {
        // Launch the activity
        rule.launchActivity(null);

        // Tap the Search card and verify Search_Activity is started
        onView(withId(R.id.card_search)).perform(click());
        intended(hasComponent(Search_Activity.class.getName()));
    }

    @Test
    public void clickChatButton_launchesChatActivity() {
        // Launch the activity
        rule.launchActivity(null);

        // Tap the AI Chat button and verify ChatActivity is started
        onView(withId(R.id.button_chat_ai)).perform(click());
        intended(hasComponent(ChatActivity.class.getName()));
    }
}
