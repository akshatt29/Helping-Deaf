package com.example.helpingdeaf;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class LogoutSplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set fullscreen layout
        setContentView(R.layout.activity_logout_splash);

        ImageView imageView = findViewById(R.id.imgLogoutSplash);
        imageView.setImageResource(R.drawable.logo_thanks916);

        // ⏳ Wait 2 seconds, then go to LoginActivity
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(LogoutSplashActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }, 2000); // 2 seconds
    }
}
