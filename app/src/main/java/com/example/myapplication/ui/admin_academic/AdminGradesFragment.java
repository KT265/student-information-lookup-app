package com.example.myapplication.ui.admin_academic;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.ListPopupWindow;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.databinding.DialogAdminGradeFormBinding;
import com.example.myapplication.databinding.FragmentAdminGradesBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.Grade;
import com.example.myapplication.model.Student;
import com.example.myapplication.model.Subject;
import com.example.myapplication.network.ApiClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 2 (feat/admin-academic): Admin Grades Management wired to students, subjects, and grade CRUD.
 */
public class AdminGradesFragment extends Fragment {

    private FragmentAdminGradesBinding binding;
    private AdminGradeAdapter adapter;

    private final List<Student> studentList = new ArrayList<>();
    private final List<Subject> subjectList = new ArrayList<>();
    @Nullable
    private Student selectedStudent;
    private boolean isLoadingSubjects = false;
    private int gradesRequestSeq = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminGradesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new AdminGradeAdapter(
                Collections.emptyList(),
                new AdminGradeAdapter.OnGradeActionListener() {
                    @Override
                    public void onEditClick(@NonNull Grade grade) {
                        showGradeFormDialog(grade);
                    }

                    @Override
                    public void onDeleteClick(@NonNull Grade grade) {
                        confirmDeleteGrade(grade);
                    }
                });

        binding.rvGrades.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvGrades.setAdapter(adapter);

        binding.tvSelectedStudentInfo.setText("Chưa có sinh viên");
        binding.tvGradeCountBadge.setText(getString(R.string.admin_grades_count_format, 0));

        binding.edtGradeStudentSelector.setFocusable(false);
        binding.edtGradeStudentSelector.setClickable(true);
        binding.edtGradeStudentSelector.setLongClickable(false);
        binding.edtGradeStudentSelector.setKeyListener(null);
        binding.edtGradeStudentSelector.setOnClickListener(v -> onStudentSelectorClicked());

        binding.swipeRefreshGrades.setColorSchemeResources(R.color.primary_navy);
        binding.swipeRefreshGrades.setOnRefreshListener(this::loadStudentsAndGrades);

        binding.fabAddGrade.setOnClickListener(v -> {
            if (selectedStudent == null) {
                Toast.makeText(requireContext(), "Vui lòng chọn sinh viên", Toast.LENGTH_SHORT).show();
                return;
            }
            if (subjectList.isEmpty()) {
                loadSubjectsIfNeeded();
            }
            showGradeFormDialog(null);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStudentsAndGrades();
        loadSubjectsIfNeeded();
    }

    private void loadStudentsAndGrades() {
        if (binding == null) {
            return;
        }
        ApiClient.getAdminAcademicApi().getStudents(null).enqueue(new Callback<ApiResponse<List<Student>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Student>>> call,
                                   @NonNull Response<ApiResponse<List<Student>>> response) {
                if (!isAdded() || binding == null) {
                    return;
                }
                if (response.isSuccessful()) {
                    ApiResponse<List<Student>> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        studentList.clear();
                        studentList.addAll(body.getData());

                        if (studentList.isEmpty()) {
                            selectedStudent = null;
                            binding.edtGradeStudentSelector.setText("");
                            binding.tvSelectedStudentInfo.setText("Chưa có sinh viên");
                            binding.tvGradeCountBadge.setText(getString(R.string.admin_grades_count_format, 0));
                            adapter.setGrades(Collections.emptyList());
                            binding.swipeRefreshGrades.setRefreshing(false);
                            return;
                        }

                        String prevCode = selectedStudent != null ? selectedStudent.getStudentCode() : null;
                        Student matched = null;
                        if (prevCode != null) {
                            for (Student s : studentList) {
                                if (prevCode.equals(s.getStudentCode())) {
                                    matched = s;
                                    break;
                                }
                            }
                        }
                        selectStudent(matched != null ? matched : studentList.get(0));
                    } else {
                        binding.swipeRefreshGrades.setRefreshing(false);
                        Toast.makeText(requireContext(),
                                ApiErrorUtils.extractUnsuccessfulBodyMessage(body), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    binding.swipeRefreshGrades.setRefreshing(false);
                    Toast.makeText(requireContext(),
                            ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Student>>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) {
                    return;
                }
                binding.swipeRefreshGrades.setRefreshing(false);
                Toast.makeText(requireContext(),
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectStudent(@NonNull Student student) {
        selectedStudent = student;
        String code = student.getStudentCode() != null ? student.getStudentCode() : "";
        String fullName = student.getFullName() != null ? student.getFullName() : "";
        String classCode = student.getClassCode() != null ? student.getClassCode() : "";

        binding.edtGradeStudentSelector.setText(code + " - " + fullName);
        binding.tvSelectedStudentInfo.setText(getString(
                R.string.admin_grades_selected_student_format,
                fullName, code, classCode));
        loadGradesForSelectedStudent();
    }

    private void loadGradesForSelectedStudent() {
        if (binding == null) {
            return;
        }
        if (selectedStudent == null || selectedStudent.getStudentCode() == null) {
            binding.swipeRefreshGrades.setRefreshing(false);
            return;
        }
        final int seq = ++gradesRequestSeq;
        final String targetCode = selectedStudent.getStudentCode();

        ApiClient.getAdminAcademicApi().getGrades(targetCode).enqueue(new Callback<ApiResponse<List<Grade>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Grade>>> call,
                                   @NonNull Response<ApiResponse<List<Grade>>> response) {
                if (!isAdded() || binding == null) {
                    return;
                }
                if (seq != gradesRequestSeq) {
                    return;
                }
                binding.swipeRefreshGrades.setRefreshing(false);

                if (response.isSuccessful()) {
                    ApiResponse<List<Grade>> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        List<Grade> grades = body.getData();
                        adapter.setGrades(grades);
                        binding.tvGradeCountBadge.setText(getString(
                                R.string.admin_grades_count_format,
                                grades.size()));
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
            public void onFailure(@NonNull Call<ApiResponse<List<Grade>>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) {
                    return;
                }
                if (seq != gradesRequestSeq) {
                    return;
                }
                binding.swipeRefreshGrades.setRefreshing(false);
                Toast.makeText(requireContext(),
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSubjectsIfNeeded() {
        if (!subjectList.isEmpty() || isLoadingSubjects) {
            return;
        }
        isLoadingSubjects = true;
        ApiClient.getAdminAcademicApi().getSubjects().enqueue(new Callback<ApiResponse<List<Subject>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Subject>>> call,
                                   @NonNull Response<ApiResponse<List<Subject>>> response) {
                isLoadingSubjects = false;
                if (!isAdded() || binding == null) {
                    return;
                }
                if (response.isSuccessful()) {
                    ApiResponse<List<Subject>> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        subjectList.clear();
                        subjectList.addAll(body.getData());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Subject>>> call, @NonNull Throwable t) {
                isLoadingSubjects = false;
            }
        });
    }

    private void onStudentSelectorClicked() {
        if (studentList.isEmpty()) {
            loadStudentsAndGrades();
            Toast.makeText(requireContext(),
                    "Đang tải danh sách sinh viên, vui lòng thử lại", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> labels = new ArrayList<>();
        for (Student s : studentList) {
            String code = s.getStudentCode() != null ? s.getStudentCode() : "";
            String fullName = s.getFullName() != null ? s.getFullName() : "";
            String classCode = s.getClassCode() != null ? s.getClassCode() : "";
            labels.add(code + " - " + fullName + " (" + classCode + ")");
        }

        ListPopupWindow popup = new ListPopupWindow(requireContext());
        popup.setAnchorView(binding.edtGradeStudentSelector);
        popup.setModal(true);
        int width = binding.edtGradeStudentSelector.getWidth();
        popup.setWidth(width > 0 ? width : ViewGroup.LayoutParams.WRAP_CONTENT);
        popup.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, labels));
        popup.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < studentList.size()) {
                selectStudent(studentList.get(position));
            }
            popup.dismiss();
        });
        popup.show();
    }

    private void showGradeFormDialog(@Nullable Grade gradeToEdit) {
        if (selectedStudent == null && gradeToEdit == null) {
            Toast.makeText(requireContext(), "Vui lòng chọn sinh viên", Toast.LENGTH_SHORT).show();
            return;
        }

        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogAdminGradeFormBinding dialogBinding = DialogAdminGradeFormBinding.inflate(
                LayoutInflater.from(requireContext()));
        dialog.setContentView(dialogBinding.getRoot());

        final Subject[] chosenSubject = new Subject[] { null };

        if (gradeToEdit == null) {
            dialogBinding.tvDialogTitle.setText(R.string.admin_grade_dialog_title_add);

            dialogBinding.edtSubjectName.setFocusable(false);
            dialogBinding.edtSubjectName.setClickable(true);
            dialogBinding.edtSubjectName.setLongClickable(false);
            dialogBinding.edtSubjectName.setKeyListener(null);

            dialogBinding.edtCredits.setFocusable(false);
            dialogBinding.edtCredits.setClickable(false);
            dialogBinding.edtCredits.setLongClickable(false);
            dialogBinding.edtCredits.setKeyListener(null);

            dialogBinding.edtSubjectName.setOnClickListener(v -> {
                if (subjectList.isEmpty()) {
                    loadSubjectsIfNeeded();
                    Toast.makeText(requireContext(),
                            "Đang tải danh sách môn học, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                    return;
                }
                List<String> labels = new ArrayList<>();
                for (Subject sub : subjectList) {
                    String name = sub.getSubjectName() != null ? sub.getSubjectName() : "";
                    labels.add(name + " (" + sub.getCredits() + " tín chỉ)");
                }
                ListPopupWindow popup = new ListPopupWindow(requireContext());
                popup.setAnchorView(dialogBinding.edtSubjectName);
                popup.setModal(true);
                int width = dialogBinding.edtSubjectName.getWidth();
                popup.setWidth(width > 0 ? width : ViewGroup.LayoutParams.WRAP_CONTENT);
                popup.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, labels));
                popup.setOnItemClickListener((parent, view1, position, id) -> {
                    if (position >= 0 && position < subjectList.size()) {
                        Subject picked = subjectList.get(position);
                        chosenSubject[0] = picked;
                        dialogBinding.edtSubjectName.setError(null);
                        dialogBinding.edtSubjectName.setText(picked.getSubjectName());
                        dialogBinding.edtCredits.setText(String.valueOf(picked.getCredits()));
                    }
                    popup.dismiss();
                });
                popup.show();
            });
        } else {
            dialogBinding.tvDialogTitle.setText(R.string.admin_grade_dialog_title_edit);
            dialogBinding.edtSubjectName.setText(gradeToEdit.getSubjectName());
            dialogBinding.edtSubjectName.setEnabled(false);
            dialogBinding.edtSubjectName.setFocusable(false);
            dialogBinding.edtSubjectName.setAlpha(0.7f);

            dialogBinding.edtCredits.setText(String.valueOf(gradeToEdit.getCredits()));
            dialogBinding.edtCredits.setEnabled(false);
            dialogBinding.edtCredits.setFocusable(false);
            dialogBinding.edtCredits.setAlpha(0.7f);

            dialogBinding.edtScore.setText(ApiErrorUtils.formatScore(gradeToEdit.getScore()));
        }

        dialogBinding.btnDialogClose.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnDialogCancel.setOnClickListener(v -> dialog.dismiss());

        dialogBinding.btnDialogSave.setOnClickListener(v -> {
            dialogBinding.edtSubjectName.setError(null);
            dialogBinding.edtScore.setError(null);

            if (gradeToEdit == null && chosenSubject[0] == null) {
                dialogBinding.edtSubjectName.setError("Vui lòng chọn môn học");
                Toast.makeText(requireContext(), "Vui lòng chọn môn học", Toast.LENGTH_SHORT).show();
                return;
            }

            String rawScore = dialogBinding.edtScore.getText() != null
                    ? dialogBinding.edtScore.getText().toString().trim().replace(',', '.')
                    : "";
            if (rawScore.isEmpty()) {
                dialogBinding.edtScore.setError("Vui lòng nhập điểm số");
                Toast.makeText(requireContext(), "Điểm số phải là số từ 0 đến 10", Toast.LENGTH_SHORT).show();
                return;
            }

            double score;
            try {
                score = Double.parseDouble(rawScore);
            } catch (NumberFormatException e) {
                dialogBinding.edtScore.setError("Điểm số không hợp lệ");
                Toast.makeText(requireContext(), "Điểm số phải là số từ 0 đến 10", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Double.isNaN(score) || Double.isInfinite(score) || score < 0.0 || score > 10.0) {
                dialogBinding.edtScore.setError("Điểm số phải từ 0 đến 10");
                Toast.makeText(requireContext(), "Điểm số phải là số từ 0 đến 10", Toast.LENGTH_SHORT).show();
                return;
            }

            dialogBinding.btnDialogSave.setEnabled(false);

            if (gradeToEdit == null) {
                Map<String, Object> body = new HashMap<>();
                body.put("student_code", selectedStudent.getStudentCode());
                body.put("subject_id", chosenSubject[0].getSubjectId());
                body.put("score", score);

                ApiClient.getAdminAcademicApi().createGrade(body).enqueue(new Callback<ApiResponse<Grade>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Grade>> call,
                                           @NonNull Response<ApiResponse<Grade>> response) {
                        if (!isAdded() || binding == null || !dialog.isShowing()) {
                            return;
                        }
                        if (response.isSuccessful()) {
                            ApiResponse<Grade> resBody = response.body();
                            if (resBody != null && resBody.isSuccess() && resBody.getData() != null) {
                                String msg = resBody.getMessage() != null && !resBody.getMessage().trim().isEmpty()
                                        ? resBody.getMessage()
                                        : "Thêm điểm thành công";
                                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadGradesForSelectedStudent();
                            } else {
                                dialogBinding.btnDialogSave.setEnabled(true);
                                Toast.makeText(requireContext(),
                                        ApiErrorUtils.extractUnsuccessfulBodyMessage(resBody), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            dialogBinding.btnDialogSave.setEnabled(true);
                            Toast.makeText(requireContext(),
                                    ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Grade>> call, @NonNull Throwable t) {
                        if (!isAdded() || binding == null || !dialog.isShowing()) {
                            return;
                        }
                        dialogBinding.btnDialogSave.setEnabled(true);
                        Toast.makeText(requireContext(),
                                ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Map<String, Object> body = new HashMap<>();
                body.put("score", score);

                ApiClient.getAdminAcademicApi().updateGrade(gradeToEdit.getGradeId(), body)
                        .enqueue(new Callback<ApiResponse<Grade>>() {
                            @Override
                            public void onResponse(@NonNull Call<ApiResponse<Grade>> call,
                                                   @NonNull Response<ApiResponse<Grade>> response) {
                                if (!isAdded() || binding == null || !dialog.isShowing()) {
                                    return;
                                }
                                if (response.isSuccessful()) {
                                    ApiResponse<Grade> resBody = response.body();
                                    if (resBody != null && resBody.isSuccess() && resBody.getData() != null) {
                                        String msg = resBody.getMessage() != null && !resBody.getMessage().trim().isEmpty()
                                                ? resBody.getMessage()
                                                : "Cập nhật điểm thành công";
                                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                        loadGradesForSelectedStudent();
                                    } else {
                                        dialogBinding.btnDialogSave.setEnabled(true);
                                        Toast.makeText(requireContext(),
                                                ApiErrorUtils.extractUnsuccessfulBodyMessage(resBody), Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    dialogBinding.btnDialogSave.setEnabled(true);
                                    Toast.makeText(requireContext(),
                                            ApiErrorUtils.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(@NonNull Call<ApiResponse<Grade>> call, @NonNull Throwable t) {
                                if (!isAdded() || binding == null || !dialog.isShowing()) {
                                    return;
                                }
                                dialogBinding.btnDialogSave.setEnabled(true);
                                Toast.makeText(requireContext(),
                                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialog.show();
    }

    private void confirmDeleteGrade(@NonNull Grade grade) {
        String subjectName = grade.getSubjectName() != null ? grade.getSubjectName() : "";
        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận xóa điểm")
                .setMessage("Bạn có chắc muốn xóa điểm môn \"" + subjectName + "\"?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteGrade(grade))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteGrade(@NonNull Grade grade) {
        ApiClient.getAdminAcademicApi().deleteGrade(grade.getGradeId())
                .enqueue(new Callback<ApiResponse<Object>>() {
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
                                        : "Xóa điểm thành công";
                                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                                loadGradesForSelectedStudent();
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
        super.onDestroyView();
        binding = null;
    }
}
