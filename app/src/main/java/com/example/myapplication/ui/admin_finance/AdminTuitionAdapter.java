package com.example.myapplication.ui.admin_finance;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ItemAdminTuitionBinding;
import com.example.myapplication.model.TuitionFee;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminTuitionAdapter extends RecyclerView.Adapter<AdminTuitionAdapter.Holder> {

    public interface Listener {
        void onReconcile(TuitionFee fee);

        void onDelete(TuitionFee fee);

        void onEdit(TuitionFee fee);
    }

    private final List<TuitionFee> items = new ArrayList<>();
    private final Listener listener;

    public AdminTuitionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<TuitionFee> fees) {
        items.clear();
        items.addAll(fees);
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemAdminTuitionBinding b;

        Holder(ItemAdminTuitionBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemAdminTuitionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        TuitionFee fee = items.get(position);
        String amount = NumberFormat.getInstance(new Locale("vi", "VN")).format(fee.getAmount());

        h.b.tvTitle.setText(fee.getTitle());
        h.b.tvInfo.setText(fee.getStudentCode() + " - " + fee.getStudentName()
                + "\nSố tiền: " + amount + " đ\nHạn nộp: " + fee.getDueDate());

        int text = R.string.status_unpaid;
        int fg = R.color.status_amber_text;
        int bg = R.color.status_amber_bg;
        if ("DA_DONG".equals(fee.getStatus())) {
            text = R.string.status_paid;
            fg = R.color.status_green_text;
            bg = R.color.status_green_bg;
        } else if ("QUA_HAN".equals(fee.getStatus())) {
            text = R.string.status_overdue;
            fg = R.color.status_red_text;
            bg = R.color.status_red_bg;
        }
        h.b.tvStatus.setText(text);
        h.b.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), fg));
        h.b.tvStatus.setBackgroundResource(bg);

        h.b.btnReconcile.setOnClickListener(v -> listener.onReconcile(fee));
        h.b.btnEdit.setOnClickListener(v -> listener.onEdit(fee));
        h.b.btnDelete.setOnClickListener(v -> listener.onDelete(fee));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}