package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.os.SystemClock;

import androidx.lifecycle.ViewModelProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;
import com.example.myapp.viewmodel.ChatViewModel;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

/**
 * Espresso tests for ChatActivity.
 *
 * <p>Tests include:
 * <ul>
 *   <li>Programmatically sending a message via ViewModel → shows in RecyclerView</li>
 *   <li>User types a message and taps Send → input clears and message appears</li>
 * </ul>
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class ChatActivityTest {

    @Rule
    public ActivityScenarioRule<ChatActivity> rule =
            new ActivityScenarioRule<>(ChatActivity.class);

    @Test
    public void programmaticSend_updatesRecyclerView() {
        // Send a message directly through the ViewModel
        rule.getScenario().onActivity(activity -> {
            ChatViewModel vm = new ViewModelProvider(activity)
                    .get(ChatViewModel.class);
            vm.sendMessage("Hello from VM");
        });

        // Wait briefly for LiveData and RecyclerView to update
        SystemClock.sleep(500);

        // Verify the message appears in the list
        onView(withText("Hello from VM"))
                .check(matches(isDisplayed()));
    }

    @Test
    public void userSend_clearsInputAndShowsMessage() {
        // Type into the input field
        onView(withId(R.id.editTextInput))
                .perform(typeText("User message"), closeSoftKeyboard());

        // Tap the send button
        onView(withId(R.id.buttonSend))
                .perform(click());

        // Wait for UI to update
        SystemClock.sleep(500);

        // 1) The new message should be displayed
        onView(withText("User message"))
                .check(matches(isDisplayed()));
        // 2) The input field should have been cleared
        onView(withId(R.id.editTextInput))
                .check(matches(withText("")));
    }

}
