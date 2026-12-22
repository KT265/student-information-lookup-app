package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityAdminStudentFormBinding;

/**
 * Member 2 (feat/admin-academic): Add/Edit student form UI clone with Intent extra prefill support.
 */
public class AdminStudentFormActivity extends AppCompatActivity {

    public static final String EXTRA_IS_EDIT = "extra_is_edit";
    public static final String EXTRA_STUDENT_CODE = "extra_student_code";
    public static final String EXTRA_FULL_NAME = "extra_full_name";
    public static final String EXTRA_DOB = "extra_dob";
    public static final String EXTRA_GENDER = "extra_gender";
    public static final String EXTRA_CLASS_CODE = "extra_class_code";
    public static final String EXTRA_MAJOR = "extra_major";
    public static final String EXTRA_EMAIL = "extra_email";
    public static final String EXTRA_PHONE = "extra_phone";

    private ActivityAdminStudentFormBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityAdminStudentFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.studentFormRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String[] genders = new String[] {
                getString(R.string.admin_gender_male),
                getString(R.string.admin_gender_female),
                getString(R.string.admin_gender_other)
        };
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genders
        );
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerGender.setAdapter(genderAdapter);

        Intent intent = getIntent();
        boolean isEdit = intent != null && intent.getBooleanExtra(EXTRA_IS_EDIT, false);
        if (isEdit) {
            binding.tvFormTitle.setText(R.string.admin_student_form_title_edit);
            setFieldText(binding.edtStudentCode, intent.getStringExtra(EXTRA_STUDENT_CODE));
            setFieldText(binding.edtFullName, intent.getStringExtra(EXTRA_FULL_NAME));
            setFieldText(binding.edtDob, intent.getStringExtra(EXTRA_DOB));
            setFieldText(binding.edtClassCode, intent.getStringExtra(EXTRA_CLASS_CODE));
            setFieldText(binding.edtMajor, intent.getStringExtra(EXTRA_MAJOR));
            setFieldText(binding.edtEmail, intent.getStringExtra(EXTRA_EMAIL));
            setFieldText(binding.edtPhone, intent.getStringExtra(EXTRA_PHONE));

            String gender = intent.getStringExtra(EXTRA_GENDER);
            if (gender != null) {
                String trimmedGender = gender.trim();
                for (int i = 0; i < genders.length; i++) {
                    if (genders[i].equalsIgnoreCase(trimmedGender)) {
                        binding.spinnerGender.setSelection(i);
                        break;
                    }
                }
            }
        } else {
            binding.tvFormTitle.setText(R.string.admin_student_form_title_add);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCancel.setOnClickListener(v -> finish());
    }

    private void setFieldText(EditText editText, String value) {
        if (value != null) {
            editText.setText(value);
        }
    }
}
