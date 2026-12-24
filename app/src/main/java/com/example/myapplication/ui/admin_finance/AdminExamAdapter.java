package com.example.myapplication.ui.admin_finance;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.ExamSchedule;

import java.util.ArrayList;
import java.util.List;

public class AdminExamAdapter extends RecyclerView.Adapter<AdminExamAdapter.Holder> {

    public interface Listener {
        void onClick(ExamSchedule exam);
    }

    private final List<ExamSchedule> items = new ArrayList<>();
    private final Listener listener;

    public AdminExamAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<ExamSchedule> exams) {
        items.clear();
        items.addAll(exams);
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        Holder(TextView view) {
            super(view);
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder((TextView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_exam, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        ExamSchedule e = items.get(position);
        ((TextView) h.itemView).setText(e.getSubjectName() + " - " + e.getClassCode()
                + "\nNgày " + e.getExamDate() + " lúc " + e.getExamTime()
                + "\nPhòng " + e.getRoom());
        h.itemView.setOnClickListener(v -> listener.onClick(e));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}