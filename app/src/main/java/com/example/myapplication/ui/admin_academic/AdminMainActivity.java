package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityAdminMainBinding;
import com.example.myapplication.ui.admin_finance.AdminExamsFragment;
import com.example.myapplication.ui.admin_finance.AdminFeedbackFragment;
import com.example.myapplication.ui.admin_finance.AdminTuitionFragment;
import com.example.myapplication.ui.client.ClientMainActivity;

/**
 * Member 2 (feat/admin-academic): Admin shell hosting 5 tabs across admin_academic & admin_finance.
 */
public class AdminMainActivity extends AppCompatActivity {

    private ActivityAdminMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.adminMainRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnLogout.setOnClickListener(v -> {
            AdminSession.clearSession(this);
            Intent intent = new Intent(this, ClientMainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        binding.adminBottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_students) {
                replaceFragment(new AdminStudentsFragment(), "Admin • " + getString(R.string.tab_students));
                return true;
            } else if (id == R.id.nav_admin_grades) {
                replaceFragment(new AdminGradesFragment(), "Admin • " + getString(R.string.tab_grades));
                return true;
            } else if (id == R.id.nav_admin_tuition) {
                replaceFragment(new AdminTuitionFragment(), "Admin • " + getString(R.string.tab_tuition));
                return true;
            } else if (id == R.id.nav_admin_feedback) {
                replaceFragment(new AdminFeedbackFragment(), "Admin • " + getString(R.string.tab_reconcile));
                return true;
            } else if (id == R.id.nav_admin_exams) {
                replaceFragment(new AdminExamsFragment(), "Admin • " + getString(R.string.tab_exams));
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            binding.adminBottomNav.setSelectedItemId(R.id.nav_admin_students);
        }
    }

    private void replaceFragment(Fragment fragment, String title) {
        binding.tvAdminTitle.setText(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.admin_fragment_container, fragment)
                .commit();
    }
}
