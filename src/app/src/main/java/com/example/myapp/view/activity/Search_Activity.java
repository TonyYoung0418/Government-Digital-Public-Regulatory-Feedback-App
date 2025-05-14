package com.example.myapp.view.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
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
import com.example.myapp.model.RegulationData;
import com.example.myapp.search.RegulationDataSearcher;
import com.example.myapp.service.RegulationService;
import com.example.myapp.util.CategoryMapper;
import com.example.myapp.view.adapter.RegulationAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Search_Activity extends AppCompatActivity implements RegulationAdapter.OnItemClickListener {

    private static final String TAG = "Search_Activity";

    private EditText editTextSearch;
    private Button buttonClear;
    private Button buttonClearFilters;
    private LinearLayout layoutInitialState;
    private RecyclerView recyclerViewRegulations;
    private ChipGroup chipGroupCategories;
    private RegulationAdapter regulationAdapter;
    private List<RegulationData> regulationList;
    private RegulationService regulationService;
    private Set<Integer> selectedCategories = new HashSet<>();
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize RegulationService with context
        regulationService = new RegulationService(this);
        Log.d(TAG, "RegulationService initialized");

        // Set up toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Initialize views
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        buttonClearFilters = findViewById(R.id.buttonClearFilters);
        layoutInitialState = findViewById(R.id.layoutInitialState);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);

        // Configure RecyclerView and load data
        setupRecyclerView();
        setupCategoryChips();
        loadRegulations();

        // Monitor search input changes
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (regulationList != null && !regulationList.isEmpty()) {
                    List<RegulationData> filteredList = RegulationDataSearcher.searchRegulations(regulationList, s.toString());
                    Log.d("RegulationSearchActivity", s.toString());
                    regulationAdapter.updateData(filteredList);

                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Clear search input on button click
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            currentSearchQuery = "";
        });

        // Clear all category filters
        buttonClearFilters.setOnClickListener(v -> {
            clearCategoryFilters();
        });
    }

    private void clearCategoryFilters() {
        selectedCategories.clear();

        // Uncheck all Chips
        for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
            View view = chipGroupCategories.getChildAt(i);
            if (view instanceof Chip) {
                ((Chip) view).setChecked(false);
            }
        }

        // Apply filters
        applyFilters();
        Log.d(TAG, "All filters cleared");
        Toast.makeText(this, "All filters cleared", Toast.LENGTH_SHORT).show();
    }

    private void setupCategoryChips() {
        for (int i = 1; i <= 6; i++) {
            String categoryName = CategoryMapper.getCategoryName(i);

            Chip chip = new Chip(this);
            chip.setText(categoryName);
            chip.setCheckable(true);
            chip.setClickable(true);

            // Set background color using ColorStateList
            ColorStateList colorStateList = new ColorStateList(
                    new int[][] {
                            new int[] { android.R.attr.state_checked },  // Checked state
                            new int[] { -android.R.attr.state_checked }  // Unchecked state
                    },
                    new int[] {
                            getResources().getColor(R.color.colorPrimary),  // Checked state color
                            Color.parseColor("#EEEEEE")                     // Unchecked state color
                    }
            );

            chip.setChipBackgroundColor(colorStateList);

            // Set text color using ColorStateList
            ColorStateList textColorStateList = new ColorStateList(
                    new int[][] {
                            new int[] { android.R.attr.state_checked },  // Checked state
                            new int[] { -android.R.attr.state_checked }  // Unchecked state
                    },
                    new int[] {
                            getResources().getColor(R.color.colorOnPrimary),    // Checked state text color
                            getResources().getColor(R.color.colorTextPrimary)   // Unchecked state text color
                    }
            );

            chip.setTextColor(textColorStateList);

            final int categoryId = i;
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedCategories.add(categoryId);
                } else {
                    selectedCategories.remove(categoryId);
                }

                // Apply filters
                applyFilters();
            });

            chipGroupCategories.addView(chip);
        }
    }

    private void setupRecyclerView() {
        Log.d(TAG, "Configuring RecyclerView");
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationList = new ArrayList<>();
        regulationAdapter = new RegulationAdapter(regulationList, this);
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    private void loadRegulations() {
        Log.d(TAG, "Loading data from memory");

        try {
            // Synchronously fetch data
            List<RegulationData> regulations = regulationService.getAllRegulations();

            if (regulations != null && !regulations.isEmpty()) {
                // Data loaded successfully
                regulationList = regulations;
                Log.d(TAG, "Load successful: " + regulations.size() + " records");

                // Show list
                layoutInitialState.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);

                // Update adapter data
                applyFilters();
            } else {
                // No data available
                Log.e(TAG, "No regulation data available");
                Toast.makeText(Search_Activity.this,
                        "No regulation data available", Toast.LENGTH_SHORT).show();
                layoutInitialState.setVisibility(View.VISIBLE);
                recyclerViewRegulations.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading data: " + e.getMessage(), e);
            Toast.makeText(Search_Activity.this,
                    "Error loading regulations: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            layoutInitialState.setVisibility(View.VISIBLE);
            recyclerViewRegulations.setVisibility(View.GONE);
        }
    }

    // Apply search query and category filters
    private void applyFilters() {
        if (regulationList == null || regulationList.isEmpty()) {
            Log.d(TAG, "Filtering failed: Regulation list is empty");
            return;
        }

        Log.d(TAG, "Filtering regulations with query: " + currentSearchQuery
                + " and categories: " + selectedCategories);

        // Use Service layer method to apply filters
        List<RegulationData> filteredList = regulationService.searchRegulations(
                selectedCategories, currentSearchQuery);

        Log.d(TAG, "Filter result: Found " + filteredList.size() + " matches");
        regulationAdapter.updateData(filteredList);
    }

    @Override
    public void onItemClick(RegulationData regulation) {
        Log.d(TAG, "Selected: " + regulation.getRegulationName());
        // Show toast for backward compatibility
        Toast.makeText(this, "Selected: " + regulation.getRegulationName(), Toast.LENGTH_SHORT).show();

        // Navigate to regulation detail page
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