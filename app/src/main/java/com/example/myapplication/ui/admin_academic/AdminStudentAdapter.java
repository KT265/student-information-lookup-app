package com.example.myapplication.ui.admin_academic;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ItemAdminStudentBinding;
import com.example.myapplication.model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Member 2 (feat/admin-academic): RecyclerView adapter for Admin Students List.
 */
public class AdminStudentAdapter extends RecyclerView.Adapter<AdminStudentAdapter.StudentViewHolder> {

    public interface OnStudentActionListener {
        void onEditClick(@NonNull Student student);

        void onDeleteClick(@NonNull Student student);
    }

    private final List<Student> students = new ArrayList<>();
    private final OnStudentActionListener listener;

    public AdminStudentAdapter(@NonNull List<Student> initialStudents,
                               @NonNull OnStudentActionListener listener) {
        this.students.addAll(initialStudents);
        this.listener = listener;
    }

    public void setStudents(@NonNull List<Student> newStudents) {
        students.clear();
        students.addAll(newStudents);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminStudentBinding binding = ItemAdminStudentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        holder.bind(students.get(position));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    class StudentViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminStudentBinding binding;

        StudentViewHolder(@NonNull ItemAdminStudentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Student student) {
            binding.tvStudentName.setText(student.getFullName());
            String meta = binding.getRoot().getContext().getString(
                    R.string.admin_student_meta_format,
                    student.getStudentCode(),
                    student.getClassCode());
            binding.tvStudentMeta.setText(meta);

            binding.btnEditStudent.setOnClickListener(v -> listener.onEditClick(student));
            binding.btnDeleteStudent.setOnClickListener(v -> listener.onDeleteClick(student));
        }
    }
}
