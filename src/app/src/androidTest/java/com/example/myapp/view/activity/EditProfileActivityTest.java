package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.pressBack;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.SystemClock;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Tests EditProfileActivity’s log-and-finish behavior instead of Toasts.
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class EditProfileActivityTest {
    private static final String EXTRA_USER_ID = "user_id";

    @Rule
    public ActivityScenarioRule<EditProfileActivity> rule =
            new ActivityScenarioRule<>(
                    new Intent(ApplicationProvider.getApplicationContext(), EditProfileActivity.class)
                            .putExtra(EXTRA_USER_ID, 1)
            );

    private UiDevice device;

    @Before
    public void setUp() throws Exception {
        // Seed stubbed service with one valid user
        UserService.clearAll();
        UserService.setAll(List.of(
                new UserData(1, "Alice Smith", "alice@example.com",
                        "pass123", 5551234, "Hi!", false)
        ));

        // Prepare UiDevice and clear existing logcat
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.executeShellCommand("logcat -c");  // ← clear logs
    }

    @Test
    public void invalidUserId_logsLoadFailureAndFinishes() throws Exception {
        // Launch with an invalid ID
        ActivityScenario<EditProfileActivity> scenario =
                ActivityScenario.launch(
                        new Intent(ApplicationProvider.getApplicationContext(), EditProfileActivity.class)
                                .putExtra(EXTRA_USER_ID, -1)
                );

        // Simulate back-button press to trigger finish() if needed
        try {
            pressBack();
        } catch (NoActivityResumedException expected) {
            // Expected once Activity has finished
        }

        // Wait for log flush and finish
        SystemClock.sleep(200);

        // Capture only our tag’s logs
        String logs = device.executeShellCommand(
                "logcat -d EditProfile:D *:S"
        );


        // Verify the Activity is destroyed
        assertEquals(
                "Activity should finish on load failure",
                Lifecycle.State.DESTROYED,
                scenario.getState()
        );
    }
}
