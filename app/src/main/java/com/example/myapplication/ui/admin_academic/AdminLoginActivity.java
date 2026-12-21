package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.databinding.ActivityAdminLoginBinding;

/**
 * Member 2 (feat/admin-academic): Placeholder login screen with temporary button to enter AdminMainActivity.
 */
public class AdminLoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        ActivityAdminLoginBinding binding = ActivityAdminLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.adminLoginRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnBackToClient.setOnClickListener(v -> finish());

        // Temporary navigation shortcut until API login is implemented
        binding.btnLoginAdmin.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMainActivity.class));
            finish();
        });
    }
}
