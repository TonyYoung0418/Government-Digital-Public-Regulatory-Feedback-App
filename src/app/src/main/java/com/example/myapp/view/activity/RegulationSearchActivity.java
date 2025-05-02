package com.example.myapp.view.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.view.adapter.RegulationAdapter;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;

import android.content.Intent;
import com.example.myapp.view.activity.RegulationDetailActivity;
import com.example.myapp.util.CategoryMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for searching and displaying regulations.
 */
public class RegulationSearchActivity extends AppCompatActivity implements RegulationAdapter.OnItemClickListener {

    private EditText editTextSearch;
    private Button buttonClear;
    private TextView textViewHint;
    private RecyclerView recyclerViewRegulations;
    private RegulationAdapter regulationAdapter;
    private List<RegulationData> regulationList;
    private RegulationService regulationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_search);

        // Initialize service with context
        regulationService = new RegulationService(this);

        // Set up toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        // Initialize views
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        textViewHint = findViewById(R.id.textViewHint);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);

        // Hide clear button by default
        buttonClear.setVisibility(View.GONE);

        // Monitor search input changes
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Toggle clear button visibility based on input
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);

                // Implement search logic
                if (s.length() > 0) {
                    try {
                        int id = Integer.parseInt(s.toString());
                        // Search regulation by ID
                        RegulationData regulation = regulationService.getRegulationById(id);
                        if (regulation != null) {
                            List<RegulationData> filteredList = new ArrayList<>();
                            filteredList.add(regulation);
                            regulationAdapter.updateData(filteredList);
                            textViewHint.setVisibility(View.GONE);
                            recyclerViewRegulations.setVisibility(View.VISIBLE);
                        } else {
                            regulationAdapter.updateData(new ArrayList<>());
                            textViewHint.setText("No regulation found with ID " + id);
                            textViewHint.setVisibility(View.VISIBLE);
                            recyclerViewRegulations.setVisibility(View.GONE);
                        }
                    } catch (NumberFormatException e) {
                        // If input is not a number, show all regulations
                        if (regulationList != null && !regulationList.isEmpty()) {
                            textViewHint.setVisibility(View.GONE);
                            recyclerViewRegulations.setVisibility(View.VISIBLE);
                            regulationAdapter.updateData(regulationList);
                        } else {
                            loadRegulations();
                        }
                    }
                } else {
                    // If input is empty, show all regulations
                    if (regulationList != null && !regulationList.isEmpty()) {
                        textViewHint.setVisibility(View.GONE);
                        recyclerViewRegulations.setVisibility(View.VISIBLE);
                        regulationAdapter.updateData(regulationList);
                    } else {
                        loadRegulations();
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Clear button click handler: reset search and reload all regulations
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            buttonClear.setVisibility(View.GONE);
            loadRegulations();
        });

        // Configure RecyclerView and load initial data
        setupRecyclerView();
        loadRegulations();
    }

    /**
     * Sets up RecyclerView and its adapter.
     */
    private void setupRecyclerView() {
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationList = new ArrayList<>();
        regulationAdapter = new RegulationAdapter(regulationList, this);
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    /**
     * Loads regulation data and updates the UI.
     */
    private void loadRegulations() {
        // Display loading state
        textViewHint.setText("Loading data...");
        textViewHint.setVisibility(View.VISIBLE);
        recyclerViewRegulations.setVisibility(View.GONE);

        try {
            // Synchronously fetch data
            List<RegulationData> regulations = regulationService.getAllRegulations();

            if (regulations != null && !regulations.isEmpty()) {
                // Data loaded successfully
                regulationList = regulations;
                regulationAdapter.updateData(regulationList);
                textViewHint.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);
            } else {
                // No data available
                textViewHint.setText("No regulation data available");
                textViewHint.setVisibility(View.VISIBLE);
                recyclerViewRegulations.setVisibility(View.GONE);
                Toast.makeText(RegulationSearchActivity.this,
                        "No regulation data available", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            textViewHint.setText("Error loading regulation data");
            textViewHint.setVisibility(View.VISIBLE);
            recyclerViewRegulations.setVisibility(View.GONE);
            Toast.makeText(RegulationSearchActivity.this,
                    "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onItemClick(RegulationData regulation) {
        // Display toast with selected regulation name
        Toast.makeText(this, "Selected: " + regulation.getRegulationName(), Toast.LENGTH_SHORT).show();

        // Navigate to regulation detail activity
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