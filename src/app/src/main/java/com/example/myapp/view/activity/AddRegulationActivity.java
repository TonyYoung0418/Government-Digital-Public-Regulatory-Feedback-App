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

public class AddRegulationActivity extends AppCompatActivity {
    private RegulationService regulationService;
    private static final String TAG = "AddRegulationActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_regulation);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar_add);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Add Regulation");

        regulationService = new RegulationService(this);

        // Find views
        EditText etRegId     = findViewById(R.id.etRegId);
        EditText etName      = findViewById(R.id.etName);
        EditText etCategory  = findViewById(R.id.etCategoryId);
        EditText etContent   = findViewById(R.id.etContent);
        Button   btnSave     = findViewById(R.id.buttonSave);

        //ID = max(existing IDs) + 1
        List<RegulationData> all = regulationService.getAllRegulations();
        int maxId = 0;
        for (RegulationData r : all) {
            if (r.getId() > maxId) maxId = r.getId();
        }
        int newId = maxId + 1;
        etRegId.setText(String.valueOf(newId));

        // Save 
        btnSave.setOnClickListener(v -> {
            try {
                int id       = Integer.parseInt(etRegId.getText().toString().trim());
                String name  = etName.getText().toString().trim();
                int catId    = Integer.parseInt(etCategory.getText().toString().trim());
                String content = etContent.getText().toString().trim();

                if (name.isEmpty() || content.isEmpty()) {
                    Log.d(TAG, "NameContentError: Name and Content cannot be empty");
                    Toast.makeText(this, "Name and Content cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                RegulationData reg = new RegulationData(id, name, catId, content);
                regulationService.addRegulation(reg);
                Log.d(TAG, "Success: Added successfully");
                Toast.makeText(this, "Added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } catch (NumberFormatException e) {
                Log.d(TAG, "NumberFormatError: Please enter valid numbers for ID and Category");
                Toast.makeText(this, "Please enter valid numbers for ID and Category", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
