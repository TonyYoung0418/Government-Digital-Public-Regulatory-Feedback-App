package com.example.myapp.view.activity;

import android.content.Intent;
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

/**
 * Activity for displaying a list of regulations filtered by category.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Initializing edge-to-edge layout and applying window insets</li>
 *   <li>Toolbar setup with up-navigation</li>
 *   <li>Retrieving category ID from Intent extras</li>
 *   <li>Loading all regulations from RegulationService</li>
 *   <li>Filtering regulations by category ID</li>
 *   <li>Displaying the filtered list in a RecyclerView</li>
 *   <li>Handling item clicks to open RegulationDetailActivity</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class RegulationsActivity extends AppCompatActivity {

    // Holds the full list of regulations fetched from service
    private List<RegulationData> allRegulations;
    // Category ID to filter by (obtained from Intent)
    private int categoryID;
    private RegulationService regulationService;
    private RecyclerView recyclerView;
    private TextView title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulations);

        // Initialize the service for fetching regulations
        regulationService = new RegulationService(this);

        // Set up the toolbar and enable up-navigation
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Enable edge-to-edge layout
        EdgeToEdge.enable(this);
        // Apply padding for status and navigation bars on the toolbar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        // Retrieve the category ID passed via Intent
        categoryID = getIntent().getIntExtra("categoryID", -1);

        // Set the title text for the regulations screen
        title = findViewById(R.id.regulationTitle);
        title.setText("Regulations");

        // Configure the RecyclerView for displaying regulations
        recyclerView = findViewById(R.id.regulationsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        // Load and display the regulations data
        loadRegulations();
    }

    /**
     * Fetches all regulations, filters by the selected category, and
     * sets up the RecyclerView adapter to display them.
     */
    private void loadRegulations() {
        try {
            // Fetch all regulations synchronously
            allRegulations = regulationService.getAllRegulations();

            if (allRegulations != null && !allRegulations.isEmpty()) {
                // Filter the list by the specified category ID
                List<RegulationData> filtered = filterByCategoryID(categoryID);

                // Initialize the adapter with a click listener
                RegulationAdapter adapter = new RegulationAdapter(filtered, regulation -> {
                    // Handle item clicks by opening the detail screen
                    openRegulationDetail(regulation);
                });

                // Attach the adapter to the RecyclerView
                recyclerView.setAdapter(adapter);
            } else {
                // No data available - log and show a toast
                Log.d("Regulations", "No regulation data available");
                Toast.makeText(
                        RegulationsActivity.this,
                        "No regulation data available",
                        Toast.LENGTH_SHORT
                ).show();
            }
        } catch (Exception e) {
            // An error occurred - log and notify the user
            Log.d("Regulations", "Error: " + e.getMessage());
            Toast.makeText(
                    RegulationsActivity.this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    /**
     * Launches the RegulationDetailActivity, passing all necessary data via Intent.
     */
    private void openRegulationDetail(RegulationData regulation) {
        Intent intent = new Intent(this, RegulationDetailActivity.class);
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, regulation.getId());
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, regulation.getRegulationName());
        intent.putExtra(
                RegulationDetailActivity.EXTRA_REGULATION_CATEGORY,
                getCategoryNameById(regulation.getCategoryID())
        );
        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, regulation.getContent());
        intent.putExtra(RegulationDetailActivity.EXTRA_CATEGORY_ID, regulation.getCategoryID());
        startActivity(intent);
    }

    /**
     * Returns the display name for a given category ID.
     */
    private String getCategoryNameById(int categoryId) {
        switch (categoryId) {
            case 1: return "Raising Kids";
            case 2: return "Living Arrangement";
            case 3: return "Ageing";
            case 4: return "Work";
            case 5: return "Education";
            case 6: return "Health";
            default: return "Unknown";
        }
    }

    /**
     * Filters the full list of regulations to only those matching the category ID.
     */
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
        // Handle toolbar up-navigation by finishing this activity
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
