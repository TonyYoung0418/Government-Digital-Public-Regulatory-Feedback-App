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

/**
 * Activity for searching and filtering regulations with text input and category chips.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Initializing RegulationService for data access</li>
 *   <li>Toolbar setup with back navigation</li>
 *   <li>Binding UI components (search field, clear buttons, chip group, RecyclerView)</li>
 *   <li>Configuring RecyclerView and its adapter</li>
 *   <li>Creating category filter chips dynamically</li>
 *   <li>Loading all regulations and handling empty or error states</li>
 *   <li>Monitoring text changes to perform live search</li>
 *   <li>Clearing search input and category filters</li>
 *   <li>Applying combined text and category filters via RegulationService</li>
 *   <li>Navigating to RegulationDetailActivity on item click</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class Search_Activity extends AppCompatActivity implements RegulationAdapter.OnItemClickListener {

    private static final String TAG = "Search_Activity";

    // UI components
    private EditText editTextSearch;
    private Button buttonClear;
    private Button buttonClearFilters;
    private LinearLayout layoutInitialState;
    private RecyclerView recyclerViewRegulations;
    private ChipGroup chipGroupCategories;

    // Data and adapters
    private RegulationAdapter regulationAdapter;
    private List<RegulationData> regulationList;
    private final Set<Integer> selectedCategories = new HashSet<>();
    private String currentSearchQuery = "";

    // Service for fetching and searching regulations
    private RegulationService regulationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize RegulationService for data operations
        regulationService = new RegulationService(this);
        Log.d(TAG, "RegulationService initialized");

        // Set up the toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Bind UI views by their IDs
        editTextSearch         = findViewById(R.id.editTextSearch);
        buttonClear            = findViewById(R.id.buttonClear);
        buttonClearFilters     = findViewById(R.id.buttonClearFilters);
        layoutInitialState     = findViewById(R.id.layoutInitialState);
        recyclerViewRegulations= findViewById(R.id.recyclerViewRegulations);
        chipGroupCategories    = findViewById(R.id.chipGroupCategories);

        // Configure RecyclerView and its adapter
        setupRecyclerView();
        // Dynamically create category filter chips
        setupCategoryChips();
        // Load all regulations and display
        loadRegulations();

        // Monitor search field text changes for live filtering
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                // Show or hide clear button based on input presence
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                // Perform search on text input
                if (regulationList != null && !regulationList.isEmpty()) {
                    List<RegulationData> filteredList =
                            RegulationDataSearcher.searchRegulations(regulationList, currentSearchQuery);
                    regulationAdapter.updateData(filteredList);
                }
            }
        });

        // Clear the search input when clear button is clicked
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            currentSearchQuery = "";
        });

        // Clear all category filters when clear-filters button is clicked
        buttonClearFilters.setOnClickListener(v -> {
            clearCategoryFilters();
        });
    }

    /**
     * Unchecks all category chips, clears selection set, and reapplies filters.
     */
    private void clearCategoryFilters() {
        selectedCategories.clear();
        // Uncheck every chip in the group
        for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
            View view = chipGroupCategories.getChildAt(i);
            if (view instanceof Chip) {
                ((Chip) view).setChecked(false);
            }
        }
        // Reapply filtering logic
        applyFilters();
        Log.d(TAG, "All filters cleared");
        Toast.makeText(this, "All filters cleared", Toast.LENGTH_SHORT).show();
    }

    /**
     * Dynamically creates and configures category chips for filtering.
     */
    private void setupCategoryChips() {
        for (int i = 1; i <= 6; i++) {
            String categoryName = CategoryMapper.getCategoryName(i);
            Chip chip = new Chip(this);
            chip.setText(categoryName);
            chip.setCheckable(true);
            // Configure chip background color for checked/unchecked states
            ColorStateList bgColors = new ColorStateList(
                    new int[][]{
                            new int[]{android.R.attr.state_checked},
                            new int[]{-android.R.attr.state_checked}
                    },
                    new int[]{
                            getResources().getColor(R.color.colorPrimary),
                            Color.parseColor("#EEEEEE")
                    }
            );
            chip.setChipBackgroundColor(bgColors);
            // Configure chip text color for checked/unchecked states
            ColorStateList textColors = new ColorStateList(
                    new int[][]{
                            new int[]{android.R.attr.state_checked},
                            new int[]{-android.R.attr.state_checked}
                    },
                    new int[]{
                            getResources().getColor(R.color.colorOnPrimary),
                            getResources().getColor(R.color.colorTextPrimary)
                    }
            );
            chip.setTextColor(textColors);

            final int categoryId = i;
            // Handle chip selection changes by updating the selectedCategories set
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedCategories.add(categoryId);
                } else {
                    selectedCategories.remove(categoryId);
                }
                applyFilters();
            });

            chipGroupCategories.addView(chip);
        }
    }

    /**
     * Configures the RecyclerView and initializes its adapter with an empty list.
     */
    private void setupRecyclerView() {
        Log.d(TAG, "Configuring RecyclerView");
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationList = new ArrayList<>();
        regulationAdapter = new RegulationAdapter(regulationList, this);
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    /**
     * Loads all regulations from memory, displays list or initial state accordingly.
     */
    private void loadRegulations() {
        Log.d(TAG, "Loading data from memory");
        try {
            List<RegulationData> regulations = regulationService.getAllRegulations();
            if (regulations != null && !regulations.isEmpty()) {
                regulationList = regulations;
                Log.d(TAG, "Load successful: " + regulations.size() + " records");
                // Show list view
                layoutInitialState.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);
                applyFilters();
            } else {
                // Handle empty data case
                Log.e(TAG, "No regulation data available");
                Toast.makeText(this, "No regulation data available", Toast.LENGTH_SHORT).show();
                layoutInitialState.setVisibility(View.VISIBLE);
                recyclerViewRegulations.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading data: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading regulations: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            layoutInitialState.setVisibility(View.VISIBLE);
            recyclerViewRegulations.setVisibility(View.GONE);
        }
    }

    /**
     * Applies both text and category filters by delegating to the service layer.
     */
    private void applyFilters() {
        if (regulationList == null || regulationList.isEmpty()) {
            Log.d(TAG, "Filtering failed: Regulation list is empty");
            return;
        }
        Log.d(TAG, "Filtering regulations with query: " + currentSearchQuery
                + " and categories: " + selectedCategories);

        List<RegulationData> filteredList = regulationService.searchRegulations(
                selectedCategories, currentSearchQuery);
        Log.d(TAG, "Filter result: Found " + filteredList.size() + " matches");
        regulationAdapter.updateData(filteredList);
    }

    @Override
    public void onItemClick(RegulationData regulation) {
        // Handle item click to navigate to detail view
        Log.d(TAG, "Selected: " + regulation.getRegulationName());
        Toast.makeText(this, "Selected: " + regulation.getRegulationName(), Toast.LENGTH_SHORT).show();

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
        // Handle toolbar up navigation by finishing this activity
        onBackPressed();
        return true;
    }
}
