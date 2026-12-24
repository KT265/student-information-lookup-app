package com.example.myapplication.ui.admin_finance;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentAdminFeedbackBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.FeedbackRequest;
import com.example.myapplication.network.ApiClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminFeedbackFragment extends Fragment {

    // TODO: lấy admin_id từ màn đăng nhập của Thành viên 2
    private static final int ADMIN_ID = 1;
    private static final String[] LABELS = {"Tất cả", "Chờ xử lý", "Đã xử lý"};
    private static final String[] VALUES = {null, "CHO_XU_LY", "DA_XU_LY"};

    private FragmentAdminFeedbackBinding binding;
    private AdminFeedbackAdapter adapter;
    private Call<ApiResponse<List<FeedbackRequest>>> listCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminFeedbackBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new AdminFeedbackAdapter(this::showReplyDialog);
        binding.rvFeedback.setAdapter(adapter);
        binding.spnStatus.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, LABELS));
        binding.spnStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                load();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.swipe.setOnRefreshListener(this::load);
    }

    private void load() {
        if (listCall != null) listCall.cancel();
        binding.swipe.setRefreshing(true);
        int selected = Math.max(binding.spnStatus.getSelectedItemPosition(), 0);
        listCall = ApiClient.getAdminFinanceApi().getFeedbackRequests(VALUES[selected]);
        listCall.enqueue(new Callback<ApiResponse<List<FeedbackRequest>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<FeedbackRequest>>> call,
                                   @NonNull Response<ApiResponse<List<FeedbackRequest>>> response) {
                if (binding == null) return;
                binding.swipe.setRefreshing(false);
                ApiResponse<List<FeedbackRequest>> body = response.body();
                if (response.isSuccessful() && body != null && body.getData() != null) {
                    adapter.submit(body.getData());
                    showMessage(body.getData().isEmpty() ? "Không có yêu cầu nào" : null);
                } else {
                    showMessage("Lỗi máy chủ: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<FeedbackRequest>>> call,
                                  @NonNull Throwable t) {
                if (binding == null || call.isCanceled()) return;
                binding.swipe.setRefreshing(false);
                showMessage("Không kết nối được máy chủ");
            }
        });
    }

    private void showMessage(String message) {
        binding.tvMessage.setText(message);
        binding.tvMessage.setVisibility(message == null ? View.GONE : View.VISIBLE);
    }

    private void showReplyDialog(FeedbackRequest request) {
        EditText input = new EditText(requireContext());
        input.setHint("Nội dung trả lời");
        input.setText(request.getAdminReply());
        new AlertDialog.Builder(requireContext())
                .setTitle("Trả lời " + request.getStudentCode())
                .setMessage(request.getContent())
                .setView(input)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Gửi", (d, w) -> {
                    String reply = input.getText().toString().trim();
                    if (reply.isEmpty()) {
                        toast("Chưa nhập nội dung trả lời");
                        return;
                    }
                    send(request.getRequestId(), reply);
                })
                .show();
    }

    private void send(int requestId, String reply) {
        Map<String, Object> body = new HashMap<>();
        body.put("admin_reply", reply);
        body.put("admin_id", ADMIN_ID);
        ApiClient.getAdminFinanceApi().replyFeedback(requestId, body)
                .enqueue(new Callback<ApiResponse<FeedbackRequest>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<FeedbackRequest>> call,
                                           @NonNull Response<ApiResponse<FeedbackRequest>> response) {
                        if (binding == null) return;
                        toast(response.isSuccessful() ? "Đã gửi" : "Thất bại: " + response.code());
                        load();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<FeedbackRequest>> call,
                                          @NonNull Throwable t) {
                        if (binding != null) toast("Không kết nối được máy chủ");
                    }
                });
    }

    private void toast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listCall != null) listCall.cancel();
        binding = null;
    }
}