package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentAdminStudentsBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.Student;
import com.example.myapplication.network.ApiClient;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 2 (feat/admin-academic): Admin Students List wired to Retrofit CRUD & search.
 */
public class AdminStudentsFragment extends Fragment {

    public static final String EXTRA_IS_EDIT = "extra_is_edit";
    public static final String EXTRA_STUDENT_CODE = "extra_student_code";
    public static final String EXTRA_FULL_NAME = "extra_full_name";
    public static final String EXTRA_DOB = "extra_dob";
    public static final String EXTRA_GENDER = "extra_gender";
    public static final String EXTRA_CLASS_CODE = "extra_class_code";
    public static final String EXTRA_MAJOR = "extra_major";
    public static final String EXTRA_EMAIL = "extra_email";
    public static final String EXTRA_PHONE = "extra_phone";

    private static final long SEARCH_DEBOUNCE_MS = 300L;

    private FragmentAdminStudentsBinding binding;
    private AdminStudentAdapter adapter;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    @Nullable
    private Runnable searchRunnable;
    private String currentQuery = "";
    private int requestSeq = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminStudentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new AdminStudentAdapter(
                Collections.emptyList(),
                new AdminStudentAdapter.OnStudentActionListener() {
                    @Override
                    public void onEditClick(@NonNull Student student) {
                        openEditStudentForm(student);
                    }

                    @Override
                    public void onDeleteClick(@NonNull Student student) {
                        confirmDeleteStudent(student);
                    }
                });

        binding.rvStudents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStudents.setAdapter(adapter);

        binding.swipeRefreshStudents.setColorSchemeResources(R.color.primary_navy);
        binding.swipeRefreshStudents.setOnRefreshListener(() -> {
            cancelPendingSearch();
            currentQuery = getSearchInputText();
            loadStudents(currentQuery);
        });

        binding.fabAddStudent.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AdminStudentFormActivity.class)));

        binding.edtSearchStudent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (binding == null) {
                    return;
                }
                cancelPendingSearch();
                String nextQuery = s != null ? s.toString().trim() : "";
                if (nextQuery.equals(currentQuery)) {
                    return;
                }
                searchRunnable = () -> {
                    if (!isAdded() || binding == null) {
                        return;
                    }
                    currentQuery = nextQuery;
                    loadStudents(currentQuery);
                };
                searchHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
            }
        });

        binding.edtSearchStudent.setOnEditorActionListener((v, actionId, event) -> {
            boolean isEnter = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || isEnter) {
                cancelPendingSearch();
                currentQuery = getSearchInputText();
                loadStudents(currentQuery);
                return true;
            }
            return false;
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        cancelPendingSearch();
        currentQuery = getSearchInputText();
        loadStudents(currentQuery);
    }

    private String getSearchInputText() {
        if (binding == null || binding.edtSearchStudent.getText() == null) {
            return "";
        }
        return binding.edtSearchStudent.getText().toString().trim();
    }

    private void cancelPendingSearch() {
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
            searchRunnable = null;
        }
    }

    private void loadStudents(@Nullable String keyword) {
        if (binding == null) {
            return;
        }
        final int seq = ++requestSeq;
        String queryParam = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        ApiClient.getAdminAcademicApi().getStudents(queryParam).enqueue(new Callback<ApiResponse<List<Student>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Student>>> call,
                                   @NonNull Response<ApiResponse<List<Student>>> response) {
                if (!isAdded() || binding == null) {
                    return;
                }
                if (seq != requestSeq) {
                    return;
                }
                binding.swipeRefreshStudents.setRefreshing(false);

                if (response.isSuccessful()) {
                    ApiResponse<List<Student>> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        adapter.setStudents(body.getData());
                    } else {
                        String msg = ApiErrorUtils.extractUnsuccessfulBodyMessage(body);
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(),
                            ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Student>>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) {
                    return;
                }
                if (seq != requestSeq) {
                    return;
                }
                binding.swipeRefreshStudents.setRefreshing(false);
                Toast.makeText(requireContext(),
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openEditStudentForm(@NonNull Student student) {
        Intent intent = new Intent(requireContext(), AdminStudentFormActivity.class);
        intent.putExtra(EXTRA_IS_EDIT, true);
        intent.putExtra(EXTRA_STUDENT_CODE, student.getStudentCode());
        intent.putExtra(EXTRA_FULL_NAME, student.getFullName());
        intent.putExtra(EXTRA_DOB, student.getDob());
        intent.putExtra(EXTRA_GENDER, student.getGender());
        intent.putExtra(EXTRA_CLASS_CODE, student.getClassCode());
        intent.putExtra(EXTRA_MAJOR, student.getMajor());
        intent.putExtra(EXTRA_EMAIL, student.getEmail());
        intent.putExtra(EXTRA_PHONE, student.getPhone());
        startActivity(intent);
    }

    private void confirmDeleteStudent(@NonNull Student student) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa sinh viên này? Điểm, học phí và yêu cầu tra soát liên quan cũng sẽ bị xóa.")
                .setPositiveButton("Xóa", (dialog, which) -> deleteStudent(student))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteStudent(@NonNull Student student) {
        String studentCode = student.getStudentCode();
        if (studentCode == null || studentCode.trim().isEmpty()) {
            return;
        }
        ApiClient.getAdminAcademicApi().deleteStudent(studentCode).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                if (!isAdded() || binding == null) {
                    return;
                }
                if (response.isSuccessful()) {
                    ApiResponse<Object> body = response.body();
                    if (body != null && body.isSuccess()) {
                        String msg = body.getMessage() != null && !body.getMessage().trim().isEmpty()
                                ? body.getMessage()
                                : "Xóa sinh viên thành công";
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                        loadStudents(currentQuery);
                    } else {
                        Toast.makeText(requireContext(),
                                ApiErrorUtils.extractUnsuccessfulBodyMessage(body), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(),
                            ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) {
                    return;
                }
                Toast.makeText(requireContext(),
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        cancelPendingSearch();
        super.onDestroyView();
        binding = null;
    }
}
