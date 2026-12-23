package com.example.myapplication.ui.client;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.databinding.ActivityClientStudentDetailBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.Student;
import com.example.myapplication.network.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 1 (feat/client): Placeholder screen for student detail.
 */
public class ClientStudentDetailActivity extends AppCompatActivity {

    private ActivityClientStudentDetailBinding binding;
    private Call<ApiResponse<Student>> pendingCall;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityClientStudentDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.studentDetailRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Sự kiện quay lại
        binding.btnBack.setOnClickListener(v -> finish());

        // Nhận mã sinh viên từ màn hình danh sách

        String studentCode = getIntent().getStringExtra("student_code");
        if(!studentCode.isEmpty() && studentCode != null){
            loadStudentDetail(studentCode);
        } else {
            showStatus("Không tìm thấy sinh viên!");
        }
    }

    // Hàm lấy thông tin sinh viên chi tiết
    private void loadStudentDetail(String studentCode){
        showStatus("Đang tải dữ liệu sinh viên...");

        pendingCall = ApiClient.getClientApi().getStudentDetail(studentCode);

        pendingCall.enqueue(new Callback<ApiResponse<Student>>() {
            @Override
            public void onResponse(Call<ApiResponse<Student>> call, Response<ApiResponse<Student>> response) {
                if(binding == null || call.isCanceled()){
                    return;
                }
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isSuccess()
                        && response.body().getData() != null) {

                    Student student = response.body().getData();

                    showStudent(student);

                    showStatus("");
                } else {
                    showStatus("Không thể tải thông tin sinh viên.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Student>> call, Throwable throwable) {
                if (binding == null || call.isCanceled()) {
                    return;
                }
                showStatus("Không thể kết nối đến máy chủ.");
            }
        });
    }
    // Hàm hiển thị thông tin sinh viên
    private void showStudent(Student student){
        binding.tvAvatar.setText(student.getFullName().substring(0, 1).toUpperCase());
        binding.tvName.setText(safe(student.getFullName()));
        binding.tvMeta.setText("MSV: " + safe(student.getStudentCode()));
        binding.tvDob.setText(formatDate(student.getDob()));
        binding.tvGender.setText(safe(student.getGender()));
        binding.tvClass.setText(safe(student.getClassCode()));
        binding.tvMajor.setText(safe(student.getMajor()));
        binding.tvEmail.setText(safe(student.getEmail()));
        binding.tvPhone.setText(safe(student.getPhone()));
    }

    // Hàm định dạng ngày tháng
    private String formatDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return "—";
        }
        if (date.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
            return date.substring(8, 10) + "/"
                    + date.substring(5, 7) + "/"
                    + date.substring(0, 4);
        }
        return date;
    }

    // Hàm xử lý dữ liệu trống
    private String safe(String value){
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        return value;
    }

    // Hàm hiển thị thông báo
    private void showStatus(String message) {
        binding.tvStatus.setText(message);
        binding.tvStatus.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (pendingCall != null) {
            pendingCall.cancel();
        }
        super.onDestroy();
        binding = null;
    }
}
