package com.example.helpingdeaf;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignupActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone, etPassword;
    private Button btnSignup;
    private TextView tvLogin, tvTerms;
    private ImageView btnToggle;
    private boolean passwordVisible = false;

    private FirebaseAuth auth;
    private DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // ── Firebase setup ─────────────────────────────
        auth = FirebaseAuth.getInstance();
        ref = FirebaseDatabase.getInstance().getReference("users");

        // ── UI references ──────────────────────────────
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnSignup = findViewById(R.id.btnSignup);
        tvLogin = findViewById(R.id.tvLogin);
        tvTerms = findViewById(R.id.tvTerms);
        btnToggle = findViewById(R.id.btnTogglePassword);

        // ── Fade-in ───────────────────────────────────
        View root = findViewById(R.id.scrollView);
        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(380).start();

        // ── Staggered card entry ──────────────────────
        View card = findViewById(R.id.cardSignup);
        if (card != null) {
            card.setTranslationY(30f);
            card.setAlpha(0f);
            card.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setStartDelay(150)
                    .setDuration(350)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        // ── Password toggle ───────────────────────────
        btnToggle.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                etPassword.setTransformationMethod(null);
                btnToggle.setAlpha(1.0f);
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnToggle.setAlpha(0.5f);
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // ── Terms text clickable ───────────────────────
        String full = "I agree to the Terms of Service and Privacy Policy";
        SpannableString span = new SpannableString(full);
        int accentColor = ContextCompat.getColor(this, android.R.color.holo_blue_dark);

        int tosStart = full.indexOf("Terms of Service");
        int tosEnd = tosStart + "Terms of Service".length();
        span.setSpan(new ForegroundColorSpan(accentColor), tosStart, tosEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Toast.makeText(SignupActivity.this, "Terms of Service", Toast.LENGTH_SHORT).show();
            }
        }, tosStart, tosEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        int ppStart = full.indexOf("Privacy Policy");
        int ppEnd = ppStart + "Privacy Policy".length();
        span.setSpan(new ForegroundColorSpan(accentColor), ppStart, ppEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Toast.makeText(SignupActivity.this, "Privacy Policy", Toast.LENGTH_SHORT).show();
            }
        }, ppStart, ppEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvTerms.setText(span);
        tvTerms.setMovementMethod(LinkMovementMethod.getInstance());
        tvTerms.setHighlightColor(Color.TRANSPARENT);

        // ── Signup button logic ────────────────────────
        btnSignup.setOnClickListener(v -> {
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(100)
                    .withEndAction(() ->
                            v.animate().scaleX(1f).scaleY(1f).setDuration(200).start()
                    ).start();
            registerUser();
        });

        // ── Login link ─────────────────────────────────
        String loginFull = "Already have an account? Login";
        SpannableString loginSpan = new SpannableString(loginFull);
        int loginStart = loginFull.indexOf("Login");
        loginSpan.setSpan(new ForegroundColorSpan(accentColor), loginStart, loginFull.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        loginSpan.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                finish();
            }
        }, loginStart, loginFull.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvLogin.setText(loginSpan);
        tvLogin.setMovementMethod(LinkMovementMethod.getInstance());
        tvLogin.setHighlightColor(Color.TRANSPARENT);
    }

    // ── Firebase registration logic ───────────────────
    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        CheckBox cbTerms = findViewById(R.id.cbTerms);

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Please accept the terms to continue", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pass.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(a -> {
                    String uid = auth.getUid();
                    if (uid != null) {
                        User user = new User(name, email, phone);
                        ref.child(uid).setValue(user);
                    }
                    Toast.makeText(this, "Signup successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SignupActivity.this, HomeActivity.class));
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
