package com.example.myapplication.ui.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentClientStudentsBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.Student;
import com.example.myapplication.network.ApiClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 1 (feat/client): Placeholder screen for student search/list.
 */
public class ClientStudentsFragment extends Fragment {
    private FragmentClientStudentsBinding binding;
        private ArrayList<Student> studentList = new ArrayList<>();
    private ClientStudentAdapter adapter;
    private Call<ApiResponse<List<Student>>> pendingCall;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClientStudentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo adapter
        adapter = new ClientStudentAdapter(requireContext(), studentList);
        binding.lvStudents.setAdapter(adapter);
        // Hiển thị danh sách student
        loadStudents("");

        // Gán sự kiện tìm kiếm
        binding.btnSearch.setOnClickListener(v -> searchStudents());

        // Gán sự kiện xem thông tin chi tiết sinh viên
        binding.lvStudents.setOnItemClickListener((parent, itemView, position, id) -> {
            Student student = studentList.get(position);
            Intent intent = new Intent(requireContext(), ClientStudentDetailActivity.class);
            intent.putExtra("student_code", student.getStudentCode());
            startActivity(intent);
        });
    }

    // Hàm tìm kiếm sinh viên
    private void searchStudents() {
        String keyword = binding.etKeyword.getText().toString().trim();
        loadStudents(keyword);
    }

    // Hàm lấy danh sách sinh viên từ API
    private void loadStudents(String keyword){
        if (pendingCall != null) {
            pendingCall.cancel();
        }
        showStatus("Đang tải dữ liệu...");
        pendingCall = ApiClient.getClientApi().getStudents(keyword);
        pendingCall.enqueue(new Callback<ApiResponse<List<Student>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Student>>> call, Response<ApiResponse<List<Student>>> response) {
                if(binding == null || call.isCanceled() || call != pendingCall){
                    return;
                }
                studentList.clear();
                if(response.isSuccessful() && response.body() != null && response.body().isSuccess()){
                    List<Student> students = response.body().getData();
                    if (students != null) {
                        studentList.addAll(students);
                    }
                    if (studentList.isEmpty()) {
                        showStatus("Không tìm thấy sinh viên phù hợp.");
                    } else {
                        showStatus("");
                    }
                } else{
                    showStatus("Không thể tải danh sách sinh viên!");
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Student>>> call, Throwable throwable) {
                if(binding == null || call.isCanceled() || call != pendingCall){
                    return;
                }
                studentList.clear();
                adapter.notifyDataSetChanged();

                String errorDetail = throwable.getMessage() != null ? throwable.getMessage() : "Lỗi không xác định";
                showStatus("Lỗi kết nối: " + errorDetail);
                //showStatus("Không thể kế nối tới máy chủ!");
            }
        });
    }

    // Hàm hiển thị thông báo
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
