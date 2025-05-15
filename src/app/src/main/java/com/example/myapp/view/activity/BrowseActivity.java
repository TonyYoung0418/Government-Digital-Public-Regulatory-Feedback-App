package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapp.R;
import com.example.myapp.view.activity.RegulationsActivity;

/**
 * Activity for browsing regulation categories and navigating to the regulations list.
 *
 * <p>This activity handles:
 * <ul>
 *   <li>Edge-to-edge layout configuration</li>
 *   <li>Toolbar setup with back/up navigation</li>
 *   <li>Applying window inset padding to the main view</li>
 *   <li>Mapping category view clicks to category IDs and starting RegulationsActivity</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class BrowseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Enable edge-to-edge layout so content can extend under system bars
        EdgeToEdge.enable(this);
        // Inflate the browse_activity layout
        setContentView(R.layout.browse_activity);

        // Set up the toolbar as the app bar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable the back/up button in the toolbar if available
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Apply window insets to the main container so content is not obscured
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                }
        );
    }

    /**
     * Handle category button clicks by reading the view tag, mapping to a category ID,
     * and launching RegulationsActivity with the selected category.
     */
    public void onCategoryClicked(View view) {
        // Retrieve the tag to determine which category was clicked
        String tag = (String) view.getTag();
        int categoryID = -1;

        // Map tag values to corresponding category IDs
        switch (tag) {
            case "raising_kid":
                categoryID = 1;
                break;
            case "living_arrangement":
                categoryID = 2;
                break;
            case "ageing":
                categoryID = 3;
                break;
            case "work":
                categoryID = 4;
                break;
            case "education":
                categoryID = 5;
                break;
            case "health":
                categoryID = 6;
                break;
        }

        // Create intent to start RegulationsActivity with the selected category ID
        Intent intent = new Intent(this, RegulationsActivity.class);
        intent.putExtra("categoryID", categoryID);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Finish this activity when the up button is pressed
        finish();
        return true;
    }
}
