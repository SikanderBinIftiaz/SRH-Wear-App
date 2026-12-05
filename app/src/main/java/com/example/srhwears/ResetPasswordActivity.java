package com.example.srhwears;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword, tilConfirm;
    private TextInputEditText etNewPassword, etConfirm;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        session = new SessionManager(this);

        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirm);
        Button btnReset = findViewById(R.id.btnReset);
        View ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(v -> finish());
        btnReset.setOnClickListener(v -> attemptReset());
    }

    private void attemptReset() {
        tilNewPassword.setError(null);
        tilConfirm.setError(null);

        String newPass = etNewPassword.getText() == null ? "" : etNewPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        boolean valid = true;
        if (!Validators.isValidPassword(newPass)) {
            tilNewPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }
        if (confirm.isEmpty()) {
            tilConfirm.setError(getString(R.string.error_required));
            valid = false;
        } else if (!confirm.equals(newPass)) {
            tilConfirm.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) return;

        session.updatePassword(newPass);
        Toast.makeText(this, R.string.msg_reset_success, Toast.LENGTH_LONG).show();

        // Explicit intent: Reset -> Login (clear back stack)
        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}