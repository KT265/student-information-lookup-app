package com.example.myapplication.ui.admin_academic;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.ListPopupWindow;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityAdminStudentFormBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.ClassInfo;
import com.example.myapplication.model.Student;
import com.example.myapplication.network.ApiClient;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 2 (feat/admin-academic): Add/Edit student form wired to classes dropdown, DatePickerDialog,
 * and POST/PUT /api/admin/students.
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
    private final List<ClassInfo> classList = new ArrayList<>();
    private boolean isEdit = false;
    private boolean isLoadingClasses = false;
    private String editingStudentCode = "";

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

        configureReadOnlyPickers();

        Intent intent = getIntent();
        isEdit = intent != null && intent.getBooleanExtra(EXTRA_IS_EDIT, false);
        if (isEdit) {
            binding.tvFormTitle.setText(R.string.admin_student_form_title_edit);
            editingStudentCode = intent.getStringExtra(EXTRA_STUDENT_CODE);
            if (editingStudentCode == null) {
                editingStudentCode = "";
            }
            setFieldText(binding.edtStudentCode, editingStudentCode);
            binding.edtStudentCode.setEnabled(false);
            binding.edtStudentCode.setFocusable(false);
            binding.edtStudentCode.setAlpha(0.6f);

            setFieldText(binding.edtFullName, intent.getStringExtra(EXTRA_FULL_NAME));
            setFieldText(binding.edtDob, formatDobForDisplay(intent.getStringExtra(EXTRA_DOB)));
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
        binding.btnSaveStudent.setOnClickListener(v -> submitForm());

        loadClasses();
    }

    private void configureReadOnlyPickers() {
        binding.edtDob.setFocusable(false);
        binding.edtDob.setClickable(true);
        binding.edtDob.setLongClickable(false);
        binding.edtDob.setKeyListener(null);
        binding.edtDob.setOnClickListener(v -> showDobPicker());

        binding.edtClassCode.setFocusable(false);
        binding.edtClassCode.setClickable(true);
        binding.edtClassCode.setLongClickable(false);
        binding.edtClassCode.setKeyListener(null);
        binding.edtClassCode.setOnClickListener(v -> onClassFieldClicked());

        binding.edtMajor.setFocusable(false);
        binding.edtMajor.setClickable(false);
        binding.edtMajor.setLongClickable(false);
        binding.edtMajor.setKeyListener(null);
    }

    private void loadClasses() {
        if (isLoadingClasses) {
            return;
        }
        isLoadingClasses = true;
        ApiClient.getAdminAcademicApi().getClasses().enqueue(new Callback<ApiResponse<List<ClassInfo>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<ClassInfo>>> call,
                                   @NonNull Response<ApiResponse<List<ClassInfo>>> response) {
                isLoadingClasses = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (response.isSuccessful()) {
                    ApiResponse<List<ClassInfo>> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        classList.clear();
                        classList.addAll(body.getData());
                        syncMajorFromCurrentClass();
                    } else {
                        Toast.makeText(AdminStudentFormActivity.this,
                                ApiErrorUtils.extractUnsuccessfulBodyMessage(body), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AdminStudentFormActivity.this,
                            ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<ClassInfo>>> call, @NonNull Throwable t) {
                isLoadingClasses = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(AdminStudentFormActivity.this,
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void syncMajorFromCurrentClass() {
        String currentClassCode = getTrimmedText(binding.edtClassCode);
        if (currentClassCode.isEmpty()) {
            return;
        }
        for (ClassInfo info : classList) {
            if (info.getClassCode() != null && info.getClassCode().equalsIgnoreCase(currentClassCode)) {
                binding.edtClassCode.setText(info.getClassCode());
                binding.edtMajor.setText(info.getMajor() != null ? info.getMajor() : "");
                break;
            }
        }
    }

    private void onClassFieldClicked() {
        if (classList.isEmpty()) {
            loadClasses();
            Toast.makeText(this, "Đang tải danh sách lớp, vui lòng thử lại", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> labels = new ArrayList<>();
        for (ClassInfo info : classList) {
            String code = info.getClassCode() != null ? info.getClassCode() : "";
            String major = info.getMajor() != null ? info.getMajor() : "";
            labels.add(code + " - " + major);
        }

        ListPopupWindow popup = new ListPopupWindow(this);
        popup.setAnchorView(binding.edtClassCode);
        popup.setModal(true);
        int width = binding.edtClassCode.getWidth();
        popup.setWidth(width > 0 ? width : ViewGroup.LayoutParams.WRAP_CONTENT);
        popup.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        popup.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < classList.size()) {
                ClassInfo selected = classList.get(position);
                binding.edtClassCode.setError(null);
                binding.edtClassCode.setText(selected.getClassCode());
                binding.edtMajor.setText(selected.getMajor() != null ? selected.getMajor() : "");
            }
            popup.dismiss();
        });
        popup.show();
    }

    private void showDobPicker() {
        Calendar cal = Calendar.getInstance();
        String existingDisplay = getTrimmedText(binding.edtDob);
        if (!existingDisplay.isEmpty()) {
            Date parsed = parseDateStrict(existingDisplay, "dd/MM/yyyy");
            if (parsed == null) {
                parsed = parseDateStrict(existingDisplay, "yyyy-MM-dd");
            }
            if (parsed != null) {
                cal.setTime(parsed);
            } else {
                cal.set(2004, Calendar.JANUARY, 1);
            }
        } else {
            cal.set(2004, Calendar.JANUARY, 1);
        }

        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    binding.edtDob.setError(null);
                    binding.edtDob.setText(formatted);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        picker.setButton(DialogInterface.BUTTON_NEUTRAL, "Xóa ngày sinh",
                (dialog, which) -> binding.edtDob.setText(""));
        picker.show();
    }

    private void submitForm() {
        binding.edtStudentCode.setError(null);
        binding.edtFullName.setError(null);
        binding.edtClassCode.setError(null);
        binding.edtDob.setError(null);

        String studentCode = isEdit ? editingStudentCode.trim() : getTrimmedText(binding.edtStudentCode);
        String fullName = getTrimmedText(binding.edtFullName);
        String classCode = getTrimmedText(binding.edtClassCode);
        String dobInput = getTrimmedText(binding.edtDob);
        String email = getTrimmedText(binding.edtEmail);
        String phone = getTrimmedText(binding.edtPhone);

        if (studentCode.isEmpty()) {
            binding.edtStudentCode.setError("Vui lòng nhập mã sinh viên");
            binding.edtStudentCode.requestFocus();
            Toast.makeText(this, "Vui lòng nhập đầy đủ mã sinh viên, họ tên và mã lớp", Toast.LENGTH_SHORT).show();
            return;
        }
        if (fullName.isEmpty()) {
            binding.edtFullName.setError("Vui lòng nhập họ và tên");
            binding.edtFullName.requestFocus();
            Toast.makeText(this, "Vui lòng nhập đầy đủ mã sinh viên, họ tên và mã lớp", Toast.LENGTH_SHORT).show();
            return;
        }
        if (classCode.isEmpty()) {
            binding.edtClassCode.setError("Vui lòng chọn lớp");
            Toast.makeText(this, "Vui lòng nhập đầy đủ mã sinh viên, họ tên và mã lớp", Toast.LENGTH_SHORT).show();
            return;
        }

        String apiDob = null;
        if (!dobInput.isEmpty()) {
            apiDob = formatDobForApi(dobInput);
            if (apiDob == null) {
                binding.edtDob.setError("Ngày sinh không hợp lệ (DD/MM/YYYY)");
                Toast.makeText(this, "Ngày sinh không hợp lệ (DD/MM/YYYY)", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Object selectedGender = binding.spinnerGender.getSelectedItem();
        String gender = selectedGender != null ? selectedGender.toString() : getString(R.string.admin_gender_male);

        Student payload = new Student();
        payload.setStudentCode(studentCode);
        payload.setFullName(fullName);
        payload.setDob(apiDob);
        payload.setGender(gender);
        payload.setClassCode(classCode);
        payload.setEmail(email.isEmpty() ? null : email);
        payload.setPhone(phone.isEmpty() ? null : phone);

        binding.btnSaveStudent.setEnabled(false);

        Call<ApiResponse<Student>> call = isEdit
                ? ApiClient.getAdminAcademicApi().updateStudent(studentCode, payload)
                : ApiClient.getAdminAcademicApi().createStudent(payload);

        call.enqueue(new Callback<ApiResponse<Student>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Student>> call,
                                   @NonNull Response<ApiResponse<Student>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (response.isSuccessful()) {
                    ApiResponse<Student> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        String fallbackMsg = isEdit ? "Cập nhật sinh viên thành công" : "Thêm sinh viên thành công";
                        String msg = body.getMessage() != null && !body.getMessage().trim().isEmpty()
                                ? body.getMessage()
                                : fallbackMsg;
                        Toast.makeText(AdminStudentFormActivity.this, msg, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        binding.btnSaveStudent.setEnabled(true);
                        Toast.makeText(AdminStudentFormActivity.this,
                                ApiErrorUtils.extractUnsuccessfulBodyMessage(body), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    binding.btnSaveStudent.setEnabled(true);
                    Toast.makeText(AdminStudentFormActivity.this,
                            ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Student>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.btnSaveStudent.setEnabled(true);
                Toast.makeText(AdminStudentFormActivity.this,
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @NonNull
    private String getTrimmedText(@NonNull EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setFieldText(EditText editText, String value) {
        if (value != null) {
            editText.setText(value);
        }
    }

    @NonNull
    private String formatDobForDisplay(@Nullable String rawDob) {
        if (rawDob == null || rawDob.trim().isEmpty()) {
            return "";
        }
        String trimmed = rawDob.trim();
        Date fromApi = parseDateStrict(trimmed, "yyyy-MM-dd");
        if (fromApi != null) {
            SimpleDateFormat displayFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            return displayFmt.format(fromApi);
        }
        Date alreadyDisplay = parseDateStrict(trimmed, "dd/MM/yyyy");
        if (alreadyDisplay != null) {
            SimpleDateFormat displayFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            return displayFmt.format(alreadyDisplay);
        }
        return "";
    }

    @Nullable
    private String formatDobForApi(@NonNull String displayDob) {
        Date parsed = parseDateStrict(displayDob, "dd/MM/yyyy");
        if (parsed == null) {
            parsed = parseDateStrict(displayDob, "yyyy-MM-dd");
        }
        if (parsed == null) {
            return null;
        }
        SimpleDateFormat apiFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return apiFmt.format(parsed);
    }

    @Nullable
    private Date parseDateStrict(@NonNull String input, @NonNull String pattern) {
        SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.US);
        fmt.setLenient(false);
        try {
            return fmt.parse(input.trim());
        } catch (ParseException e) {
            return null;
        }
    }
}
