package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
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
 * Full Espresso test suite for LoginActivity.
 *
 * <p>Tests include:
 * <ul>
 *   <li>Empty email → error shown</li>
 *   <li>Empty password → error shown</li>
 *   <li>Valid user credentials ("user"/"123") → launches UserDashboardActivity</li>
 *   <li>Valid admin credentials ("admin"/"123") → launches AdminDashboardActivity</li>
 * </ul>
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setUp() {
        // Initialize Espresso-Intents before each test
        Intents.init();
        ActivityScenario.launch(LoginActivity.class);
    }

    @After
    public void tearDown() {
        // Release Espresso-Intents resources
        Intents.release();
    }

    @Test
    public void whenEmailEmpty_showEmailError() {
        // Clear email, enter valid password
        onView(withId(R.id.editTextUsername)).perform(clearText());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("123"), closeSoftKeyboard());

        // Click login button
        onView(withId(R.id.buttonLogin)).perform(click());

        // Expect error on email field
        onView(withId(R.id.editTextUsername))
                .check(matches(hasErrorText("Email cannot be empty")));
    }

    @Test
    public void whenPasswordEmpty_showPasswordError() {
        // Enter valid email, clear password
        onView(withId(R.id.editTextUsername))
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword)).perform(clearText());

        // Click login button
        onView(withId(R.id.buttonLogin)).perform(click());

        // Expect error on password field
        onView(withId(R.id.editTextPassword))
                .check(matches(hasErrorText("Password cannot be empty")));
    }

    @Test
    public void validUserCredentials_launchesUserDashboard() {
        // Enter user credentials
        onView(withId(R.id.editTextUsername))
                .perform(typeText("user"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("123"), closeSoftKeyboard());

        // Click login button
        onView(withId(R.id.buttonLogin)).perform(click());
        SystemClock.sleep(10000);

        // Verify that UserDashboardActivity is launched
        intended(hasComponent(UserDashboardActivity.class.getName()));
    }

    @Test
    public void validAdminCredentials_launchesAdminDashboard() {
        // Enter admin credentials
        onView(withId(R.id.editTextUsername))
                .perform(typeText("admin"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("123"), closeSoftKeyboard());

        // Click login button
        onView(withId(R.id.buttonLogin)).perform(click());
        SystemClock.sleep(10000);
        // Verify that AdminDashboardActivity is launched
        intended(hasComponent(AdminDashboardActivity.class.getName()));
    }
}
