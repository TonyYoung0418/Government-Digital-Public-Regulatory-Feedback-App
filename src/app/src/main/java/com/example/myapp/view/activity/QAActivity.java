package com.example.myapp.view.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapp.R;
import com.example.myapp.service.LLMService;

/**
 * QAActivity: Presents a UI for the user to ask a question,
 * invokes the LLMService to get an answer, and displays the result.
 */
public class QAActivity extends AppCompatActivity {

    private EditText editTextQuestion;
    private Button buttonAsk;
    private ProgressBar progressBar;
    private TextView textViewAnswer;

    // Service layer for LLM Q&A
    private LLMService llmService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qa);

        // 1) Bind views
        editTextQuestion = findViewById(R.id.editTextQuestion);
        buttonAsk = findViewById(R.id.buttonAsk);
        progressBar = findViewById(R.id.progressBar);
        textViewAnswer = findViewById(R.id.textViewAnswer);

        // 2) Initialize LLMService instance
        llmService = new LLMService();

        // 3) Set click listener on the "Submit" button
        buttonAsk.setOnClickListener(v -> {
            String question = editTextQuestion.getText().toString().trim();
            if (question.isEmpty()) {
                // Show a quick toast if no question was entered
                Toast.makeText(QAActivity.this,
                        "Please enter a question",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            // Send the question to the LLM
            submitQuestion(question);
        });
    }

    /**
     * Sends the user's question to LLMService and handles the asynchronous response.
     *
     * @param question the user's input question
     */
    private void submitQuestion(String question) {
        // Show loading spinner and hide previous answer
        progressBar.setVisibility(ProgressBar.VISIBLE);
        textViewAnswer.setVisibility(TextView.GONE);

        // Invoke the LLMService; callbacks occur off the UI thread
        llmService.askQuestion(question, answer -> {
            // Switch back to the UI thread to update views
            runOnUiThread(() -> {
                // Hide loading spinner
                progressBar.setVisibility(ProgressBar.GONE);
                // Display the answer text
                textViewAnswer.setText(answer);
                textViewAnswer.setVisibility(TextView.VISIBLE);
            });
        });
    }
}
