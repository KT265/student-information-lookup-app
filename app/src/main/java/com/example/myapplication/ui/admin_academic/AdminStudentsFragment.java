package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentAdminStudentsBinding;
import com.example.myapplication.model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Member 2 (feat/admin-academic): Admin Students List screen (UI cloning + preview wiring).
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

    private FragmentAdminStudentsBinding binding;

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

        AdminStudentAdapter adapter = new AdminStudentAdapter(
                buildSampleStudents(),
                this::openEditStudentForm);

        binding.rvStudents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStudents.setAdapter(adapter);

        binding.swipeRefreshStudents.setColorSchemeResources(R.color.primary_navy);
        binding.swipeRefreshStudents.setOnRefreshListener(() ->
                binding.swipeRefreshStudents.setRefreshing(false));

        binding.fabAddStudent.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AdminStudentFormActivity.class)));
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

    @NonNull
    private List<Student> buildSampleStudents() {
        List<Student> list = new ArrayList<>();
        list.add(createStudent("SV001", "Nguyễn Văn An", "CNTT01", "15/03/2003", "Nam",
                "Công nghệ thông tin", "an.nv210045@sis.edu.vn", "0912345678"));
        list.add(createStudent("SV002", "Trần Thị Bình", "KT02", "22/07/2003", "Nữ",
                "Kế toán", "binh.tt210082@sis.edu.vn", "0923456789"));
        list.add(createStudent("SV003", "Lê Minh Châu", "QT01", "10/11/2003", "Nữ",
                "Quản trị kinh doanh", "chau.lm210104@sis.edu.vn", "0934567890"));
        list.add(createStudent("SV004", "Phạm Quốc Dũng", "CNTT02", "05/01/2003", "Nam",
                "Công nghệ thông tin", "dung.pq210156@sis.edu.vn", "0945678901"));
        return list;
    }

    @NonNull
    private Student createStudent(String code, String fullName, String classCode, String dob,
                                  String gender, String major, String email, String phone) {
        Student student = new Student();
        student.setStudentCode(code);
        student.setFullName(fullName);
        student.setClassCode(classCode);
        student.setDob(dob);
        student.setGender(gender);
        student.setMajor(major);
        student.setEmail(email);
        student.setPhone(phone);
        return student;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
