package com.example.helpingdeaf;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class SpeechToSignOptionsActivity extends AppCompatActivity {

    private MaterialCardView btnSchool, btnWorkplace, btnPublic;
    private ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speech_to_sign_options);

        // Initialize UI (MATCHING XML TYPES)
        btnSchool = findViewById(R.id.btnSchool);
        btnWorkplace = findViewById(R.id.btnWorkplace);
        btnPublic = findViewById(R.id.btnPublic);
        ivBack = findViewById(R.id.ivBack);

        // Back navigation
        ivBack.setOnClickListener(v -> {
            onBackPressed();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Environment buttons
        btnSchool.setOnClickListener(v -> openSpeechScreen("school"));
        btnWorkplace.setOnClickListener(v -> openSpeechScreen("workplace"));
        btnPublic.setOnClickListener(v -> openSpeechScreen("public"));
    }

    private void openSpeechScreen(String mode) {
        Intent intent = new Intent(this, SpeechToSignActivity.class);
        intent.putExtra("MODE", mode);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
