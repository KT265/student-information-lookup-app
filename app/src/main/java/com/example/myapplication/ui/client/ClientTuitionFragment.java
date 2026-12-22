package com.example.myapplication.ui.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentClientTuitionBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.TuitionFee;
import com.example.myapplication.network.ApiClient;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 1 (feat/client): Placeholder screen for tuition lookup.
 */
public class ClientTuitionFragment extends Fragment {

    private FragmentClientTuitionBinding binding;
    // Danh sách toàn bộ học phí
    private ArrayList<TuitionFee> allTuitionList = new ArrayList<>();
    // Danh sách học phí sau khi lọc
    private ArrayList<TuitionFee> tuitionList = new ArrayList<>();
    private ClientTuitionAdapter adapter;
    private Call<ApiResponse<List<TuitionFee>>> pendingCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClientTuitionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo adapter
        adapter = new ClientTuitionAdapter(requireContext(), tuitionList);
        binding.lvTuition.setAdapter(adapter);
        // Gán sự kiện tìm kiếm
        binding.btnSearch.setOnClickListener(v -> searchTuition());
        // Gán sự kiện lọc trạng thái
        binding.chipGroup.setOnCheckedStateChangeListener((chipGroup, list) -> {
            if(!list.isEmpty()){
                filterTuition(list.get(0));
            }
        });
    }

    // Hàm tìm kiếm học phí theo MSV
    private void searchTuition(){
        String studentCode = binding.etStudentCode.getText().toString().trim();

        if(pendingCall != null){
            pendingCall.cancel();
        }
        allTuitionList.clear();
        tuitionList.clear();
        adapter.notifyDataSetChanged();
        showResult(false);

        if (studentCode.isEmpty()) {
            showStatus("Vui lòng nhập mã sinh viên.");
            binding.etStudentCode.requestFocus();
            return;
        }

        loadTuition(studentCode);
    }

    // Lấy danh sách học phí từ API
    private void loadTuition(String studentCode) {

        showStatus("Đang tải học phí...");

        pendingCall = ApiClient.getClientApi().getTuitionFees(studentCode, "ALL");
        pendingCall.enqueue(new Callback<ApiResponse<List<TuitionFee>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<TuitionFee>>> call, Response<ApiResponse<List<TuitionFee>>> response) {
                if (binding == null || call.isCanceled() || call != pendingCall) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()){
                    List<TuitionFee> data = response.body().getData();
                    allTuitionList.clear();
                    if (data != null) {
                        allTuitionList.addAll(data);
                    }
                    if (allTuitionList.isEmpty()) {
                        showResult(false);
                        showStatus("Không có khoản học phí.");
                    } else {
                        showStudentInfo();
                        calculateTotal();
                        showResult(true);
                        binding.chipGroup.check(R.id.chip_all);
                        filterTuition(R.id.chip_all);
                    }
                } else{
                    showResult(false);
                    if (response.code() == 404) {
                        showStatus("Không tìm thấy sinh viên.");
                    } else {
                        showStatus("Không thể tải học phí.");
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<TuitionFee>>> call, Throwable throwable) {
                if (binding == null || call.isCanceled() || call != pendingCall) {
                    return;
                }
                showResult(false);
                showStatus("Không thể kết nối đến máy chủ.");
            }
        });
    }

    // Hàm hiển thị thông tin sinh viên
    private void showStudentInfo() {
        TuitionFee tuition = allTuitionList.get(0);
        String studentName = tuition.getStudentName();

        if (studentName == null || studentName.isEmpty()) {
            binding.tvStudentInfo.setText("MSV: " + tuition.getStudentCode());

        } else {
            binding.tvStudentInfo.setText(studentName + " · " + tuition.getStudentCode());
        }
    }

    // Hàm tính tổng học phí
    private void calculateTotal() {

        long totalDue = 0;
        long totalPaid = 0;

        for (TuitionFee tuition : allTuitionList) {
            if ("DA_DONG".equals(tuition.getStatus())) {
                totalPaid += tuition.getAmount();
            } else if ("CHUA_DONG".equals(tuition.getStatus()) || "QUA_HAN".equals(tuition.getStatus())) {
                totalDue += tuition.getAmount();
            }
        }
        binding.tvDue.setText(formatMoney(totalDue));
        binding.tvPaid.setText(formatMoney(totalPaid));
    }

    // Hàm lọc học phí theo trạng thái
    private void filterTuition(int checkedId) {
        tuitionList.clear();

        for (TuitionFee tuition : allTuitionList) {
            if (checkedId == R.id.chip_all) {
                tuitionList.add(tuition);

            } else if (checkedId == R.id.chip_unpaid && "CHUA_DONG".equals(tuition.getStatus())) {
                tuitionList.add(tuition);

            } else if (checkedId == R.id.chip_paid && "DA_DONG".equals(tuition.getStatus())) {
                tuitionList.add(tuition);

            } else if (checkedId == R.id.chip_overdue && "QUA_HAN".equals(tuition.getStatus())) {
                tuitionList.add(tuition);
            }
        }

        adapter.notifyDataSetChanged();

        if (tuitionList.isEmpty()) {
            showStatus("Không có khoản học phí phù hợp.");

        } else {
            showStatus("");
        }
    }

    // Định dạng tiền
    private String formatMoney(long amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format(amount) + " đ";
    }

    // Hiển thị hoặc ẩn kết quả
    private void showResult(boolean show) {
        int visibility = show ? View.VISIBLE : View.GONE;
        binding.tvStudentInfo.setVisibility(visibility);
        binding.summaryPanel.setVisibility(visibility);
        binding.filterPanel.setVisibility(visibility);
        binding.lvTuition.setVisibility(visibility);
    }

    // Hiển thị thông báo
    private void showStatus(String message) {
        binding.tvStatus.setText(message);
        binding.tvStatus.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        if (pendingCall != null) {
            pendingCall.cancel();
        }

        super.onDestroyView();
        binding = null;
    }
}
