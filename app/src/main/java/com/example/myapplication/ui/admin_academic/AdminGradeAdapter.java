package com.example.myapplication.ui.admin_academic;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ItemAdminGradeBinding;
import com.example.myapplication.model.Grade;

import java.util.ArrayList;
import java.util.List;

/**
 * Member 2 (feat/admin-academic): RecyclerView adapter for Admin Grades List.
 */
public class AdminGradeAdapter extends RecyclerView.Adapter<AdminGradeAdapter.GradeViewHolder> {

    public interface OnGradeActionListener {
        void onEditClick(@NonNull Grade grade);

        void onDeleteClick(@NonNull Grade grade);
    }

    private final List<Grade> grades = new ArrayList<>();
    private final OnGradeActionListener listener;

    public AdminGradeAdapter(@NonNull List<Grade> initialGrades,
                             @NonNull OnGradeActionListener listener) {
        this.grades.addAll(initialGrades);
        this.listener = listener;
    }

    public void setGrades(@NonNull List<Grade> newGrades) {
        grades.clear();
        grades.addAll(newGrades);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminGradeBinding binding = ItemAdminGradeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new GradeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GradeViewHolder holder, int position) {
        holder.bind(grades.get(position));
    }

    @Override
    public int getItemCount() {
        return grades.size();
    }

    class GradeViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminGradeBinding binding;

        GradeViewHolder(@NonNull ItemAdminGradeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Grade grade) {
            binding.tvSubjectName.setText(grade.getSubjectName());
            String creditsText = binding.getRoot().getContext().getString(
                    R.string.admin_grade_credits_format,
                    grade.getCredits());
            binding.tvSubjectCredits.setText(creditsText);
            binding.tvGradeScore.setText(ApiErrorUtils.formatScore(grade.getScore()));

            binding.btnEditGrade.setOnClickListener(v -> listener.onEditClick(grade));
            binding.btnDeleteGrade.setOnClickListener(v -> listener.onDeleteClick(grade));
        }
    }
}
