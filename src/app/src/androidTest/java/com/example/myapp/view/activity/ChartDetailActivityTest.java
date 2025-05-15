package com.example.myapp.view.activity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.pressKey;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import android.os.SystemClock;
import android.view.KeyEvent;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.R;
import com.github.mikephil.charting.charts.HorizontalBarChart;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertTrue;

/**
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class ChartDetailActivityTest {

    @Rule
    public ActivityScenarioRule<ChartDetailActivity> rule =
            new ActivityScenarioRule<>(ChartDetailActivity.class);

    @Test
    public void chartIsDisplayed() {
        // Chart view should be visible on launch
        onView(withId(R.id.chart_detail))
                .check(matches(isDisplayed()));
    }

    @Test
    public void singleTap_zoomsIn() {
        // 1) Capture scale before tap
        AtomicReference<Float> before = new AtomicReference<>();
        rule.getScenario().onActivity(activity -> {
            HorizontalBarChart chart = (HorizontalBarChart) activity.findViewById(R.id.chart_detail);
            before.set(chart.getViewPortHandler().getScaleX());  // 获取缩放比例:contentReference[oaicite:0]{index=0}:contentReference[oaicite:1]{index=1}
        });

        // 2) Perform tap
        onView(withId(R.id.chart_detail)).perform(click());

        // 3) Wait for animation
        SystemClock.sleep(500);

        // 4) Assert zoomed in
        rule.getScenario().onActivity(activity -> {
            HorizontalBarChart chart = (HorizontalBarChart) activity.findViewById(R.id.chart_detail);
            float after = chart.getViewPortHandler().getScaleX();
            assertTrue("Chart should zoom in on single tap", after > before.get());
        });
    }



    @Test
    public void keyI_zoomsIn() {
        // 1) Record before scale
        AtomicReference<Float> before = new AtomicReference<>();
        rule.getScenario().onActivity(activity -> {
            HorizontalBarChart chart = (HorizontalBarChart) activity.findViewById(R.id.chart_detail);
            before.set(chart.getViewPortHandler().getScaleX());
        });

        // 2) Press 'I' key
        onView(withId(R.id.chart_detail)).perform(pressKey(KeyEvent.KEYCODE_I));

        // 3) Wait
        SystemClock.sleep(500);

        // 4) Assert zoom in
        rule.getScenario().onActivity(activity -> {
            HorizontalBarChart chart = (HorizontalBarChart) activity.findViewById(R.id.chart_detail);
            float after = chart.getViewPortHandler().getScaleX();
            assertTrue("Chart should zoom in on 'I' key", after > before.get());
        });
    }

    @Test
    public void keyO_zoomsOut() {
        // 1) Zoom in first and record
        AtomicReference<Float> before = new AtomicReference<>();
        rule.getScenario().onActivity(activity -> {
            HorizontalBarChart chart = (HorizontalBarChart) activity.findViewById(R.id.chart_detail);
            chart.zoomIn();
            chart.invalidate();
            before.set(chart.getViewPortHandler().getScaleX());
        });

        // 2) Press 'O' key
        onView(withId(R.id.chart_detail)).perform(pressKey(KeyEvent.KEYCODE_O));

        // 3) Wait
        SystemClock.sleep(500);

        // 4) Assert zoom out
        rule.getScenario().onActivity(activity -> {
            HorizontalBarChart chart = (HorizontalBarChart) activity.findViewById(R.id.chart_detail);
            float after = chart.getViewPortHandler().getScaleX();
            assertTrue("Chart should zoom out on 'O' key", after < before.get());
        });
    }

}
