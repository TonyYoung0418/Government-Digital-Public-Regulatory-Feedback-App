package com.example.myapp.view.activity;

import android.os.Bundle;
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

        // Initialize RegulationService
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

        // Load data from Firebase
        loadRegulations();
    }

    private void loadRegulations() {
        // Fetch data asynchronously
        regulationService.getAllRegulationsAsync(new RegulationService.RegulationDataCallback() {
            @Override
            public void onComplete(boolean success, List<RegulationData> regulations) {
                if (success && regulations != null && !regulations.isEmpty()) {
                    // Data loaded successfully, filter by category ID
                    allRegulations = regulations;
                    List<RegulationData> filtered = filterByCategoryID(categoryID);

                    // Set up adapter
                    RegulationAdapter adapter = new RegulationAdapter(filtered, regulation -> {
                        // Optional: handle clicks here
                    });

                    recyclerView.setAdapter(adapter);
                } else {
                    // Data loading failed or empty
                    Toast.makeText(RegulationsActivity.this,
                            "Unable to load regulation data, please try again later", Toast.LENGTH_SHORT).show();
                }
            }
        });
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