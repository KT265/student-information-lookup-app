package com.example.myapplication.ui.client;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityClientMainBinding;
import com.example.myapplication.ui.admin_academic.AdminLoginActivity;

public class ClientMainActivity extends AppCompatActivity {

    private ActivityClientMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityClientMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.clientRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnOpenAdmin.setOnClickListener(v ->
                startActivity(new Intent(this, AdminLoginActivity.class)));

        binding.clientBottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_client_students) {
                replaceFragment(new ClientStudentsFragment(), getString(R.string.tab_students));
                return true;
            } else if (id == R.id.nav_client_grades) {
                replaceFragment(new ClientGradesFragment(), getString(R.string.tab_grades));
                return true;
            } else if (id == R.id.nav_client_tuition) {
                replaceFragment(new ClientTuitionFragment(), getString(R.string.tab_tuition));
                return true;
            } else if (id == R.id.nav_client_exams) {
                replaceFragment(new ClientExamsFragment(), getString(R.string.tab_exams));
                return true;
            } else if (id == R.id.nav_client_feedback) {
                replaceFragment(new ClientFeedbackFragment(), getString(R.string.tab_feedback));
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            binding.clientBottomNav.setSelectedItemId(R.id.nav_client_students);
        }
    }

    private void replaceFragment(Fragment fragment, String title) {
        binding.tvClientTitle.setText(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.client_fragment_container, fragment)
                .commit();
    }
}
