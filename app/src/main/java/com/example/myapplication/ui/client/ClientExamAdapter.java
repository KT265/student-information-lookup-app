package com.example.myapplication.ui.client;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myapplication.R;
import com.example.myapplication.model.ExamSchedule;

import java.util.List;

public class ClientExamAdapter extends ArrayAdapter<ExamSchedule> {
    public ClientExamAdapter(@NonNull Context context, @NonNull List<ExamSchedule> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_client_exam, parent, false);
        }
        ExamSchedule exam = getItem(position);

        if (exam != null) {
            TextView tvSubjectName = convertView.findViewById(R.id.tv_subject_name);
            TextView tvExamDate = convertView.findViewById(R.id.tv_exam_date);
            TextView tvExamTime = convertView.findViewById(R.id.tv_exam_time);
            TextView tvRoom = convertView.findViewById(R.id.tv_room);

            tvSubjectName.setText(exam.getSubjectName());
            tvExamDate.setText(formatDate(exam.getExamDate()));
            tvExamTime.setText("Giờ thi: " + formatTime(exam.getExamTime()));
            tvRoom.setText("Phòng thi: " + exam.getRoom());
        }
        return convertView;
    }

    // Hàm định dạng ngày
    private String formatDate(String date) {
        if (date == null || date.isEmpty()) {
            return "—";
        }

        if (date.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
            return date.substring(8, 10) + "/"
                    + date.substring(5, 7) + "/"
                    + date.substring(0, 4);
        }
        return date;
    }

    // Hàm định dạng thời gian
    private String formatTime(String time) {
        if (time == null || time.isEmpty()) {
            return "—";
        }
        return time.length() >= 5 ? time.substring(0, 5) : time;
    }
}

