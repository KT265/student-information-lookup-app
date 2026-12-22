package com.example.myapplication.ui.admin_academic;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.databinding.DialogAdminGradeFormBinding;
import com.example.myapplication.databinding.FragmentAdminGradesBinding;
import com.example.myapplication.model.Grade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Member 2 (feat/admin-academic): Admin Grades Management screen & modal dialog (UI cloning + preview wiring).
 */
public class AdminGradesFragment extends Fragment {

    private FragmentAdminGradesBinding binding;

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

        List<Grade> sampleGrades = buildSampleGrades();
        binding.tvSelectedStudentInfo.setText(getString(
                R.string.admin_grades_selected_student_format,
                "Nguyễn Văn An", "SV001", "CNTT01"));
        binding.tvGradeCountBadge.setText(getString(
                R.string.admin_grades_count_format,
                sampleGrades.size()));

        AdminGradeAdapter adapter = new AdminGradeAdapter(
                sampleGrades,
                this::showGradeFormDialog);

        binding.rvGrades.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvGrades.setAdapter(adapter);

        binding.swipeRefreshGrades.setColorSchemeResources(R.color.primary_navy);
        binding.swipeRefreshGrades.setOnRefreshListener(() ->
                binding.swipeRefreshGrades.setRefreshing(false));

        binding.fabAddGrade.setOnClickListener(v -> showGradeFormDialog(null));
    }

    private void showGradeFormDialog(@Nullable Grade gradeToEdit) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogAdminGradeFormBinding dialogBinding = DialogAdminGradeFormBinding.inflate(
                LayoutInflater.from(requireContext()));
        dialog.setContentView(dialogBinding.getRoot());

        if (gradeToEdit == null) {
            dialogBinding.tvDialogTitle.setText(R.string.admin_grade_dialog_title_add);
        } else {
            dialogBinding.tvDialogTitle.setText(R.string.admin_grade_dialog_title_edit);
            dialogBinding.edtSubjectName.setText(gradeToEdit.getSubjectName());
            dialogBinding.edtCredits.setText(String.valueOf(gradeToEdit.getCredits()));
            dialogBinding.edtScore.setText(String.format(Locale.US, "%.1f", gradeToEdit.getScore()));
        }

        dialogBinding.btnDialogClose.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnDialogCancel.setOnClickListener(v -> dialog.dismiss());

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialog.show();
    }

    @NonNull
    private List<Grade> buildSampleGrades() {
        List<Grade> list = new ArrayList<>();
        list.add(createGrade(1, "Lập trình Android", 3, 8.5));
        list.add(createGrade(2, "Cơ sở dữ liệu MySQL", 3, 7.8));
        list.add(createGrade(3, "Mạng máy tính", 3, 8.2));
        list.add(createGrade(4, "Kỹ thuật phần mềm", 4, 9.0));
        return list;
    }

    @NonNull
    private Grade createGrade(int gradeId, String subjectName, int credits, double score) {
        Grade grade = new Grade();
        grade.setGradeId(gradeId);
        grade.setStudentCode("SV001");
        grade.setStudentName("Nguyễn Văn An");
        grade.setSubjectId(gradeId);
        grade.setSubjectName(subjectName);
        grade.setCredits(credits);
        grade.setScore(score);
        return grade;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
