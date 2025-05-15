/**
 * Activity that displays a private profile screen when the user's profile is set to private.
 *
 * <p>This activity:
 * <ul>
 *   <li>Inflates the private profile layout</li>
 *   <li>Configures the toolbar with a back/up button and title</li>
 * </ul>
 *
 * @author Yixiao Zhao u8022117
 */
package com.example.myapp.view.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.myapp.R;


public class PrivateProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the layout for the private profile screen
        setContentView(R.layout.activity_private_profile);

        // Set up toolbar as the app bar
        Toolbar toolbar = findViewById(R.id.toolbar_private);
        setSupportActionBar(toolbar);
        // Enable the up/back button in the toolbar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        // Set the toolbar title to indicate privacy
        getSupportActionBar().setTitle("Profile Private");
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Handle toolbar up/navigation click by navigating back
        onBackPressed();
        return true;
    }
}
