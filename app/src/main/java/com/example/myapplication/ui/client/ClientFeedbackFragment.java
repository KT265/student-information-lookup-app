package com.example.myapplication.ui.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentClientFeedbackBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.FeedbackRequest;
import com.example.myapplication.network.ApiClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 1 (feat/client): Placeholder screen for student feedback submission.
 */
public class ClientFeedbackFragment extends Fragment {

    private FragmentClientFeedbackBinding binding;
    private ArrayList<FeedbackRequest> feedbackList = new ArrayList<>();
    private ClientFeedbackAdapter adapter;
    private Call<ApiResponse<List<FeedbackRequest>>> listCall;
    private Call<ApiResponse<FeedbackRequest>> submitCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClientFeedbackBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ClientFeedbackAdapter(requireContext(), feedbackList);

        binding.lvFeedback.setAdapter(adapter);
        binding.typeGroup.check(R.id.rb_tuition);

        // Gán sự kiện gửi phản hồi
        binding.btnSend.setOnClickListener(v -> sendFeedback());
    }

    // Hàm lấy danh sách phản hồi
    private void loadFeedback(String studentCode) {
        if (listCall != null) {
            listCall.cancel();
        }
        feedbackList.clear();
        adapter.notifyDataSetChanged();

        if (studentCode.isEmpty()) {
            showStatus("Vui lòng nhập mã sinh viên.");
            return;
        }

        showStatus("Đang tải lịch sử yêu cầu...");

        listCall = ApiClient.getClientApi().getFeedbackRequests(studentCode);
        listCall.enqueue(new Callback<ApiResponse<List<FeedbackRequest>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<FeedbackRequest>>> call, Response<ApiResponse<List<FeedbackRequest>>> response) {
                if (binding == null || call.isCanceled() || call != listCall) {
                    return;
                }

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<FeedbackRequest> data = response.body().getData();
                    feedbackList.clear();

                    if (data != null) {
                        feedbackList.addAll(data);
                    }

                    adapter.notifyDataSetChanged();

                    if (feedbackList.isEmpty()) {
                        showStatus("Chưa có yêu cầu phản hồi.");

                    } else {
                        showStatus("");
                    }

                } else {
                    if (response.code() == 404) {
                        showStatus("Không tìm thấy sinh viên.");

                    } else {
                        showStatus("Không thể tải lịch sử phản hồi.");
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<FeedbackRequest>>> call, Throwable throwable) {
                if (binding == null || call.isCanceled() || call != listCall) {
                    return;
                }

                showStatus("Không thể kết nối đến máy chủ.");
            }
        });
    }

    // Hàm gửi yêu cầu phản hồi
    private void sendFeedback() {
        String studentCode = binding.etStudentCode.getText().toString().trim();
        String content = binding.etContent.getText().toString().trim();

        if (studentCode.isEmpty()) {
            binding.etStudentCode.setError("Vui lòng nhập mã sinh viên");
            return;
        }

        if (content.isEmpty()) {
            binding.etContent.setError("Vui lòng nhập nội dung phản hồi");
            return;
        }

        // Xác định loại yêu cầu
        String requestType;
        if (binding.typeGroup.getCheckedRadioButtonId() == R.id.rb_tuition) {
            requestType = "HOC_PHI";

        } else {
            requestType = "DIEM_THI";
        }

        if (listCall != null) {
            listCall.cancel();
        }

        // Dữ liệu gửi lên API
        Map<String, Object> data = new HashMap<>();

        data.put("student_code", studentCode);
        data.put("request_type", requestType);
        data.put("content", content);

        setFormEnabled(false);
        showStatus("Đang gửi yêu cầu...");

        submitCall = ApiClient.getClientApi().submitFeedback(data);
        submitCall.enqueue(new Callback<ApiResponse<FeedbackRequest>>() {
            @Override
            public void onResponse(Call<ApiResponse<FeedbackRequest>> call, Response<ApiResponse<FeedbackRequest>> response) {
                if (binding == null || call.isCanceled() || call != submitCall) {
                    return;
                }
                setFormEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(requireContext(), "Gửi yêu cầu thành công", Toast.LENGTH_SHORT).show();
                    binding.etContent.setText("");

                    // Cập nhật lịch sử sau khi gửi
                    loadFeedback(studentCode);

                } else {
                    if (response.code() == 404) {
                        showStatus("Mã sinh viên không tồn tại.");

                    } else {
                        showStatus("Gửi yêu cầu không thành công.");
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<FeedbackRequest>> call, Throwable throwable) {
                if (binding == null || call.isCanceled() || call != submitCall) {
                    return;
                }
                setFormEnabled(true);
                showStatus("Chưa xác nhận được kết quả gửi.");
            }
        });
    }

    // Hàm khóa form khi gửi yêu cầu
    private void setFormEnabled(boolean enabled) {

        binding.btnSend.setEnabled(enabled);
        binding.etStudentCode.setEnabled(enabled);
        binding.etContent.setEnabled(enabled);
        binding.rbTuition.setEnabled(enabled);
        binding.rbGrade.setEnabled(enabled);
    }

    // Hàm hiển thị thông báo
    private void showStatus(String message) {
        binding.tvStatus.setText(message);
        binding.tvStatus.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
    }


    @Override
    public void onDestroyView() {
        if (listCall != null) {
            listCall.cancel();
        }

        if (submitCall != null) {
            submitCall.cancel();

            super.onDestroyView();
            binding = null;
        }
    }
}
