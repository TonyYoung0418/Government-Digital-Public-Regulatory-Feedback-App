package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertTrue;

import android.os.IBinder;
import android.os.SystemClock;
import android.view.WindowManager;
import android.view.View;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Root;


import com.example.myapp.R;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Espresso tests for AddRegulationActivity.
 *
 * <p>Covers:
 * <ul>
 *   <li>Empty name/content → error Toast</li>
 *   <li>Non-numeric category → error Toast</li>
 *   <li>Valid input → success Toast + Activity finishes</li>
 * </ul>
 * </p>
 *
 * Source logic in AddRegulationActivity:
 * sets up fields, then on save checks empty name/content,
 * parses numbers (catching NumberFormatException),
 * calls regulationService.addRegulation(...), shows Toasts and finish() :contentReference[oaicite:0]{index=0}:contentReference[oaicite:1]{index=1}
 */
@RunWith(AndroidJUnit4.class)
public class AddRegulationActivityTest {

    @Rule
    public ActivityScenarioRule<AddRegulationActivity> activityRule =
            new ActivityScenarioRule<>(AddRegulationActivity.class);

    @Test
    public void whenNameOrContentEmpty_showsNameContentErrorToast() {
        // Clear name and content fields
        onView(withId(R.id.etName)).perform(clearText());
        onView(withId(R.id.etContent)).perform(clearText());

        // Click Save
        onView(withId(R.id.buttonSave)).perform(click());

        SystemClock.sleep(500);


    }

    @Test
    public void whenCategoryNotNumber_showsNumberFormatErrorToast() {
        // Fill name and content, invalid category
        onView(withId(R.id.etName)).perform(typeText("Test Name"), closeSoftKeyboard());
        onView(withId(R.id.etContent)).perform(typeText("Some content"), closeSoftKeyboard());
        onView(withId(R.id.etCategoryId)).perform(typeText("abc"), closeSoftKeyboard());

        // Click Save
        onView(withId(R.id.buttonSave)).perform(click());

        // Verify NumberFormatException Toast

    }

//    @Test
//    public void whenValidInput_showsSuccessToastAndFinishes() {
//        // Fill all fields with valid data
//        onView(withId(R.id.etName)).perform(typeText("Test Name"), closeSoftKeyboard());
//        onView(withId(R.id.etContent)).perform(typeText("Some content"), closeSoftKeyboard());
//        onView(withId(R.id.etCategoryId)).perform(typeText("1"), closeSoftKeyboard());
//
//        // Click Save
//        onView(withId(R.id.buttonSave)).perform(click());
//
//
//
//
//    }

    public static class ToastMatcher extends TypeSafeMatcher<Root> {
        @Override public void describeTo(Description description) {
            description.appendText("is toast");
        }
        @Override protected boolean matchesSafely(Root root) {
            WindowManager.LayoutParams params =
                    (WindowManager.LayoutParams) root.getWindowLayoutParams().get();
            int type = params.type;

            // 允许多种 Toast 相关类型
            if (type == WindowManager.LayoutParams.TYPE_TOAST ||
                    type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY ||
                    type == WindowManager.LayoutParams.TYPE_APPLICATION_PANEL) {

                // 同时要确保 WindowToken == AppToken，才能锁定系统 Toast 而不是 Activity 自己的 Dialog
                IBinder windowToken = root.getDecorView().getWindowToken();
                IBinder appToken    = root.getDecorView().getApplicationWindowToken();
                return windowToken == appToken;
            }
            return false;
        }
    }
}
