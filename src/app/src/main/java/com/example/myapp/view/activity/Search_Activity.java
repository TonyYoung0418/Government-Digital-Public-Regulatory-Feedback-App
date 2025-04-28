package com.example.myapp.view.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.view.adapter.RegulationAdapter;
import com.example.myapp.model.RegulationData;
import com.example.myapp.util.RegulationParser;

import android.content.Intent;
import com.example.myapp.view.activity.RegulationDetailActivity;
import com.example.myapp.util.CategoryMapper;

import java.util.ArrayList;
import java.util.List;

public class Search_Activity extends AppCompatActivity implements RegulationAdapter.OnItemClickListener {

    private static final String TAG = "Search_Activity";

    private EditText editTextSearch;
    private Button buttonClear;
    private LinearLayout layoutInitialState;
    private RecyclerView recyclerViewRegulations;
    private RegulationAdapter regulationAdapter;
    private List<RegulationData> regulationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize toolbar and enable back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Bind views
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        layoutInitialState = findViewById(R.id.layoutInitialState);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);

        // Set up RecyclerView and load data
        setupRecyclerView();
        loadRegulations();

        // Listen for text changes to handle search input
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Show or hide clear button
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);

                if (s.length() > 0) {
                    // Hide initial prompt and show results
                    layoutInitialState.setVisibility(View.GONE);
                    recyclerViewRegulations.setVisibility(View.VISIBLE);
                    filterRegulations(s.toString());
                } else {
                    // Show initial prompt when search box is empty
                    layoutInitialState.setVisibility(View.VISIBLE);
                    recyclerViewRegulations.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Clear search input
        buttonClear.setOnClickListener(v -> editTextSearch.setText(""));
    }

    private void setupRecyclerView() {
        Log.d(TAG, "Setting up RecyclerView");
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationList = new ArrayList<>();
        regulationAdapter = new RegulationAdapter(regulationList, this);
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    private void loadRegulations() {
        Log.d(TAG, "Loading regulations data");
        try {
            regulationList = RegulationParser.parseFromRaw(this, R.raw.regulations);
            Log.d(TAG, "Load result: " + (regulationList != null ? "Success, count: " + regulationList.size() : "null list"));

            if (regulationList != null && !regulationList.isEmpty()) {
                // Display list when data is available
                layoutInitialState.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);
                regulationAdapter.updateData(regulationList);
            } else {
                // Show prompt when no data is available
                layoutInitialState.setVisibility(View.VISIBLE);
                recyclerViewRegulations.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading regulations: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading regulations: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            layoutInitialState.setVisibility(View.VISIBLE);
            recyclerViewRegulations.setVisibility(View.GONE);
        }
    }

    // Filter regulations based on query
    private void filterRegulations(String query) {
        if (regulationList == null || regulationList.isEmpty()) {
            return;
        }
        List<RegulationData> filteredList = new ArrayList<>();
        for (RegulationData regulation : regulationList) {
            if (regulation.getRegulationName().toLowerCase().contains(query.toLowerCase())
                    || String.valueOf(regulation.getId()).contains(query)) {
                filteredList.add(regulation);
            }
        }
        regulationAdapter.updateData(filteredList);
    }

    @Override
    public void onItemClick(RegulationData regulation) {
        // First show toast for backward compatibility
        Toast.makeText(this, "Selected: " + regulation.getRegulationName(), Toast.LENGTH_SHORT).show();

        // Navigate to detail page
        Intent intent = new Intent(this, RegulationDetailActivity.class);
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, regulation.getId());
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, regulation.getRegulationName());
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CATEGORY,
                CategoryMapper.getCategoryName(regulation.getCategoryID()));
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, regulation.getContent());
        intent.putExtra(RegulationDetailActivity.EXTRA_CATEGORY_ID, regulation.getCategoryID());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
