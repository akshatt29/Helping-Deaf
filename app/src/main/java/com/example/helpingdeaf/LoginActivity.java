package com.example.helpingdeaf;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private boolean passwordVisible = false;

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignup, tvForgotPassword;
    private ImageView btnToggle;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // ── Initialize Firebase Auth ───────────────────────────
        auth = FirebaseAuth.getInstance();

        // ── UI References ─────────────────────────────────────
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignup = findViewById(R.id.tvSignup);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnToggle = findViewById(R.id.btnTogglePassword);

        // ── Fade-in animation ──────────────────────────
        View root = findViewById(R.id.scrollView);
        if (root != null) {
            root.setAlpha(0f);
            root.animate().alpha(1f).setDuration(400).start();
        }

        // ── Password toggle ────────────────────────────
        btnToggle.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                etPassword.setTransformationMethod(null);
                btnToggle.setAlpha(1.0f);
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnToggle.setAlpha(0.5f);
            }
            etPassword.setSelection(etPassword.getText() != null ? etPassword.getText().length() : 0);
        });

        // ── Login button with lift animation + Firebase login ──
        btnLogin.setOnClickListener(v -> {
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(100)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(200).start())
                    .start();

            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(a -> {
                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // ── Forgot password ────────────────────────────
        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "Password reset coming soon", Toast.LENGTH_SHORT).show()
        );

        // ── Sign up link with styled span ──────────────
        String fullText = "Don't have an account? Sign up";
        SpannableString spannable = new SpannableString(fullText);
        int signUpStart = fullText.indexOf("Sign up");

        spannable.setSpan(
                new ForegroundColorSpan(ContextCompat.getColor(this, android.R.color.holo_blue_dark)),
                signUpStart,
                fullText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                startActivity(new Intent(LoginActivity.this, SignupActivity.class));
            }
        }, signUpStart, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvSignup.setText(spannable);
        tvSignup.setMovementMethod(LinkMovementMethod.getInstance());
        tvSignup.setHighlightColor(android.graphics.Color.TRANSPARENT);
    }
}
