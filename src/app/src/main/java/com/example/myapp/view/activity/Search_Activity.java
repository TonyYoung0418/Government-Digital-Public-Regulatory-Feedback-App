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

import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;
import com.example.myapp.util.CategoryMapper;
import com.example.myapp.view.adapter.RegulationAdapter;

import android.content.Intent;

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
    private RegulationService regulationService;
    private Tokenizer tokenizer;
    private Parser parser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Initialize parser and tokenizer
        tokenizer = new Tokenizer();
        parser = new Parser();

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
        layoutInitialState = findViewById(R.id.layoutInitialState);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);

        // Configure RecyclerView and load data
        setupRecyclerView();
        loadRegulations();

        // Monitor search input changes
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Toggle clear button visibility
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);

                if (s.length() > 0) {
                    // Filter results when there is search input
                    filterRegulations(s.toString());
                } else {
                    // Show all regulations when search input is empty
                    if (regulationList != null && !regulationList.isEmpty()) {
                        regulationAdapter.updateData(regulationList);
                    }
                }

                // Show list regardless of search input
                layoutInitialState.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Clear search input on button click
        buttonClear.setOnClickListener(v -> editTextSearch.setText(""));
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
                regulationAdapter.updateData(regulationList);

                // Apply filter if search input exists
                if (editTextSearch.getText().length() > 0) {
                    filterRegulations(editTextSearch.getText().toString());
                }
            } else {
                // No data available
                Log.e(TAG, "Data is empty");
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

    // Filter regulations based on search query
    private void filterRegulations(String query) {
        if (regulationList == null || regulationList.isEmpty()) {
            Log.d(TAG, "Filtering failed: Regulation list is empty");
            return;
        }

        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens);
        Log.d(TAG, "Parsed command: " + command);

        List<RegulationData> filteredList = new ArrayList<>();

        if (command.contains("show all")) {
            filteredList.addAll(regulationList);
        } else if (command.contains("by name")) {
            String value = extractValue(command);
            for (RegulationData r : regulationList) {
                if (r.getRegulationName().toLowerCase().contains(value)) {
                    filteredList.add(r);
                }
            }
        } else if (command.contains("by id")) {
            String value = extractValue(command);
            for (RegulationData r : regulationList) {
                if (String.valueOf(r.getId()).contains(value)) {
                    filteredList.add(r);
                }
            }
        } else if (command.contains("by category")) {
            String value = extractValue(command);
            for (RegulationData r : regulationList) {
                if (CategoryMapper.getCategoryName(r.getCategoryID()).toLowerCase().contains(value)) {
                    filteredList.add(r);
                }
            }
        } else if (command.contains("find entries containing")) {
            String value = extractValue(command);
            for (RegulationData r : regulationList) {
                if (r.getRegulationName().toLowerCase().contains(value)
                        || r.getContent().toLowerCase().contains(value)) {
                    filteredList.add(r);
                }
            }
        }

        regulationAdapter.updateData(filteredList);

//        Log.d(TAG, "Filtering regulations with query: " + query);
//        List<RegulationData> filteredList = new ArrayList<>();
//        for (RegulationData regulation : regulationList) {
//            if (regulation.getRegulationName().toLowerCase().contains(query.toLowerCase())
//                    || String.valueOf(regulation.getId()).contains(query)) {
//                filteredList.add(regulation);
//            }
//        }
//        Log.d(TAG, "Filter result: Found " + filteredList.size() + " matches");
//        regulationAdapter.updateData(filteredList);
    }

    private String extractValue(String command) {
        int idx = command.indexOf("='");
        if (idx != -1) {
            return command.substring(idx + 2, command.length() - 1).toLowerCase();
        } else if (command.contains("containing '")) {
            return command.substring(command.indexOf("containing '") + 11, command.length() - 1).toLowerCase();
        }
        return "";
    }

    @Override
    public void onItemClick(RegulationData regulation) {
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