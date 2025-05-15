package com.example.myapp.view.activity;

import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.service.RegulationService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.Collections;

/**
 * Espresso tests for RegulationsActivity,
 * verifying Toasts by checking Logcat output under the "Regulations" tag.
 *
 * Author: Feiran Wu u7896083
 */
@RunWith(AndroidJUnit4.class)
public class RegulationsActivityTest {

    @Before
    public void setUp() throws Exception {
        // Reset in-memory data in the test-only stub
        RegulationService.clearAll();
        // Clear existing logs so tests only see fresh entries
        InstrumentationRegistry.getInstrumentation()
                .getUiAutomation()
                .executeShellCommand("logcat -c");
        RegulationService.setThrowOnGetAll(false);
    }


    @After
    public void tearDown() {
        RegulationService.clearAll();
        RegulationService.setThrowOnGetAll(false);
    }

    /**
     * When there is no regulation data,
     * the activity should log "No regulation data available".
     */
    @Test
    public void testNoData_logsNoDataAvailable() throws Exception {
        // Seed the stub with an empty list
        RegulationService.setAll(Collections.emptyList());

        // Build an Intent with the required extra
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RegulationsActivity.class
        );
        intent.putExtra("categoryID", 1);

        // Launch the activity
        try (ActivityScenario<RegulationsActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Wait for UI tasks (including Log.d) to complete
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            // Give logcat a moment to flush
            SystemClock.sleep(300);

            // Read and verify the log output
            String logs = readLogcat();
            assertTrue(
                    "Expected log 'No regulation data available', but was:\n" + logs,
                    logs.contains("No regulation data available")
            );
        }
    }

    /**
     * When getAllRegulations() throws, loadRegulations()
     * should catch and log "Error: Simulated error".
     */
    @Test
    public void testError_logsErrorMessage() throws Exception {
        // Arrange: make stub throw
        RegulationService.setThrowOnGetAll(true);

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RegulationsActivity.class
        );
        intent.putExtra("categoryID", 1);

        // Act: launch
        try (ActivityScenario<RegulationsActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Wait until Log.d() in the catch block has executed
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(300);

            // Assert: catch-block log is present
            String logs = readLogcat();
            assertTrue(
                    "Expected 'Error: Simulated error' in logs, but was:\n" + logs,
                    logs.contains("Error: Simulated error")
            );
        }
    }
    /**
     * Helper method to read only the "Regulations" tag from logcat.
     */
    private String readLogcat() throws Exception {
        ParcelFileDescriptor pfd =
                InstrumentationRegistry.getInstrumentation()
                        .getUiAutomation()
                        .executeShellCommand("logcat -d Regulations:D *:S");
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(pfd.getFileDescriptor())
                )
        );
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }
}
