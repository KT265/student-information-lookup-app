package com.example.myapplication.ui.admin_finance;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ItemAdminFeedbackBinding;
import com.example.myapplication.model.FeedbackRequest;

import java.util.ArrayList;
import java.util.List;

public class AdminFeedbackAdapter extends RecyclerView.Adapter<AdminFeedbackAdapter.Holder> {

    public interface Listener {
        void onClick(FeedbackRequest request);
    }

    private final List<FeedbackRequest> items = new ArrayList<>();
    private final Listener listener;

    public AdminFeedbackAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<FeedbackRequest> requests) {
        items.clear();
        items.addAll(requests);
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemAdminFeedbackBinding b;

        Holder(ItemAdminFeedbackBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemAdminFeedbackBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        FeedbackRequest r = items.get(position);
        boolean handled = "DA_XU_LY".equals(r.getStatus());
        String type = "HOC_PHI".equals(r.getRequestType()) ? "Học phí" : "Điểm thi";

        h.b.tvTitle.setText(type + " • " + r.getStudentCode() + " - " + r.getStudentName());
        h.b.tvContent.setText(handled
                ? r.getContent() + "\n\nTrả lời: " + r.getAdminReply()
                : r.getContent());
        h.b.tvStatus.setText(handled ? R.string.status_handled : R.string.status_pending);
        h.b.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(),
                handled ? R.color.status_green_text : R.color.status_amber_text));
        h.b.tvStatus.setBackgroundResource(
                handled ? R.color.status_green_bg : R.color.status_amber_bg);
        h.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}