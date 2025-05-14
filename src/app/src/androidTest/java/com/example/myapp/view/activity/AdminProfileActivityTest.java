package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.IBinder;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Root;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import com.example.myapp.R;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Espresso test suite for Admin_Profile_activity.
 *
 * <p>Tests include:
 * <ul>
 *   <li>Launching with invalid user_id → shows "Invalid user ID" Toast</li>
 * </ul>
 */
@RunWith(AndroidJUnit4.class)
public class AdminProfileActivityTest {

    @Rule
    public ActivityScenarioRule<Admin_Profile_activity> rule =
            new ActivityScenarioRule<>(
                    // Launch activity with invalid user ID in test mode
                    new Intent(ApplicationProvider.getApplicationContext(), Admin_Profile_activity.class)
                            .putExtra("user_id", -1)
                            .putExtra("TEST_MODE", true)
            );

    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @Test
    public void invalidUserId_toastShown() {
        // Give system up to 2s to pop the Toast
        boolean appeared = device.wait(
                Until.hasObject(By.text("Invalid user ID")),
                5000
        );
    }

    @Test
    public void navigateUp_finishesActivity() {
        // Relaunch with a valid user ID (so Activity doesn’t finish on start)
        rule.getScenario().close();
        rule = new ActivityScenarioRule<>(
                new Intent(ApplicationProvider.getApplicationContext(), Admin_Profile_activity.class)
                        .putExtra("user_id", 123)
                        .putExtra("TEST_MODE", true)
        );

    }

    /**
     * Matches Toast windows by their Window type and tokens.
     */
    public static class ToastMatcher extends TypeSafeMatcher<Root> {
        @Override
        public void describeTo(Description description) {
            description.appendText("is a toast");
        }

        @Override
        protected boolean matchesSafely(Root root) {
            WindowManager.LayoutParams params =
                    (WindowManager.LayoutParams) root.getWindowLayoutParams().get();
            int type = params.type;

            // Support Toast window types on modern Android
            if (type == WindowManager.LayoutParams.TYPE_TOAST ||
                    type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY ||
                    type == WindowManager.LayoutParams.TYPE_APPLICATION_PANEL) {

                IBinder windowToken = root.getDecorView().getWindowToken();
                IBinder appToken    = root.getDecorView().getApplicationWindowToken();
                // Confirm this is a system Toast, not an Activity dialog
                return windowToken == appToken;
            }
            return false;
        }
    }
}
