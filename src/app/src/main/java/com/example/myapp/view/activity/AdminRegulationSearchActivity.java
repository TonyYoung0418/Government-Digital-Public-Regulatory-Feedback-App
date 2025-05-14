package com.example.myapp.view.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.search.RegulationDataSearcher;
import com.example.myapp.service.RegulationService;
import com.example.myapp.view.adapter.AdminRegulationAdapter;
import com.example.myapp.view.activity.RegulationDetailActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for admin searching and managing regulations.
 * Searching Rule:
 *
 * Single-Search:
 * search regulation by id (type in any id)
 * search regulation by name (type in any word in title)
 * search regulation by content (type in any word in content)
 * search regulation by category (type in any category)
 *
 * Multi-search:
 * search regulation by category health and id 20008
 * search regulation by name rental and content standardize
 * search regulation by content sub and category ageing
 * search regulation by name school and content for and id 20014
 * search regulation by name school and id 20014 or id 20026
 * search regulation by name school and category education or category health
 *
 * Quoted-search:
 * search regulation by name "child"
 * search regulation by content "public transport"
 * search regulation by category "living arrangement"
 * search regulation by name "senior housing" and content "developers"
 *
 * Free-search:
 * ageing safety
 * housing systems
 * transport on-demand
 *
 * Other-search:
 * show all
 * hi admin
 * hello user
 */
public class AdminRegulationSearchActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private EditText editTextSearch;
    private Button buttonClear;
    private RecyclerView recyclerViewRegulations;
    private TextView textViewHint;

    private Button buttonAdd;

    private static final String TAG = "AdminRegulation";

    private RegulationService regulationService;
    private AdminRegulationAdapter regulationAdapter;
    private List<RegulationData> regulationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_regulation_search);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        buttonAdd = findViewById(R.id.buttonAdd);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);
        textViewHint = findViewById(R.id.textViewHint);

        // Setup toolbar as action bar
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Admin Regulations");

        toolbar.setNavigationOnClickListener(v -> {
            Log.d(TAG, "Up navigation clicked, finishing Activity");  // <-- log 导航
            finish();
        });

        // Initialize service and data list
        regulationService = new RegulationService(this);
        regulationList = new ArrayList<>();

        // Setup RecyclerView and adapter
        setupRecyclerView();

        // Load all regulations
        loadRegulations();

        // Search field text change listener
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRegulations(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear button click listener
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
        });

        buttonAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddRegulationActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list after returning from add/edit
        loadRegulations();
    }

    /**
     * Setup RecyclerView with layout manager and adapter.
     */
    private void setupRecyclerView() {
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationAdapter = new AdminRegulationAdapter(
                this,
                regulationList,
                new AdminRegulationAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(RegulationData reg) {
                        // Navigate to detail activity
                        Intent intent = new Intent(AdminRegulationSearchActivity.this,
                                RegulationDetailActivity.class);
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, reg.getId());
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, reg.getRegulationName());
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CATEGORY,
                                getCategoryNameById(reg.getCategoryID()));
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, reg.getContent());
                        intent.putExtra(RegulationDetailActivity.EXTRA_CATEGORY_ID, reg.getCategoryID());
                        startActivity(intent);
                    }

                    @Override
                    public void onEditClick(RegulationData reg) {
                        showEditDialog(reg);
                    }

                    @Override
                    public void onDeleteClick(RegulationData reg) {
                        new AlertDialog.Builder(AdminRegulationSearchActivity.this)
                                .setTitle("Delete Regulation")
                                .setMessage("Are you sure you want to delete regulation ID " + reg.getId() + "?")
                                .setPositiveButton("Delete", (dialog, which) -> {
                                    regulationService.deleteRegulation(reg);
                                    regulationList.remove(reg);
                                    regulationAdapter.updateData(regulationList);
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                });
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    /**
     * Load all regulations from service and update adapter.
     */
    private void loadRegulations() {
        regulationList.clear();
        regulationList.addAll(regulationService.getAllRegulations());
        regulationAdapter.updateData(regulationList);
    }

    /**
     * Filter regulations by keyword and update adapter.
     * @param keyword search keyword
     */
    private void filterRegulations(String keyword) {
        if (keyword.isEmpty()) {
            textViewHint.setVisibility(View.GONE);
            regulationAdapter.updateData(regulationList);
        } else {
            List<RegulationData> filtered = RegulationDataSearcher.searchRegulations(regulationList, keyword);
            if (filtered.isEmpty()) {
                textViewHint.setText("No matches found");
                textViewHint.setVisibility(View.VISIBLE);
            } else {
                textViewHint.setVisibility(View.GONE);
            }
            regulationAdapter.updateData(filtered);
        }
    }

    /**
     * Show dialog for editing regulation details.
     * @param reg regulation data to edit
     */
    private void showEditDialog(RegulationData reg) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        EditText etName = new EditText(this);
        etName.setText(reg.getRegulationName());
        EditText etContent = new EditText(this);
        etContent.setText(reg.getContent());
        layout.addView(etName);
        layout.addView(etContent);

        new AlertDialog.Builder(this)
                .setTitle("Edit Regulation")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    reg.setRegulationName(etName.getText().toString());
                    reg.setContent(etContent.getText().toString());
                    regulationService.updateRegulation(reg);
                    regulationAdapter.updateData(regulationList);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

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

    @Override
    public boolean onSupportNavigateUp() {
        Log.d(TAG, "Up navigation clicked, finishing Activity");
        finish();
        return true;
    }
}