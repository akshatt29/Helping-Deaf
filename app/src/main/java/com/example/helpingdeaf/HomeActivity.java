package com.example.helpingdeaf;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private DrawerLayout drawerLayout;
    private TextView btnLogout;
    private ImageView btnMenu;

    // Cards
    private MaterialCardView cardAmbulanceDetector;
    private MaterialCardView cardSpeechToSign;
    private MaterialCardView cardISLToText;
    private MaterialCardView visualizeISL;
    private MaterialCardView cardLearnISL;

    private MaterialButton fabChat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();

        // 🔐 Session protection
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ================= FIND VIEWS =================
        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        btnLogout = findViewById(R.id.btnLogout);

        cardAmbulanceDetector = findViewById(R.id.cardAmbulanceDetector);
        cardSpeechToSign = findViewById(R.id.cardSpeechToSign);
        cardISLToText = findViewById(R.id.cardISLToText);
        visualizeISL = findViewById(R.id.visualizeISL);
        cardLearnISL = findViewById(R.id.cardLearnISL);

        fabChat = findViewById(R.id.fabChat);

        // ================= CLICK LISTENERS =================

        // 🚑 Ambulance Detector
        cardAmbulanceDetector.setOnClickListener(v ->
                startActivity(new Intent(this, AmbulanceDetectorActivity.class))
        );

        // 🔊 Speech to Sign
        cardSpeechToSign.setOnClickListener(v ->
                startActivity(new Intent(this, SpeechToSignOptionsActivity.class))
        );

        // 🤟 ISL to Text
        cardISLToText.setOnClickListener(v -> {
            String url = "https://signdetecs.vercel.app/";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });


        // 💜 Raise Funds
        visualizeISL.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://akshatt29.github.io/ai_avatar/"));
            startActivity(intent);
        });

        // 📚 Learn ISL
        cardLearnISL.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://indiansignlanguage.org/"));
            startActivity(intent);
        });

        // 🤖 Chatbot
        fabChat.setOnClickListener(v ->
                startActivity(new Intent(this, ChatbotActivity.class))
        );

        // ☰ Open Drawer
        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(Gravity.START)
        );

        // 🔓 Logout
        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {
        auth.signOut();

        Intent intent = new Intent(this, LogoutSplashActivity.class);
        startActivity(intent);
        finish();
    }
}
