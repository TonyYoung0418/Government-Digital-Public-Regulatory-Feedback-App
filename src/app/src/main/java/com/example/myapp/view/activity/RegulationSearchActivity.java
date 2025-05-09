package com.example.myapp.view.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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

        regulationService = new RegulationService(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        textViewHint = findViewById(R.id.textViewHint);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);

        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationAdapter = new RegulationAdapter(new ArrayList<>(), this);
        recyclerViewRegulations.setAdapter(regulationAdapter);

        loadRegulations();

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
                    textViewHint.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        buttonClear.setOnClickListener(v -> editTextSearch.setText(""));
    }

    private void loadRegulations() {
        textViewHint.setText("Loading data...");
        textViewHint.setVisibility(View.VISIBLE);
        recyclerViewRegulations.setVisibility(View.GONE);

        try {
            regulationList = regulationService.getAllRegulations();
            if (regulationList != null && !regulationList.isEmpty()) {
                regulationAdapter.updateData(regulationList);
                textViewHint.setVisibility(View.GONE);
                recyclerViewRegulations.setVisibility(View.VISIBLE);
            } else {
                textViewHint.setText("No regulation data available");
                textViewHint.setVisibility(View.VISIBLE);
                recyclerViewRegulations.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            textViewHint.setText("Error loading regulation data");
            recyclerViewRegulations.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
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
