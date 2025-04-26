package com.example.myapp.view.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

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
import com.example.myapp.util.RegulationParser;
import com.example.myapp.view.adapter.RegulationAdapter;

import java.util.List;
import java.util.stream.Collectors;

public class RegulationsActivity extends AppCompatActivity {

    private List<RegulationData> allRegulations;
    private int categoryID;   // Now store categoryID instead of category name

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulations);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        // Receive category ID
        categoryID = getIntent().getIntExtra("categoryID", -1);

        TextView title = findViewById(R.id.regulationTitle);
        title.setText("Regulations");

        // Load all regulations
        allRegulations = RegulationParser.parseFromAssets(this, "regulations.json");

        // Filter regulations by the selected category ID
        List<RegulationData> filtered = filterByCategoryID(categoryID);

        // Setup RecyclerView
        RecyclerView recyclerView = findViewById(R.id.regulationsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        RegulationAdapter adapter = new RegulationAdapter(filtered, regulation -> {
            // Optional: handle clicks here
        });

        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);
    }

    private List<RegulationData> filterByCategoryID(int categoryID) {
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
