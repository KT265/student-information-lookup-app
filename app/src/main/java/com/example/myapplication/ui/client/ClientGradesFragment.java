package com.example.myapplication.ui.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentClientGradesBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.Grade;
import com.example.myapplication.model.Student;
import com.example.myapplication.network.ApiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 1 (feat/client): Placeholder screen for grade lookup.
 */
public class ClientGradesFragment extends Fragment {

    private FragmentClientGradesBinding binding;
    private ArrayList<Grade> gradeList = new ArrayList<>();
    private ClientGradeAdapter adapter;
    private Call<ApiResponse<List<Grade>>> pendingCall;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClientGradesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo adapter
        adapter = new ClientGradeAdapter(requireContext(), gradeList);
        binding.lvGrades.setAdapter(adapter);

        // Gán sự kiện tìm kiếm
        binding.btnSearch.setOnClickListener(v -> searchGrades());

    }

    // Hàm tìm điểm theo mã sinh viên
    private void searchGrades(){
        String studentCode = binding.etStudentCode.getText().toString().trim();
        if(pendingCall != null){
            pendingCall.cancel();
        }

        gradeList.clear();
        adapter.notifyDataSetChanged();

        showResult(false);

        if(studentCode.isEmpty()){
            showStatus("Vui lòng nhập mã sinh viên!");
            binding.etStudentCode.requestFocus();
            return;
        }
        loadGrades(studentCode);
    }

    // Hàm lấy danh sách điểm từ API
    private void loadGrades(String studentCode){
        showStatus("Đang tải danh sách điểm...");

        pendingCall = ApiClient.getClientApi().getGrades(studentCode);
        pendingCall.enqueue(new Callback<ApiResponse<List<Grade>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Grade>>> call, Response<ApiResponse<List<Grade>>> response) {
                if(binding == null || call.isCanceled() || call != pendingCall){
                    return;
                }

                if(response.isSuccessful() && response.body() != null && response.body().isSuccess()){
                    List<Grade> grades = response.body().getData();
                    gradeList.clear();

                    if(grades != null){
                        gradeList.addAll(grades);
                    }
                    adapter.notifyDataSetChanged();

                    if(gradeList.isEmpty()){
                        showResult(false);
                        showStatus("Không tìm thấy điểm thi");
                    } else {
                        showStudentInfo();
                        calculateAverage();
                        showResult(true);
                        showStatus("");
                    }
                }else{
                    showResult(false);
                    if(response.code() == 404){
                        showStatus("Không tìm thấy sinh viên!");
                    }else {
                        showStatus("Không thể tải bảng điểm!");
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Grade>>> call, Throwable throwable) {
                if(binding == null || call.isCanceled() || call != pendingCall){
                    return;
                }

                showResult(false);
                showStatus("Không thể kết nối tới máy chủ!");
            }
        });
    }

    // Hàm hiển thị thông tin sinh viên
    private void showStudentInfo(){
        Grade grade = gradeList.get(0);
        String studentName = grade.getStudentName();

        if(studentName == null || studentName.trim().isEmpty()){
            binding.tvStudentName.setVisibility(View.GONE);
        } else {
            binding.tvStudentName.setVisibility(View.VISIBLE);
            binding.tvStudentName.setText(studentName);
        }
        binding.tvStudentCode.setText(grade.getStudentCode());
    }

    // Hàm tính điểm GPA
    private void calculateAverage(){
        double totalScore = 0;
        int totalCredits = 0;

        for(Grade grade : gradeList){
            totalCredits += grade.getCredits(); // Tính tổng số tính
            totalScore += grade.getScore() * grade.getCredits(); // Tính số tín chỉ nhân với điểm
        }
        binding.tvSubjectCount.setText(String.valueOf(gradeList.size()));

        if(totalCredits > 0){
            double average = totalScore / totalCredits;
            binding.tvAverage.setText(String.format(Locale.US, "%.2f", average));
        }else {
            binding.tvAverage.setText("-");
        }
    }

    // Hàm hiển thị hoặc ẩn kết quả
    private void showResult(boolean status){
        int visibility = status ? View.VISIBLE : View.GONE;
        binding.studentInfoPanel.setVisibility(visibility);
        binding.summaryPanel.setVisibility(visibility);
        binding.gradeTable.setVisibility(visibility);
    }

    // Hàm hiển thị thông báo
    private void showStatus(String message){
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
