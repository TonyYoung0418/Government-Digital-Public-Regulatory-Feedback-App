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

import com.example.myapp.search.RegulationDataSearcher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;
import com.example.myapp.view.adapter.RegulationAdapter;
import com.example.myapp.util.CategoryMapper;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        regulationService = new RegulationService(this);
        Log.d(TAG, "RegulationService initialized");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        layoutInitialState = findViewById(R.id.layoutInitialState);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);

        setupRecyclerView();
        loadRegulations();

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);

                if (s.length() > 0) {
                    filterRegulations(s.toString());
                } else {
                    if (regulationList != null && !regulationList.isEmpty()) {
                        regulationAdapter.updateData(regulationList);
                    }
                }

                layoutInitialState.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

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
            List<RegulationData> regulations = regulationService.getAllRegulations();

            if (regulations != null && !regulations.isEmpty()) {
                regulationList = regulations;
                Log.d(TAG, "Load successful: " + regulations.size() + " records");

                layoutInitialState.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);

                regulationAdapter.updateData(regulationList);

                if (editTextSearch.getText().length() > 0) {
                    filterRegulations(editTextSearch.getText().toString());
                }
            } else {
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

    private void filterRegulations(String query) {
        if (regulationList == null || regulationList.isEmpty()) {
            Log.d(TAG, "Filtering failed: Regulation list is empty");
            return;
        }

        List<RegulationData> filteredList = RegulationDataSearcher.searchRegulations(regulationList, query);
        Log.d(TAG, "Filtered results: " + filteredList.size());
        regulationAdapter.updateData(filteredList);
    }

    @Override
    public void onItemClick(RegulationData regulation) {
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
        onBackPressed();
        return true;
    }
}