package com.tekxai.tracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private SessionManager session;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.btnDemoEmployee).setOnClickListener(v -> {
            etEmail.setText("saad@tekxai.com");
            etPassword.setText("123456");
        });
        findViewById(R.id.btnDemoAdmin).setOnClickListener(v -> {
            etEmail.setText("admin@tekxai.com");
            etPassword.setText("admin123");
        });
    }

    private void attemptLogin() {
        String email = String.valueOf(etEmail.getText()).trim().toLowerCase();
        String pass = String.valueOf(etPassword.getText());
        tilEmail.setError(null);
        tilPassword.setError(null);

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            return;
        }
        if (pass.isEmpty()) {
            tilPassword.setError("Password is required");
            return;
        }
        User user = DatabaseHelper.getInstance(this).login(email, pass);
        if (user == null) {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            return;
        }
        session.login(user.id);
        openMain();
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
