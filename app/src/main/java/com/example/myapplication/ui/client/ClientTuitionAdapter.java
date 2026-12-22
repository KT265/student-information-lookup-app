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
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.TuitionFee;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ClientTuitionAdapter extends ArrayAdapter<TuitionFee> {
    public ClientTuitionAdapter(@NonNull Context context, @NonNull List<TuitionFee> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if(convertView == null){
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_client_tuition, parent, false);
        }

        TuitionFee tuitionFee = getItem(position);

        if(tuitionFee != null){
            TextView tvTitle = convertView.findViewById(R.id.tv_title);
            TextView tvAmount = convertView.findViewById(R.id.tv_amount);
            TextView tvDueDate = convertView.findViewById(R.id.tv_due_date);
            TextView tvFeeStatus = convertView.findViewById(R.id.tv_fee_status);

            MaterialCardView statusBadge = convertView.findViewById(R.id.status_badge);

            // Tên khoản thu
            tvTitle.setText(tuitionFee.getTitle());
            // Số tiền
            tvAmount.setText(formatMoney(tuitionFee.getAmount()));
            // Hạn nộp
            tvDueDate.setText("Hạn nộp: " + formatDate(tuitionFee.getDueDate()));
            // Trạng thái học phí
            String status = tuitionFee.getStatus();

            if ("DA_DONG".equals(status)) {
                tvFeeStatus.setText("Đã đóng");
                tvFeeStatus.setTextColor(Color.parseColor("#15803D"));
                statusBadge.setCardBackgroundColor(Color.parseColor("#DCFCE7"));

            } else if ("QUA_HAN".equals(status)) {
                tvFeeStatus.setText("Quá hạn");
                tvFeeStatus.setTextColor(Color.parseColor("#B91C1C"));
                statusBadge.setCardBackgroundColor(Color.parseColor("#FEE2E2"));

            } else if ("CHUA_DONG".equals(status)) {
                tvFeeStatus.setText("Chưa đóng");
                tvFeeStatus.setTextColor(Color.parseColor("#B45309"));
                statusBadge.setCardBackgroundColor(Color.parseColor("#FEF3C7"));

            } else {
                tvFeeStatus.setText("Chưa xác định");
                tvFeeStatus.setTextColor(Color.parseColor("#444653"));
                statusBadge.setCardBackgroundColor(Color.parseColor("#E7E8EA"));
            }
        }
        return convertView;
    }

    // Định dạng số tiền
    private String formatMoney(long amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format(amount) + " đ";
    }

    // Định dạng ngày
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
