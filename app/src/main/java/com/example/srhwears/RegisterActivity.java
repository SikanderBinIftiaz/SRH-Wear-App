package com.example.srhwears;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        session = new SessionManager(this);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        View ivBack = findViewById(R.id.ivBack);
        Button btnCreate = findViewById(R.id.btnCreate);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);

        ivBack.setOnClickListener(v -> finish());
        tvLoginLink.setOnClickListener(v -> goToLogin());
        btnCreate.setOnClickListener(v -> attemptRegister());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = text(etName).trim();
        String email = text(etEmail).trim();
        String password = text(etPassword);
        String confirm = text(etConfirm);

        boolean valid = true;

        if (!Validators.isValidName(name)) {
            tilName.setError(getString(R.string.error_name));
            valid = false;
        }
        if (!Validators.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_email));
            valid = false;
        }
        if (!Validators.isValidPassword(password)) {
            tilPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }
        if (confirm.isEmpty()) {
            tilConfirm.setError(getString(R.string.error_required));
            valid = false;
        } else if (!confirm.equals(password)) {
            tilConfirm.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) return;

        session.saveUser(name, email, password);
        Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_LONG).show();
        goToLogin();
    }

    private void goToLogin() {
        // Explicit intent: Register -> Login
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}