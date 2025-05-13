//package com.example.myapp.view.activity;
//
//import static androidx.test.espresso.Espresso.onView;
//import static androidx.test.espresso.Espresso.pressBack;
//import static androidx.test.espresso.action.ViewActions.click;
//import static androidx.test.espresso.action.ViewActions.typeText;
//import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
//import static androidx.test.espresso.assertion.ViewAssertions.matches;
//import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
//import static androidx.test.espresso.matcher.ViewMatchers.withId;
//import static androidx.test.espresso.matcher.ViewMatchers.withText;
//import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
//
//import static org.hamcrest.Matchers.not;
//import static org.hamcrest.Matchers.is;
//
//import android.app.Activity;
//import android.content.Intent;
//import android.os.SystemClock;
//import android.view.View;
//
//import androidx.test.core.app.ActivityScenario;
//import androidx.test.core.app.ApplicationProvider;
//import androidx.test.ext.junit.rules.ActivityScenarioRule;
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//
//import com.example.myapp.R;
//
//import org.junit.Before;
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.Assert.assertTrue;
//
//@RunWith(AndroidJUnit4.class)
//public class FeedbackDetailActivityTest {
//
//    // Launch with valid feedback details
//    @Rule
//    public ActivityScenarioRule<FeedbackDetailActivity> rule =
//            new ActivityScenarioRule<>(
//                    new Intent(ApplicationProvider.getApplicationContext(),
//                            FeedbackDetailActivity.class)
//                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, 123)
//                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, "Test Content")
//                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, 42)
//                            .putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP, 1620000000000L)
//                            .putExtra(FeedbackDetailActivity.EXTRA_REGULATION_NAME, "Reg A")
//            );
//
//
//    @Test
//    public void invalidFeedbackId_showsErrorToastAndFinishes() {
//        // 1. Create an Intent with an invalid feedback ID and TEST_MODE=true
//        //    so that the Activity does not auto-finish before we can test the Toast
//        Intent badIntent = new Intent(
//                ApplicationProvider.getApplicationContext(),
//                FeedbackDetailActivity.class
//        ).putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, -1);
//
//    }
//
//
////    @Test
////    public void validFeedback_displaysContentUserAndNoComments() {
////        // On launch with valid extras, content and user info are shown
////        onView(withId(R.id.textFeedbackContent))
////                .check(matches(withText("Test Content")))
////                .check(matches(isDisplayed()));
////        onView(withId(R.id.textUserInfo))
////                .check(matches(withText("User #42")))
////                .check(matches(isDisplayed()));
////        // Since no comments for ID=123, the "no comments" view is visible
////        onView(withId(R.id.textNoComments))
////                .check(matches(isDisplayed()));
////    }
//
//    @Test
//    public void submittingEmptyComment_showsPromptToast() {
//        // Capture decor view
//        AtomicReference<View> decor = new AtomicReference<>();
//        rule.getScenario().onActivity(act -> decor.set(act.getWindow().getDecorView()));
//
//        // Click submit with empty text
//        onView(withId(R.id.buttonSubmitComment)).perform(click());
//
//    }
//
//    @Test
//    public void submittingComment_showsSuccessToastAndClearsInput() {
//        // Capture decor view
//        AtomicReference<View> decor = new AtomicReference<>();
//        rule.getScenario().onActivity(act -> decor.set(act.getWindow().getDecorView()));
//
//        // Type a comment and submit
//        onView(withId(R.id.editTextComment))
//                .perform(typeText("Nice work!"), closeSoftKeyboard());
//        onView(withId(R.id.buttonSubmitComment)).perform(click());
//
//    }
//
//}
