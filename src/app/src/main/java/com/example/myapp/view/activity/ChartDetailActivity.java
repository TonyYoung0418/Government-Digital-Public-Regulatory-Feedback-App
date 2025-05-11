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
import com.github.mikephil.charting.highlight.Highlight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChartDetailActivity extends AppCompatActivity {
    private HorizontalBarChart chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart_detail);

        // Set up toolbar as action bar with back navigation
        Toolbar toolbar = findViewById(R.id.chart_detail_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
        }

        // Initialize and load chart
        chart = findViewById(R.id.chart_detail);
        loadChart();

        // Disable default double-tap zoom (we’ll handle gestures manually)
        chart.setDoubleTapToZoomEnabled(false);

        // Handle single-tap for zoom in, double-tap for zoom out
        chart.setOnChartGestureListener(new OnChartGestureListener() {
            @Override public void onChartGestureStart(MotionEvent me, ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override public void onChartGestureEnd(MotionEvent me, ChartTouchListener.ChartGesture lastPerformedGesture) {}
            @Override public void onChartLongPressed(MotionEvent me) {}
            @Override public void onChartDoubleTapped(MotionEvent me) {
                chart.zoomOut();
            }
            @Override public void onChartSingleTapped(MotionEvent me) {
                chart.zoomIn();
            }
            @Override public void onChartFling(MotionEvent me1, MotionEvent me2, float velocityX, float velocityY) {}
            @Override public void onChartScale(MotionEvent me, float scaleX, float scaleY) {}
            @Override public void onChartTranslate(MotionEvent me, float dX, float dY) {}
        });

        chart.setFocusable(true);
        chart.setFocusableInTouchMode(true);
        chart.requestFocus();
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_O:  // “O” key
                chart.zoomOut();
                chart.invalidate();
                return true;
            case KeyEvent.KEYCODE_I:  // “I” for zoom in
                chart.zoomIn();
                chart.invalidate();
                return true;
            default:
                return super.onKeyUp(keyCode, event);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadChart() {
        FeedbackService feedbackService = new FeedbackService(this);
        RegulationService regulationService = new RegulationService(this);
        List<FeedbackData1> feedbackList = feedbackService.getAllFeedback();
        List<RegulationData> regulationList = regulationService.getAllRegulations();

        Map<Integer, Integer> feedbackCount = new HashMap<>();
        for (FeedbackData1 fb : feedbackList) {
            int regId = fb.getRegulation();
            feedbackCount.put(regId, feedbackCount.getOrDefault(regId, 0) + 1);
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < regulationList.size(); i++) {
            RegulationData r = regulationList.get(i);
            entries.add(new BarEntry(i, feedbackCount.getOrDefault(r.getId(), 0)));
            labels.add(r.getRegulationName());
        }

        BarDataSet set = new BarDataSet(entries, "");
        set.setDrawValues(false);  // hide values on bars
        BarData data = new BarData(set);
        data.setBarWidth(0.8f);

        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.setFitBars(true);
        chart.animateY(800);

        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setGranularity(1f);
        x.setDrawGridLines(false);
        x.setLabelRotationAngle(-45f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));

        chart.getAxisRight().setEnabled(false);
        chart.invalidate();
    }
}
