package com.example.myapplication.ui.admin_finance;

import android.content.Intent;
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

import com.example.myapplication.databinding.FragmentAdminTuitionBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.TuitionFee;
import com.example.myapplication.network.ApiClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminTuitionFragment extends Fragment implements AdminTuitionAdapter.Listener {

    // TODO: lấy admin_id từ màn đăng nhập của Thành viên 2
    private static final int ADMIN_ID = 1;
    private static final String[] LABELS = {"Tất cả", "Chưa đóng", "Đã đóng", "Quá hạn"};
    private static final String[] VALUES = {null, "CHUA_DONG", "DA_DONG", "QUA_HAN"};

    private FragmentAdminTuitionBinding binding;
    private AdminTuitionAdapter adapter;
    private Call<ApiResponse<List<TuitionFee>>> listCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminTuitionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new AdminTuitionAdapter(this);
        binding.rvTuition.setAdapter(adapter);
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
        binding.btnCreateTuition.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AdminCreateTuitionActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (listCall != null) listCall.cancel();
        binding.swipe.setRefreshing(true);
        String status = VALUES[binding.spnStatus.getSelectedItemPosition() < 0
                ? 0 : binding.spnStatus.getSelectedItemPosition()];
        listCall = ApiClient.getAdminFinanceApi().getTuitionFees(null, status);
        listCall.enqueue(new Callback<ApiResponse<List<TuitionFee>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<TuitionFee>>> call,
                                   @NonNull Response<ApiResponse<List<TuitionFee>>> response) {
                if (binding == null) return;
                binding.swipe.setRefreshing(false);
                ApiResponse<List<TuitionFee>> body = response.body();
                if (response.isSuccessful() && body != null && body.getData() != null) {
                    adapter.submit(body.getData());
                    showMessage(body.getData().isEmpty() ? "Không có khoản học phí nào" : null);
                } else {
                    showMessage("Lỗi máy chủ: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<TuitionFee>>> call, @NonNull Throwable t) {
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

    @Override
    public void onReconcile(TuitionFee fee) {
        boolean paid = "DA_DONG".equals(fee.getStatus());
        EditText note = new EditText(requireContext());
        note.setHint("Ghi chú đối soát");
        new AlertDialog.Builder(requireContext())
                .setTitle(paid ? "Chuyển về chưa đóng?" : "Xác nhận đã đóng?")
                .setView(note)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đồng ý", (d, w) -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("status", paid ? "CHUA_DONG" : "DA_DONG");
                    body.put("reconcile_note", note.getText().toString().trim());
                    body.put("admin_id", ADMIN_ID);
                    send(ApiClient.getAdminFinanceApi().reconcileTuitionFee(fee.getFeeId(), body));
                })
                .show();
    }

    @Override
    public void onDelete(TuitionFee fee) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa khoản học phí?")
                .setMessage(fee.getStudentCode() + " - " + fee.getTitle())
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) ->
                        send(ApiClient.getAdminFinanceApi().deleteTuitionFee(fee.getFeeId())))
                .show();
    }

    @Override
    public void onEdit(TuitionFee fee) {
        startActivity(new Intent(requireContext(), AdminCreateTuitionActivity.class)
                .putExtra("fee_id", fee.getFeeId())
                .putExtra("student_code", fee.getStudentCode())
                .putExtra("title", fee.getTitle())
                .putExtra("amount", fee.getAmount())
                .putExtra("due_date", fee.getDueDate()));
    }

    // Gọi API thay đổi dữ liệu rồi tải lại danh sách
    private <T> void send(Call<ApiResponse<T>> request) {
        request.enqueue(new Callback<ApiResponse<T>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<T>> call,
                                   @NonNull Response<ApiResponse<T>> response) {
                if (binding == null) return;
                toast(response.isSuccessful() ? "Thành công" : "Thất bại: " + response.code());
                load();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<T>> call, @NonNull Throwable t) {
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