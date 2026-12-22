package com.example.myapplication.ui.client;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.helper.widget.Layer;

import com.example.myapplication.R;
import com.example.myapplication.model.Grade;

import java.util.List;
import java.util.Locale;

public class ClientGradeAdapter extends ArrayAdapter<Grade> {
    public ClientGradeAdapter(@NonNull Context context, @NonNull List<Grade> grades) {
        super(context, 0, grades);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if(convertView == null){
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_client_grade, parent, false);
        }

        Grade grade = getItem(position);
        if(grade != null){
            TextView tvSubjectName = convertView.findViewById(R.id.tv_subject_name);
            TextView tvCredits = convertView.findViewById(R.id.tv_credits);
            TextView tvScore = convertView.findViewById(R.id.tv_score);

            tvSubjectName.setText(grade.getSubjectName());
            tvCredits.setText(String.valueOf(grade.getCredits()));
            tvScore.setText(String.format(Locale.US, "%.2f", grade.getScore())); // Đặt định dạng cho điểm GPA
        }
        return convertView;
    }
}
