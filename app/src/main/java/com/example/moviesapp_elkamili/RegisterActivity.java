package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText    etEmail, etPassword, etPasswordConfirm;
    private Button      bRegister;
    private TextView    btnTogglePassword, btnToggleConfirm;
    private ProgressBar progressRegister;
    private boolean     passVisible = false, confirmVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etPasswordConfirm = findViewById(R.id.etPasswordConfirm);
        bRegister         = findViewById(R.id.bRegister);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirm  = findViewById(R.id.btnToggleConfirm);
        progressRegister  = findViewById(R.id.progressRegister);

        // Bouton retour
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Toggle password
        btnTogglePassword.setOnClickListener(v -> {
            passVisible = !passVisible;
            etPassword.setTransformationMethod(passVisible
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            btnTogglePassword.setText(passVisible ? "🙈" : "👁");
            etPassword.setSelection(etPassword.getText().length());
        });

        // Toggle confirm
        btnToggleConfirm.setOnClickListener(v -> {
            confirmVisible = !confirmVisible;
            etPasswordConfirm.setTransformationMethod(confirmVisible
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            btnToggleConfirm.setText(confirmVisible ? "🙈" : "👁");
            etPasswordConfirm.setSelection(etPasswordConfirm.getText().length());
        });

        bRegister.setOnClickListener(v -> {
            String email    = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirm  = etPasswordConfirm.getText().toString().trim();

            if (email.isEmpty()) {
                etEmail.setError(getString(R.string.error_email_required)); etEmail.requestFocus(); return;
            }
            if (password.isEmpty()) {
                etPassword.setError(getString(R.string.error_password_required));
                etPassword.requestFocus(); return;
            }
            if (password.length() < 8) {
                etPassword.setError(getString(R.string.error_password_min));
                etPassword.requestFocus(); return;
            }
            if (!password.equals(confirm)) {
                etPasswordConfirm.setError(getString(R.string.error_password_match));
                etPasswordConfirm.requestFocus(); return;
            }

            setLoading(true);

            AppwriteService.registerWithEmail(this, email, password,
                    new AppwriteService.RegisterCallback() {
                        @Override public void onSuccess() {
                            runOnUiThread(() -> {
                                setLoading(false);
                                Toast.makeText(RegisterActivity.this,
                                        getString(R.string.register_success), Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                                finish();
                            });
                        }
                        @Override public void onError(String error) {
                            runOnUiThread(() -> {
                                setLoading(false);
                                Toast.makeText(RegisterActivity.this,
                                        getString(R.string.register_failed), Toast.LENGTH_LONG).show();
                            });
                        }
                    });
        });
    }

    private void setLoading(boolean loading) {
        bRegister.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
        progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
        etEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
        etPasswordConfirm.setEnabled(!loading);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }
}