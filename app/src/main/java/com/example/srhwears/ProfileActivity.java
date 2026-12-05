package com.example.srhwears;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SessionManager session = new SessionManager(this);

        ((TextView) findViewById(R.id.tvAvatar)).setText(session.getInitials());
        ((TextView) findViewById(R.id.tvProfileName)).setText(session.getName());
        ((TextView) findViewById(R.id.tvProfileEmail)).setText(session.getEmail());
        ((TextView) findViewById(R.id.tvInfoName)).setText(session.getName());
        ((TextView) findViewById(R.id.tvInfoEmail)).setText(session.getEmail());

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();

            // Explicit intent: Profile -> Login (clear back stack)
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}