package com.example.myapp.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;
import com.example.myapp.view.adapter.RegulationAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RegulationsActivity extends AppCompatActivity {

    private List<RegulationData> allRegulations;
    private int categoryID;   // Stores categoryID instead of category name
    private RegulationService regulationService;
    private RecyclerView recyclerView;
    private TextView title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulations);

        // Initialize RegulationService with context
        regulationService = new RegulationService(this);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        // Retrieve category ID from intent
        categoryID = getIntent().getIntExtra("categoryID", -1);

        title = findViewById(R.id.regulationTitle);
        title.setText("Regulations");

        // Configure RecyclerView
        recyclerView = findViewById(R.id.regulationsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        // Load data
        loadRegulations();
    }

    private void loadRegulations() {
        try {
            // Synchronously fetch data
            allRegulations = regulationService.getAllRegulations();

            if (allRegulations != null && !allRegulations.isEmpty()) {
                // Data loaded successfully, filter by category ID
                List<RegulationData> filtered = filterByCategoryID(categoryID);

                // Set up adapter with click listener
                RegulationAdapter adapter = new RegulationAdapter(filtered, regulation -> {
                    // Handle item click - navigate to detail activity
                    openRegulationDetail(regulation);
                });

                recyclerView.setAdapter(adapter);
            } else {
                // No data available
                Log.d("Regulations", "No regulation data available");
                Toast.makeText(RegulationsActivity.this,
                        "No regulation data available", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.d("Regulations", "Error: " + e.getMessage());
            Toast.makeText(RegulationsActivity.this,
                    "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Navigate to regulation detail page
     */
    private void openRegulationDetail(RegulationData regulation) {
        android.content.Intent intent = new android.content.Intent(this, RegulationDetailActivity.class);

        // Pass regulation data to the detail activity
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, regulation.getId());
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, regulation.getRegulationName());
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CATEGORY,
                getCategoryNameById(regulation.getCategoryID()));
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, regulation.getContent());
        intent.putExtra(RegulationDetailActivity.EXTRA_CATEGORY_ID, regulation.getCategoryID());

        // Start the activity
        startActivity(intent);
    }

    /**
     * Get category name from ID
     */
    private String getCategoryNameById(int categoryId) {
        switch (categoryId) {
            case 1:
                return "Raising Kids";
            case 2:
                return "Living Arrangement";
            case 3:
                return "Ageing";
            case 4:
                return "Work";
            case 5:
                return "Education";
            case 6:
                return "Health";
            default:
                return "Unknown";
        }
    }

    private List<RegulationData> filterByCategoryID(int categoryID) {
        if (allRegulations == null) {
            return new ArrayList<>();
        }

        return allRegulations.stream()
                .filter(r -> r.getCategoryID() == categoryID)
                .collect(Collectors.toList());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}