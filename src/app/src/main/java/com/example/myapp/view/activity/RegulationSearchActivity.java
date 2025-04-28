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
import com.example.myapp.util.RegulationParser;

import android.content.Intent;
import com.example.myapp.view.activity.RegulationDetailActivity;
import com.example.myapp.util.CategoryMapper;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_search);

        // Initialize toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        // Bind views
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        textViewHint = findViewById(R.id.textViewHint);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);

        // Hide clear button initially
        buttonClear.setVisibility(View.GONE);

        // Listen for search input changes
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Show or hide clear button based on input
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                // will implement search logic here
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Handle clear button click: reset search input and reload all regulations
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            buttonClear.setVisibility(View.GONE);
            loadRegulations();
        });

        // Set up RecyclerView and load initial data
        setupRecyclerView();
        loadRegulations();
    }

    /**
     * Configure RecyclerView and adapter.
     */
    private void setupRecyclerView() {
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        // Load data from raw resources
        regulationList = RegulationParser.parseFromRaw(this, R.raw.regulations);
        regulationAdapter = new RegulationAdapter(regulationList, this);
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    /**
     * Load regulation data and update UI.
     */
    private void loadRegulations() {
        // Load data from raw resources
        regulationList = RegulationParser.parseFromRaw(this, R.raw.regulations);
        if (regulationList.isEmpty()) {
            // Show hint if no data
            textViewHint.setVisibility(View.VISIBLE);
            recyclerViewRegulations.setVisibility(View.GONE);
        } else {
            // Display data when available
            textViewHint.setVisibility(View.GONE);
            recyclerViewRegulations.setVisibility(View.VISIBLE);
            regulationAdapter.updateData(regulationList);
        }
    }

    @Override
    public void onItemClick(RegulationData regulation) {
        // Show a toast message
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
