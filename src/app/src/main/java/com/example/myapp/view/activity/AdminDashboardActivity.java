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
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartGestureListener;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    private CardView cardFeedback, cardRegulations, cardUserSearch;
    private BarChart chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
        }

        // Initialize views
        cardFeedback = findViewById(R.id.card_feedback);
        cardRegulations = findViewById(R.id.card_regulations);
        cardUserSearch = findViewById(R.id.card_user_search);
        chart = findViewById(R.id.chart_feedback_summary);

        // Set click listeners
        cardFeedback.setOnClickListener(this);
        cardRegulations.setOnClickListener(this);
        cardUserSearch.setOnClickListener(this);

        // Load and display chart data
        loadChart();
        styleChart();

        // Gesture: single tap for detail, double tap for zoom out
        chart.setOnChartGestureListener(new OnChartGestureListener() {
            @Override public void onChartGestureStart(MotionEvent me, com.github.mikephil.charting.listener.ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override public void onChartGestureEnd(MotionEvent me, com.github.mikephil.charting.listener.ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override public void onChartLongPressed(MotionEvent me) {}
            @Override public void onChartDoubleTapped(MotionEvent me) {
                chart.zoomOut();
            }
            @Override public void onChartSingleTapped(MotionEvent me) {
                startActivity(new Intent(AdminDashboardActivity.this, ChartDetailActivity.class));
            }
            @Override public void onChartFling(MotionEvent me1, MotionEvent me2, float velocityX, float velocityY) {}
            @Override public void onChartScale(MotionEvent me, float scaleX, float scaleY) {}
            @Override public void onChartTranslate(MotionEvent me, float dX, float dY) {}
        });

        // Optional: enable pinch & double-tap zoom
        chart.setPinchZoom(true);
        chart.setDoubleTapToZoomEnabled(false); // disable default double-tap zoom, now repurposed
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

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
            data.setDrawValues(false);
            chart.invalidate();
        }
    }

    private void loadChart() {
        // 1. Fetch all feedback and all regulations
        FeedbackService feedbackService = new FeedbackService(this);
        RegulationService regulationService = new RegulationService(this);

        List<FeedbackData1> feedbackList = feedbackService.getAllFeedback();
        List<RegulationData> regulationList = regulationService.getAllRegulations();

        // 2. Count feedback per regulation ID
        Map<Integer, Integer> feedbackCountMap = new HashMap<>();
        for (FeedbackData1 fb : feedbackList) {
            int regId = fb.getRegulation();
            feedbackCountMap.put(regId, feedbackCountMap.getOrDefault(regId, 0) + 1);
        }

        // 3. Build entries and labels
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < regulationList.size(); i++) {
            RegulationData reg = regulationList.get(i);
            int count = feedbackCountMap.getOrDefault(reg.getId(), 0);
            entries.add(new BarEntry(i, count));
            labels.add(reg.getRegulationName());
        }

        // 4. Style and render the chart
        BarDataSet dataSet = new BarDataSet(entries, "Feedback per Regulation");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        BarData barData = new BarData(dataSet);

        chart.setData(barData);
        chart.setFitBars(true);
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setValueFormatter(
                new IndexAxisValueFormatter(labels)
        );
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getAxisRight().setEnabled(false);
        chart.animateY(800);
        chart.invalidate();
    }

    @Override
    public void onClick(View v) {
        Intent intent = null;

        if (v.getId() == R.id.card_feedback) {
            intent = new Intent(this, FeedbackSearchActivity.class);
        } else if (v.getId() == R.id.card_regulations) {
            intent = new Intent(this, AdminRegulationSearchActivity.class);
        } else if (v.getId() == R.id.card_user_search) {
            intent = new Intent(this, UserSearchActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
    }
}