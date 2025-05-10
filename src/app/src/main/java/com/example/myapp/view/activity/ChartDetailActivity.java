package com.example.myapp.view.activity;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.service.RegulationService;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.*;

public class ChartDetailActivity extends AppCompatActivity {

    private BarChart chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart_detail);

        chart = findViewById(R.id.chart_detail);

        loadChart();
    }

    private void loadChart() {
        FeedbackService feedbackService = new FeedbackService(this);
        RegulationService regulationService = new RegulationService(this);

        List<FeedbackData1> feedbackList = feedbackService.getAllFeedback();
        List<RegulationData> regulationList = regulationService.getAllRegulations();

        Map<Integer, Integer> feedbackCountMap = new HashMap<>();
        for (FeedbackData1 f : feedbackList) {
            int id = f.getRegulation();
            feedbackCountMap.put(id, feedbackCountMap.getOrDefault(id, 0) + 1);
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;

        for (RegulationData reg : regulationList) {
            int count = feedbackCountMap.getOrDefault(reg.getId(), 0);
            entries.add(new BarEntry(index, count));
            labels.add(reg.getRegulationName());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Feedback Count");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        BarData barData = new BarData(dataSet);

        chart.setData(barData);
        chart.setFitBars(true);
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getAxisRight().setEnabled(false);
        chart.animateY(1000);
        chart.invalidate();
    }
}
