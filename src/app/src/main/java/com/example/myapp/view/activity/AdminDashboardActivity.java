/**
 * Activity for displaying the administrator dashboard with quick access cards and a feedback summary chart.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Toolbar initialization with title</li>
 *   <li>Initialization of navigation cards for feedback, regulations, and user search</li>
 *   <li>Loading and styling of a BarChart to summarize feedback counts per regulation</li>
 *   <li>Custom gesture handling on the chart for detail navigation and zooming</li>
 *   <li>Click navigation to other admin activities</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
package com.example.myapp.view.activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;
import com.example.myapp.model.CategoryData;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.CategoryService;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.service.RegulationService;
import com.example.myapp.util.CategoryMapper;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.listener.OnChartGestureListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    // Card views for navigation to other admin functions
    private CardView cardFeedback, cardRegulations, cardUserSearch;
    // BarChart to display feedback summary
    private BarChart chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the dashboard layout
        setContentView(R.layout.activity_admin_dashboard);

        // Set up Toolbar with title
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
        }

        // Bind navigation cards by ID
        cardFeedback     = findViewById(R.id.card_feedback);
        cardRegulations  = findViewById(R.id.card_regulations);
        cardUserSearch   = findViewById(R.id.card_user_search);
        // Bind the BarChart view
        chart            = findViewById(R.id.chart_feedback_summary);

        // Register click listeners for each card
        cardFeedback.setOnClickListener(this);
        cardRegulations.setOnClickListener(this);
        cardUserSearch.setOnClickListener(this);

        // Load the feedback data and render the chart
        loadChart();
        // Apply visual styling to the chart
        styleChart();

        // Set custom gesture listener on the chart
        chart.setOnChartGestureListener(new OnChartGestureListener() {
            @Override
            public void onChartGestureStart(MotionEvent me, com.github.mikephil.charting.listener.ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override
            public void onChartGestureEnd(MotionEvent me, com.github.mikephil.charting.listener.ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override
            public void onChartLongPressed(MotionEvent me) {}
            @Override
            public void onChartDoubleTapped(MotionEvent me) {
                // Zoom out the chart on double-tap
                chart.zoomOut();
            }
            @Override
            public void onChartSingleTapped(MotionEvent me) {
                // Navigate to detailed chart view on single tap
                startActivity(new Intent(AdminDashboardActivity.this, ChartDetailActivity.class));
            }
            @Override
            public void onChartFling(MotionEvent me1, MotionEvent me2, float velocityX, float velocityY) {}
            @Override
            public void onChartScale(MotionEvent me, float scaleX, float scaleY) {}
            @Override
            public void onChartTranslate(MotionEvent me, float dX, float dY) {}
        });

        // Enable pinch-zoom and disable default double-tap zoom (repurposed above)
        chart.setPinchZoom(true);
        chart.setDoubleTapToZoomEnabled(false);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar home/up button press
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Apply visual styles to the feedback chart:
     * - Disable legend, description, grid lines, and axis labels for a cleaner look
     * - Redraw with any updated data
     */
    private void styleChart() {
        chart.getLegend().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setDrawLabels(false);
        chart.getXAxis().setDrawGridLines(false);
        chart.getAxisLeft().setDrawLabels(false);
        chart.getAxisLeft().setDrawGridLines(false);
        chart.getAxisRight().setDrawLabels(false);
        chart.getAxisRight().setDrawGridLines(false);

        BarData data = chart.getData();
        if (data != null) {
            data.setDrawValues(false);  // hide value labels
            chart.invalidate();         // refresh chart
        }
    }

    /**
     * Load feedback and regulation data, count feedback per regulation,
     * and populate the BarChart with entries and labels.
     */
    private void loadChart() {
        // Instantiate services to fetch data
        FeedbackService   feedbackService   = new FeedbackService(this);
        RegulationService regulationService = new RegulationService(this);

        // Retrieve all feedback and regulations
        List<FeedbackData1> feedbackList     = feedbackService.getAllFeedback();
        List<RegulationData> regulationList  = regulationService.getAllRegulations();

        // Count feedback items grouped by regulation ID
        Map<Integer, Integer> feedbackCountMap = new HashMap<>();
        for (FeedbackData1 fb : feedbackList) {
            int regId = fb.getRegulation();
            feedbackCountMap.put(regId, feedbackCountMap.getOrDefault(regId, 0) + 1);
        }

        // Prepare chart entries and labels
        List<BarEntry> entries = new ArrayList<>();
        List<String>   labels  = new ArrayList<>();
        for (int i = 0; i < regulationList.size(); i++) {
            RegulationData reg = regulationList.get(i);
            int count = feedbackCountMap.getOrDefault(reg.getId(), 0);
            entries.add(new BarEntry(i, count));
            labels.add(reg.getRegulationName());
        }

        // Create and style the BarDataSet
        BarDataSet dataSet = new BarDataSet(entries, "Feedback per Regulation");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        BarData barData = new BarData(dataSet);

        // Bind data to chart and configure axes
        chart.setData(barData);
        chart.setFitBars(true);
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getAxisRight().setEnabled(false);

        // Animate and render the chart
        chart.animateY(800);
        chart.invalidate();
    }

    @Override
    public void onClick(View v) {
        Intent intent = null;

        // Determine which card was clicked and prepare navigation intent
        if (v.getId() == R.id.card_feedback) {
            intent = new Intent(this, FeedbackSearchActivity.class);
        } else if (v.getId() == R.id.card_regulations) {
            intent = new Intent(this, AdminRegulationSearchActivity.class);
        } else if (v.getId() == R.id.card_user_search) {
            intent = new Intent(this, UserSearchActivity.class);
        }

        // Start the selected activity if intent was set
        if (intent != null) {
            startActivity(intent);
        }
    }
}
