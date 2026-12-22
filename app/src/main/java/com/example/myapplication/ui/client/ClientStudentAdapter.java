package com.example.myapplication.ui.client;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myapplication.R;
import com.example.myapplication.model.Student;

import java.util.List;

public class ClientStudentAdapter extends ArrayAdapter<Student> {
    public ClientStudentAdapter(@NonNull Context context, @NonNull List<Student> students) {
        super(context, 0, students);
    }

    @SuppressLint("SetTextI18n")
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_client_student, parent, false);
        }

        Student student = getItem(position);
        if (student != null) {
            TextView tvTitle = convertView.findViewById(R.id.tv_title);
            TextView tvSubtitle = convertView.findViewById(R.id.tv_subtitle);
            TextView tvAvatar = convertView.findViewById(R.id.tv_avatar);

            String name = student.getFullName() != null ? student.getFullName().trim() : "";
            tvTitle.setText(name);
            tvSubtitle.setText(student.getStudentCode() + " · " + student.getClassCode() + " · " + student.getMajor());
            tvAvatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        }

        return convertView;
    }
}
