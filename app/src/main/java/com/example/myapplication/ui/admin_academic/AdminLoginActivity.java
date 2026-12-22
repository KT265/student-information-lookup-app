package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityAdminLoginBinding;

/**
 * Member 2 (feat/admin-academic): Admin Login UI clone with password visibility toggle
 * and preview navigation into AdminMainActivity.
 */
public class AdminLoginActivity extends AppCompatActivity {

    private ActivityAdminLoginBinding binding;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityAdminLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.adminLoginRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnBackToClient.setOnClickListener(v -> finish());

        binding.btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        binding.btnLoginAdmin.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMainActivity.class));
            finish();
        });
    }

    private void togglePasswordVisibility() {
        int selectionStart = binding.edtPassword.getSelectionStart();
        int selectionEnd = binding.edtPassword.getSelectionEnd();

        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            binding.edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            binding.btnTogglePassword.setImageResource(R.drawable.ic_admin_visibility_off);
        } else {
            binding.edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            binding.btnTogglePassword.setImageResource(R.drawable.ic_admin_visibility);
        }

        Editable text = binding.edtPassword.getText();
        int length = text != null ? text.length() : 0;
        if (selectionStart >= 0 && selectionEnd >= 0) {
            binding.edtPassword.setSelection(
                    Math.min(selectionStart, length),
                    Math.min(selectionEnd, length));
        } else {
            binding.edtPassword.setSelection(length);
        }
    }
}
