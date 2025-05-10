package com.example.myapp.view.activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Admin Dashboard");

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
        loadRegulationsByCategoryChart();

        chart.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ChartDetailActivity.class);
            startActivity(intent);
        });
    }

    private void loadRegulationsByCategoryChart() {
        RegulationService regulationService = new RegulationService(this);
        List<RegulationData> regs = regulationService.getAllRegulations();
        if (regs == null || regs.isEmpty()) return;

        // 1) Count regs per category ID
        Map<Integer,Integer> countMap = new HashMap<>();
        for (RegulationData r : regs) {
            int cat = r.getCategoryID();
            countMap.put(cat, countMap.getOrDefault(cat,0) + 1);
        }

        // 2) We know you have exactly 6 categories (IDs 1..6)
        List<BarEntry> entries = new ArrayList<>();
        List<String>   labels  = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            entries.add(new BarEntry(i-1, countMap.getOrDefault(i, 0)));
            labels.add(CategoryMapper.getCategoryName(i));
        }

        // 3) Build & display the chart
        BarDataSet set = new BarDataSet(entries, "Regs per Category");
        set.setColor(Color.parseColor("#4CAF50"));
        BarData data = new BarData(set);
        data.setBarWidth(0.9f);

        chart.setData(data);
        chart.setFitBars(true);
        chart.getDescription().setEnabled(false);
        chart.getAxisRight().setEnabled(false);

        XAxis x = chart.getXAxis();
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setGranularity(1f);
        x.setGranularityEnabled(true);

        chart.animateY(800);
        chart.invalidate();
    }




    // Optional: Shorten long regulation names for better readability
    private String shorten(String name) {
        return name.length() > 15 ? name.substring(0, 12) + "..." : name;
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