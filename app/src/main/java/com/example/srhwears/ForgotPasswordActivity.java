package com.example.srhwears;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "extra_email";

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        session = new SessionManager(this);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        Button btnSend = findViewById(R.id.btnSend);
        View ivBack = findViewById(R.id.ivBack);
        View tvBackLogin = findViewById(R.id.tvBackLogin);

        ivBack.setOnClickListener(v -> finish());
        tvBackLogin.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> {
            tilEmail.setError(null);
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();

            if (!Validators.isValidEmail(email)) {
                tilEmail.setError(getString(R.string.error_email));
                return;
            }
            if (!session.emailExists(email)) {
                tilEmail.setError(getString(R.string.error_no_account));
                return;
            }

            // Simulated password recovery
            Toast.makeText(this, R.string.msg_link_sent, Toast.LENGTH_LONG).show();

            // Explicit intent: Forgot -> Reset (passing the email)
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
            intent.putExtra(EXTRA_EMAIL, email);
            startActivity(intent);
            finish();
        });
    }
}