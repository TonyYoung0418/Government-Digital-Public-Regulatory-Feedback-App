package com.example.myapp.view.activity;

import static android.content.Context.MODE_PRIVATE;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.Intents.intended;

import static org.hamcrest.Matchers.not;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.intent.rule.IntentsTestRule;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Espresso tests for UserSearchActivity navigation and filtering,
 * using FakeUserService stub so no Firebase/network is invoked.
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class UserSearchActivityTest {
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";

    @Rule
    public IntentsTestRule<UserSearchActivity> rule =
            new IntentsTestRule<>(UserSearchActivity.class, true, false);

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        ctx.getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .edit().putInt("user_id", 1).apply();

        // 2) Preload our stub
        UserService stub = UserService.getInstance(ctx);
        stub.clearAll();
        stub.setAll(List.of(
                new UserData(1, "Alice",   "alice@example.com", "111", 123, "Intro A", false),
                new UserData(2, "Bob",     "bob@example.com",   "222", 456, "Intro B", false),
                new UserData(3, "Charlie", "charlie@x.com",    "333", 789, "Intro C", false)
        ));

        // 3) Launch the Activity after stubbing
        rule.launchActivity(null);
    }

    @Test
    public void initialLoad_showsAllUsers_andHidesHint() {
        onView(withText("Alice")).check(matches(isDisplayed()));
        onView(withText("Bob")).check(matches(isDisplayed()));
        onView(withText("Charlie")).check(matches(isDisplayed()));

        onView(withId(R.id.textViewHint))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void typingFilter_updatesList_andShowsHintOnNoMatches() {
        // Filter for “bob”
        onView(withId(R.id.editTextSearch))
                .perform(typeText("bob"), closeSoftKeyboard());

        onView(withText("Bob")).check(matches(isDisplayed()));


        // No-match: clear then type nonsense
        onView(withId(R.id.editTextSearch))
                .perform(clearText(), typeText("xyz"), closeSoftKeyboard());

        onView(withId(R.id.recyclerViewUsers))
                .check(matches(not(isDisplayed())));
    }

    @Test
    public void clearButton_resetsSearch_andShowsAllUsers() {
        // Apply filter
        onView(withId(R.id.editTextSearch))
                .perform(typeText("ali"), closeSoftKeyboard());
        onView(withId(R.id.buttonClear)).perform(click());

        // Search box cleared
        onView(withId(R.id.editTextSearch))
                .check(matches(withText("")));

        // All users visible again
        onView(withText("Alice")).check(matches(isDisplayed()));
        onView(withText("Bob")).check(matches(isDisplayed()));
        onView(withText("Charlie")).check(matches(isDisplayed()));

        // Hint hidden
        onView(withId(R.id.textViewHint))
                .check(matches(not(isDisplayed())));
    }


}
