package com.example.myapp.view.activity;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.MotionEvent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.service.RegulationService;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.listener.OnChartGestureListener;
import com.github.mikephil.charting.listener.ChartTouchListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Activity for displaying a detailed feedback summary in a horizontal bar chart.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Toolbar setup with back navigation</li>
 *   <li>Loading feedback and regulation data to populate the chart</li>
 *   <li>Custom gesture handling on the chart for zoom in/out</li>
 *   <li>Keyboard shortcuts for zooming via 'I' and 'O'</li>
 * </ul>
 *
 * @author Yijia Wang (u7952272)
 */
public class ChartDetailActivity extends AppCompatActivity {
    // Reference to the horizontal bar chart view
    private HorizontalBarChart chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the layout for this activity
        setContentView(R.layout.activity_chart_detail);

        // Set up toolbar as action bar with back navigation icon
        Toolbar toolbar = findViewById(R.id.chart_detail_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
        }

        // Initialize the chart view and load data into it
        chart = findViewById(R.id.chart_detail);
        loadChart();

        // Disable default double-tap zoom to implement custom behavior
        chart.setDoubleTapToZoomEnabled(false);

        // Handle chart gestures: single tap to zoom in, double tap to zoom out
        chart.setOnChartGestureListener(new OnChartGestureListener() {
            @Override public void onChartGestureStart(MotionEvent me, ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override public void onChartGestureEnd(MotionEvent me, ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override public void onChartLongPressed(MotionEvent me) {}
            @Override public void onChartDoubleTapped(MotionEvent me) {
                // Zoom out on double-tap
                chart.zoomOut();
            }
            @Override public void onChartSingleTapped(MotionEvent me) {
                // Zoom in on single tap
                chart.zoomIn();
            }
            @Override public void onChartFling(MotionEvent me1, MotionEvent me2, float velocityX, float velocityY) {}
            @Override public void onChartScale(MotionEvent me, float scaleX, float scaleY) {}
            @Override public void onChartTranslate(MotionEvent me, float dX, float dY) {}
        });

        // Allow the chart to receive key events for zoom shortcuts
        chart.setFocusable(true);
        chart.setFocusableInTouchMode(true);
        chart.requestFocus();
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        // Handle keyboard shortcuts: 'O' for zoom out, 'I' for zoom in
        switch (keyCode) {
            case KeyEvent.KEYCODE_O:
                chart.zoomOut();
                chart.invalidate();
                return true;
            case KeyEvent.KEYCODE_I:
                chart.zoomIn();
                chart.invalidate();
                return true;
            default:
                return super.onKeyUp(keyCode, event);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar home/up button press to finish activity
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Load feedback and regulation data, count feedback per regulation,
     * and populate the HorizontalBarChart with entries and labels.
     */
    private void loadChart() {
        // Instantiate services to fetch feedback and regulation lists
        FeedbackService feedbackService = new FeedbackService(this);
        RegulationService regulationService = new RegulationService(this);

        List<FeedbackData1> feedbackList = feedbackService.getAllFeedback();
        List<RegulationData> regulationList = regulationService.getAllRegulations();

        // Count feedback items for each regulation ID
        Map<Integer, Integer> feedbackCount = new HashMap<>();
        for (FeedbackData1 fb : feedbackList) {
            int regId = fb.getRegulation();
            feedbackCount.put(regId, feedbackCount.getOrDefault(regId, 0) + 1);
        }

        // Build chart entries and corresponding labels
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < regulationList.size(); i++) {
            RegulationData r = regulationList.get(i);
            entries.add(new BarEntry(i, feedbackCount.getOrDefault(r.getId(), 0)));
            labels.add(r.getRegulationName());
        }

        // Create a BarDataSet without value labels for a cleaner look
        BarDataSet set = new BarDataSet(entries, "");
        set.setDrawValues(false);
        BarData data = new BarData(set);
        data.setBarWidth(0.8f);

        // Bind data to the chart and disable description
        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.setFitBars(true);
        chart.animateY(800);

        // Configure x-axis with labels and styling
        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setGranularity(1f);
        x.setDrawGridLines(false);
        x.setLabelRotationAngle(-45f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));

        // Disable the right axis and refresh the chart
        chart.getAxisRight().setEnabled(false);
        chart.invalidate();
    }
}
