package com.example.myapp.view;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.myapp.R;  // Reference to automatically generated R resource class
import com.example.myapp.data.UserRepository;
import com.example.myapp.model.DataRepository;

public class LoginActivity extends AppCompatActivity {
    private EditText editTextUsername;
    private EditText editTextPassword;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        buttonLogin.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            boolean ok = UserRepository.getInstance()
                    .validateUser(LoginActivity.this,
                            username, password);

            if (ok) {
                Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                DataRepository.getInstance().initData(LoginActivity.this);
                startActivity(new android.content.Intent(LoginActivity.this, DataViewActivity.class));
            } else {
                Toast.makeText(this, "Username or password incorrect", Toast.LENGTH_SHORT).show();
            }
        });
    }
}