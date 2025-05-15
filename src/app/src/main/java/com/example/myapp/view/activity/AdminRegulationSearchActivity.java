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
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Toolbar initialization with up-navigation</li>
 *   <li>Parsing and responding to search input for single, multi, quoted, free, and other search modes</li>
 *   <li>Clear and Add buttons for search control and new regulation creation</li>
 *   <li>RecyclerView setup with adapter for displaying regulation list</li>
 *   <li>Filtering of regulations via RegulationDataSearcher and keyword matching</li>
 *   <li>Edit and delete operations via dialogs and service callbacks</li>
 *   <li>Category ID to name mapping for detail navigation</li>
 *   <li>Automatic list refresh on resume after add/edit</li>
 * </ul>
 *
 * @author Yijia Wang (u7952272)
 */
public class AdminRegulationSearchActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private EditText editTextSearch;
    private Button buttonClear;
    private RecyclerView recyclerViewRegulations;
    private TextView textViewHint;
    private Button buttonAdd;

    private static final String TAG = "AdminRegulation";

    // Service for accessing regulation data
    private RegulationService regulationService;
    // Adapter for the RecyclerView
    private AdminRegulationAdapter regulationAdapter;
    // Data source for the list of regulations
    private List<RegulationData> regulationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_regulation_search);

        // Bind UI components by ID
        toolbar = findViewById(R.id.toolbar);
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        buttonAdd = findViewById(R.id.buttonAdd);
        recyclerViewRegulations = findViewById(R.id.recyclerViewRegulations);
        textViewHint = findViewById(R.id.textViewHint);

        // Set up toolbar as action bar and enable up-navigation
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Admin Regulations");

        // Handle up-navigation click, log event for testing
        toolbar.setNavigationOnClickListener(v -> {
            Log.d(TAG, "Up navigation clicked, finishing Activity");
            finish();
        });

        // Initialize the regulation service and data list
        regulationService = new RegulationService(this);
        regulationList = new ArrayList<>();

        // Configure RecyclerView layout manager and adapter
        setupRecyclerView();

        // Load and display all regulations initially
        loadRegulations();

        // Listen for text changes in search field to filter regulations
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRegulations(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Clear search input when clear button is pressed
        buttonClear.setOnClickListener(v -> editTextSearch.setText(""));

        // Navigate to AddRegulationActivity when Add button is pressed
        buttonAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddRegulationActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh regulation list after returning from add/edit
        loadRegulations();
    }

    /**
     * Setup RecyclerView with a linear layout manager and attach adapter.
     */
    private void setupRecyclerView() {
        recyclerViewRegulations.setLayoutManager(new LinearLayoutManager(this));
        regulationAdapter = new AdminRegulationAdapter(
                this,
                regulationList,
                new AdminRegulationAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(RegulationData reg) {
                        // Navigate to detail view with regulation data passed via Intent
                        Intent intent = new Intent(
                                AdminRegulationSearchActivity.this,
                                RegulationDetailActivity.class
                        );
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, reg.getId());
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, reg.getRegulationName());
                        intent.putExtra(
                                RegulationDetailActivity.EXTRA_REGULATION_CATEGORY,
                                getCategoryNameById(reg.getCategoryID())
                        );
                        intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, reg.getContent());
                        intent.putExtra(RegulationDetailActivity.EXTRA_CATEGORY_ID, reg.getCategoryID());
                        startActivity(intent);
                    }

                    @Override
                    public void onEditClick(RegulationData reg) {
                        // Show dialog for editing the selected regulation
                        showEditDialog(reg);
                    }

                    @Override
                    public void onDeleteClick(RegulationData reg) {
                        // Confirm deletion with an AlertDialog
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
                }
        );
        recyclerViewRegulations.setAdapter(regulationAdapter);
    }

    /**
     * Load all regulations from the service and update the adapter's data.
     */
    private void loadRegulations() {
        regulationList.clear();
        regulationList.addAll(regulationService.getAllRegulations());
        regulationAdapter.updateData(regulationList);
    }

    /**
     * Filter the regulation list based on the provided keyword and update the view.
     * @param keyword search keyword entered by the user
     */
    private void filterRegulations(String keyword) {
        if (keyword.isEmpty()) {
            textViewHint.setVisibility(View.GONE);
            regulationAdapter.updateData(regulationList);
        } else {
            List<RegulationData> filtered =
                    RegulationDataSearcher.searchRegulations(regulationList, keyword);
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
     * Display an edit dialog allowing the admin to modify regulation name and content.
     * @param reg the RegulationData object to edit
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

    /**
     * Map a category ID to its display name.
     * @param categoryId integer ID of the category
     * @return human-readable category name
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

    @Override
    public boolean onSupportNavigateUp() {
        // Handle toolbar up-navigation, log for testing, then finish
        Log.d(TAG, "Up navigation clicked, finishing Activity");
        finish();
        return true;
    }
}
