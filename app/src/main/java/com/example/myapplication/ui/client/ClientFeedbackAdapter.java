package com.example.myapplication.ui.client;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myapplication.R;
import com.example.myapplication.model.FeedbackRequest;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class ClientFeedbackAdapter extends ArrayAdapter<FeedbackRequest> {
    public ClientFeedbackAdapter(@NonNull Context context, @NonNull List<FeedbackRequest> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if(convertView == null){
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_client_feedback, parent, false);
        }
        FeedbackRequest feedback = getItem(position);

        if (feedback != null) {

            TextView tvType = convertView.findViewById(R.id.tv_type);
            TextView tvDate = convertView.findViewById(R.id.tv_date);
            TextView tvContent = convertView.findViewById(R.id.tv_content);
            TextView tvReply = convertView.findViewById(R.id.tv_reply);

            TextView tvStatus = convertView.findViewById(R.id.tv_feedback_status);

            MaterialCardView statusBadge = convertView.findViewById(R.id.status_badge);

            // Loại phản hồi
            if ("HOC_PHI".equals(feedback.getRequestType())) {
                tvType.setText("Học phí");
            } else {
                tvType.setText("Điểm thi");
            }

            tvDate.setText(formatDate(feedback.getCreatedAt()));
            tvContent.setText(feedback.getContent());

            // Trạng thái
            if ("DA_XU_LY".equals(feedback.getStatus())) {
                tvStatus.setText("Đã xử lý");
                tvStatus.setTextColor(Color.parseColor("#15803D"));
                statusBadge.setCardBackgroundColor(Color.parseColor("#DCFCE7"));

            } else {
                tvStatus.setText("Chờ xử lý");
                tvStatus.setTextColor(Color.parseColor("#B45309"));
                statusBadge.setCardBackgroundColor(Color.parseColor("#FEF3C7"));
            }

            // Nội dung Admin trả lời
            String reply = feedback.getAdminReply();

            if (reply == null || reply.trim().isEmpty()) {
                tvReply.setVisibility(View.GONE);

            } else {
                tvReply.setText("Phản hồi Admin: " + reply);
                tvReply.setVisibility(View.VISIBLE);
            }
        }
        return convertView;
    }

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
}
