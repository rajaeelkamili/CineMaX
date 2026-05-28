package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText  etEmail, etPassword;
    private Button    bLogin;
    private TextView  tvRegister, btnTogglePassword;
    private ProgressBar progressLogin;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        bLogin            = findViewById(R.id.bLogin);
        tvRegister        = findViewById(R.id.tvRegister);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        progressLogin     = findViewById(R.id.progressLogin);

        // Animation d'entrée
        animateEntrance();

        // Toggle password visibility
        btnTogglePassword.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            etPassword.setTransformationMethod(passwordVisible
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            btnTogglePassword.setText(passwordVisible ? "🙈" : "👁");
            etPassword.setSelection(etPassword.getText().length());
        });

        bLogin.setOnClickListener(v -> {
            String email    = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty()) {
                etEmail.setError(getString(R.string.error_email_required));
                etEmail.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError(getString(R.string.error_password_required));
                etPassword.requestFocus();
                return;
            }

            setLoading(true);

            AppwriteService.loginWithEmail(this, email, password,
                    new AppwriteService.LoginCallback() {
                        @Override public void onSuccess() {
                            runOnUiThread(() -> {
                                setLoading(false);
                                Intent i = new Intent(LoginActivity.this, MainActivity.class);
                                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(i);
                                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                                finish();
                            });
                        }
                        @Override public void onError(String error) {
                            runOnUiThread(() -> {
                                setLoading(false);
                                // Message précis selon le code d'erreur
                                String msg;
                                if (error.contains("401") || error.contains("invalid_credentials")) {
                                    msg = getString(R.string.error_wrong_credentials);
                                } else if (error.contains("400")) {
                                    msg = getString(R.string.error_invalid_email);
                                } else if (error.contains("No internet") || error.contains("timeout")) {
                                    msg = getString(R.string.error_no_internet);
                                } else {
                                    msg = getString(R.string.error_login_failed);
                                }
                                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                                etPassword.setError(getString(R.string.error_check_credentials));
                                etEmail.requestFocus();
                            });
                        }
                    });
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void setLoading(boolean loading) {
        bLogin.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        etEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
    }

    private void animateEntrance() {
        View logoIcon = findViewById(R.id.logoIcon);
        if (logoIcon != null) {
            logoIcon.setAlpha(0f);
            logoIcon.setScaleX(0.5f);
            logoIcon.setScaleY(0.5f);
            logoIcon.animate()
                    .alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(500)
                    .setInterpolator(new android.view.animation.OvershootInterpolator())
                    .start();
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }
}