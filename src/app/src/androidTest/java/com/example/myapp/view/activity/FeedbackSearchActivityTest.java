//package com.example.myapp.view.activity;
//
//import static androidx.test.espresso.Espresso.onView;
//import static androidx.test.espresso.Espresso.onData;
//import static androidx.test.espresso.Espresso.pressBack;
//import static androidx.test.espresso.action.ViewActions.click;
//import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
//import static androidx.test.espresso.action.ViewActions.typeText;
//import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
//import static androidx.test.espresso.matcher.ViewMatchers.withId;
//import static androidx.test.espresso.matcher.ViewMatchers.withText;
//import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
//import static androidx.test.espresso.assertion.ViewAssertions.matches;
//import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
//import static androidx.test.espresso.intent.Intents.intended;
//import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
//
//
//import java.lang.reflect.Field;
//import java.lang.reflect.Method;
//import java.lang.reflect.InvocationTargetException;
//import java.util.Collections;
//import java.util.List;
//
//import androidx.test.core.app.ActivityScenario;
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import androidx.test.ext.junit.rules.ActivityScenarioRule;
//import android.os.SystemClock;
//
//import static org.hamcrest.Matchers.anything;
//
//import androidx.test.espresso.intent.Intents;
//
//
//import com.example.myapp.R;
//import com.example.myapp.model.FeedbackData1;
//import com.example.myapp.service.FeedbackService;
//import com.example.myapp.view.adapter.FeedbackAdapter;
//import com.example.myapp.view.adapter.FeedbackDataAdapter;
//
//import org.junit.After;
//import org.junit.Before;
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.lang.reflect.Field;
//import java.lang.reflect.Method;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.hamcrest.Matchers.not;
//import static org.junit.Assert.assertTrue;
//
///**
// * Espresso tests for FeedbackSearchActivity.
// *
// * <p>Tests include:
// * <ul>
// *   <li>Initial state: noResultsText is hidden, feedbackListCard is visible</li>
// *   <li>Typing a non-match query → noResultsText becomes visible, list card hides</li>
// *   <li>Clicking Clear → restores list card visibility and hides noResultsText</li>
// *   <li>Clicking a list item → launches FeedbackDetailActivity</li>
// * </ul>
// */
//@RunWith(AndroidJUnit4.class)
//public class FeedbackSearchActivityTest {
//
//    private static final long SEARCH_DELAY = 500;
//
//    @Rule
//    public ActivityScenarioRule<FeedbackSearchActivity> rule =
//            new ActivityScenarioRule<>(FeedbackSearchActivity.class);
//
//    @Before
//    public void setUp() {
//        // Initialize Espresso-Intents for intent verification
//        Intents.init();
//    }
//
//    @After
//    public void tearDown() {
//        // Release Espresso-Intents
//        Intents.release();
//    }
//
//    @Test
//    public void initialState_showsListAndHidesNoResults() {
//        // At launch, the "no results" text should be gone, and the list card visible
//        onView(withId(R.id.textNoResults))
//                .check(matches(not(isDisplayed())));
//        onView(withId(R.id.feedbackListCard))
//                .check(matches(isDisplayed()));
//    }
//
//    @Test
//    public void searchNoMatch_showsNoResultsAndHidesList() {
//        // Type a query that matches nothing
//        onView(withId(R.id.editTextSearch))
//                .perform(typeText("unlikely_to_match"), closeSoftKeyboard());
//
//        // Wait for SEARCH_DELAY + small buffer
//        SystemClock.sleep(SEARCH_DELAY + 100);
//
//        // Now the "no results" text should appear with the full message,
//        // and the list card should hide
//        onView(withId(R.id.textNoResults))
//                .check(matches(isDisplayed()))
//                .check(matches(withText("No feedback found matching your search criteria")));
//        onView(withId(R.id.feedbackListCard))
//                .check(matches(not(isDisplayed())));
//    }
//
////    @Test
////    public void clearButton_clearsInputAndKeepsNoResultsState() {
////        // 1) Trigger the "no-match" state
////        onView(withId(R.id.editTextSearch))
////                .perform(typeText("xyz"), closeSoftKeyboard());
////        SystemClock.sleep(SEARCH_DELAY + 100);
////
////        // 2) Click the Clear button
////        onView(withId(R.id.buttonClear)).perform(click());
////        SystemClock.sleep(100);
////
////        // 3) The search input should now be empty
////        onView(withId(R.id.editTextSearch))
////                .check(matches(withText("")));
////
////        // 4) "No results" text remains visible
////        onView(withId(R.id.textNoResults))
////                .check(matches(isDisplayed()))
////                .check(matches(withText("No feedback found matching your search criteria")));
////
////        // 5) The feedback list card remains hidden (visibility=GONE)
////        onView(withId(R.id.feedbackListCard))
////                .check(matches(not(isDisplayed())));
////    }
//
//
////    @Test
////    public void clickingListItem_launchesDetail_withStubService() throws Exception {
////        // 1. Create a single test FeedbackData1 instance
////        FeedbackData1 testFeedback = new FeedbackData1(
////                123,      // feedbackID
////                1,        // regulationID
////                "Dummy content",
////                true,     // isPublic
////                com.google.firebase.Timestamp.now(),
////                42        // userID
////        );
////
////        // 2. Launch the FeedbackSearchActivity in a scenario
////        try (ActivityScenario<FeedbackSearchActivity> scenario =
////                     ActivityScenario.launch(FeedbackSearchActivity.class)) {
////
////            // 3. On the UI thread, replace the real service with a stub and reload data
////            scenario.onActivity(activity -> {
////                // 3.1 Replace the private feedbackService field with our stub
////                FeedbackService stubService = new FeedbackService(activity) {
////                    @Override
////                    public List<FeedbackData1> getAllFeedback() {
////                        // Always return exactly our test item
////                        return Collections.singletonList(testFeedback);
////                    }
////                };
////                Field serviceField = null;
////                try {
////                    serviceField = FeedbackSearchActivity.class
////                            .getDeclaredField("feedbackService");
////                } catch (NoSuchFieldException e) {
////                    throw new RuntimeException(e);
////                }
////                serviceField.setAccessible(true);
////                try {
////                    serviceField.set(activity, stubService);
////                } catch (IllegalAccessException e) {
////                    throw new RuntimeException(e);
////                }
////
////                // 3.2 Invoke the private loadAllFeedback() method to repopulate lists and UI
////                Method loadMethod = null;
////                try {
////                    loadMethod = FeedbackSearchActivity.class
////                            .getDeclaredMethod("loadAllFeedback");
////                } catch (NoSuchMethodException e) {
////                    throw new RuntimeException(e);
////                }
////                loadMethod.setAccessible(true);
////                try {
////                    loadMethod.invoke(activity);
////                } catch (IllegalAccessException e) {
////                    throw new RuntimeException(e);
////                } catch (InvocationTargetException e) {
////                    throw new RuntimeException(e);
////                }
////            });
////
////            // 4. Give the ListView time to refresh with the stub data
////            SystemClock.sleep(500);
////
////            // 5. Click the first row (position 0) in the ListView
////            onData(anything())
////                    .inAdapterView(withId(R.id.listViewFeedback))
////                    .atPosition(0)
////                    .perform(click());
////
////            // 6. Verify that FeedbackDetailActivity was started with the correct component
////            intended(hasComponent(FeedbackDetailActivity.class.getName()));
////            // 7. And that the EXTRA_FEEDBACK_ID extra matches our testFeedback ID
////            intended(hasExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, 123));
////        }
////    }
//
//}
