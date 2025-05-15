package com.example.myapp.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;

import java.util.List;

/**
 * Activity for adding new regulations to the system.
 *
 * <p>This class initializes the UI components, automatically assigns
 * a new regulation ID, and handles the save action with input validation,
 * logging, and user feedback via toasts.
 *
 * @author Chengxu Yang u7954427
 */
public class AddRegulationActivity extends AppCompatActivity {
    private RegulationService regulationService;
    private static final String TAG = "AddRegulationActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_regulation);

        // Setup toolbar with back navigation and title
        Toolbar toolbar = findViewById(R.id.toolbar_add);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Add Regulation");

        // Initialize regulation service for CRUD operations
        regulationService = new RegulationService(this);

        // Initialize input and action views
        EditText etRegId    = findViewById(R.id.etRegId);
        EditText etName     = findViewById(R.id.etName);
        EditText etCategory = findViewById(R.id.etCategoryId);
        EditText etContent  = findViewById(R.id.etContent);
        Button   btnSave    = findViewById(R.id.buttonSave);

        // Calculate next available ID based on existing regulations
        List<RegulationData> allRegs = regulationService.getAllRegulations();
        int maxId = 0;
        for (RegulationData reg : allRegs) {
            if (reg.getId() > maxId) {
                maxId = reg.getId();
            }
        }
        int newId = maxId + 1;
        etRegId.setText(String.valueOf(newId));

        // Handle save button click
        btnSave.setOnClickListener(v -> {
            try {
                // Extract and parse user input
                int id          = Integer.parseInt(etRegId.getText().toString().trim());
                String name     = etName.getText().toString().trim();
                int categoryId  = Integer.parseInt(etCategory.getText().toString().trim());
                String content  = etContent.getText().toString().trim();

                // Validate required fields
                if (name.isEmpty() || content.isEmpty()) {
                    Log.d(TAG, "ValidationError: Name and content are required");
                    Toast.makeText(this, "Name and content cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Create and save new regulation
                RegulationData newReg = new RegulationData(id, name, categoryId, content);
                regulationService.addRegulation(newReg);
                Log.d(TAG, "AddSuccess: Regulation added with ID " + id);
                Toast.makeText(this, "Regulation added successfully", Toast.LENGTH_SHORT).show();
                finish();

            } catch (NumberFormatException e) {
                // Log and notify user of invalid number input
                Log.d(TAG, "NumberFormatError: Invalid ID or category format", e);
                Toast.makeText(this, "Please enter valid numbers for ID and category", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Handle toolbar back navigation
        onBackPressed();
        return true;
    }
}
