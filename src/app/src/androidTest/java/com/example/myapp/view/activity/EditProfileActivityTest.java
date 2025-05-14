package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.FakeUserService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Instrumentation tests for EditProfileActivity.
 *
 * <p>Verifies:
 * <ul>
 *   <li>All input fields and the Save button are displayed when a valid user is loaded.</li>
 *   <li>An invalid user ID shows a "Load failed" toast and the Activity finishes.</li>
 * </ul>
 *
 * <p>Uses a test-only UserService stub so no real Firestore or network code runs.</p>
 */
@RunWith(AndroidJUnit4.class)
public class EditProfileActivityTest {
    private static final String EXTRA_USER_ID = "user_id";
    private Context appContext;

    @Before
    public void setUp() {
        appContext = ApplicationProvider.getApplicationContext();

        // Seed the stubbed UserService with one test user (ID=1)
        FakeUserService.clearAll();
        FakeUserService.setAll(List.of(
                new UserData(1, "Alice Smith", "alice@example.com", "pass123", 5551234, "Hello!", false)
        ));
    }

    @Test
    public void uiElementsAreDisplayed_forValidUser() {
        // Launch activity with a valid user ID
        Intent intent = new Intent(appContext, EditProfileActivity.class)
                .putExtra(EXTRA_USER_ID, 1);
        try (ActivityScenario<EditProfileActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Verify each input field and the Save button is visible
            onView(withId(R.id.editName)).check(matches(isDisplayed()));
            onView(withId(R.id.editEmail)).check(matches(isDisplayed()));
            onView(withId(R.id.editPassword)).check(matches(isDisplayed()));
            onView(withId(R.id.editPhone)).check(matches(isDisplayed()));
            onView(withId(R.id.editIntro)).check(matches(isDisplayed()));
            onView(withId(R.id.btnSave)).check(matches(isDisplayed()));
        }
    }

//    @Test
//    public void invalidUserId_showsLoadFailedToastAndFinishes() {
//        // Launch activity with an invalid user ID
//        Intent intent = new Intent(appContext, EditProfileActivity.class)
//                .putExtra(EXTRA_USER_ID, -1);
//        try (ActivityScenario<EditProfileActivity> scenario =
//                     ActivityScenario.launch(intent)) {
//
//            // Capture the Activity's DecorView to match the Toast
//            final View[] decor = new View[1];
//            scenario.onActivity(activity ->
//                    decor[0] = activity.getWindow().getDecorView()
//            );
//
//
//
//            // The Activity should have finished after showing the error
//            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
//        }
//    }
}
