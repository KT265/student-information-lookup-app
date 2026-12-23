package com.example.myapplication.ui.admin_finance;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.databinding.ActivityAdminCreateTuitionBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.TuitionFee;
import com.example.myapplication.network.ApiClient;
import com.google.gson.Gson;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Tạo mới khoản học phí, hoặc sửa nếu được truyền fee_id. */
public class AdminCreateTuitionActivity extends AppCompatActivity {

    private ActivityAdminCreateTuitionBinding binding;
    private int feeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityAdminCreateTuitionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.createTuitionRoot, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        feeId = getIntent().getIntExtra("fee_id", 0);
        if (feeId > 0 && savedInstanceState == null) {
            binding.edtStudentCode.setText(getIntent().getStringExtra("student_code"));
            binding.edtTitle.setText(getIntent().getStringExtra("title"));
            binding.edtAmount.setText(String.valueOf(getIntent().getLongExtra("amount", 0)));
            binding.edtDueDate.setText(getIntent().getStringExtra("due_date"));
        }
        if (feeId > 0) {
            binding.tvHeader.setText("Sửa khoản học phí");
            binding.edtStudentCode.setEnabled(false);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.edtDueDate.setOnClickListener(v -> pickDate());
        binding.btnSave.setOnClickListener(v -> save());
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                binding.edtDueDate.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String code = binding.edtStudentCode.getText().toString().trim();
        String title = binding.edtTitle.getText().toString().trim();
        String amount = binding.edtAmount.getText().toString().trim();
        String dueDate = binding.edtDueDate.getText().toString().trim();
        if (code.isEmpty() || title.isEmpty() || amount.isEmpty() || dueDate.isEmpty()) {
            toast("Vui lòng nhập đủ thông tin");
            return;
        }

        String amountClean = amount.replaceAll("[^0-9]", "");
        if (amountClean.isEmpty()) {
            toast("Số tiền không hợp lệ");
            return;
        }

        long parsedAmount;
        try {
            parsedAmount = Long.parseLong(amountClean);
        } catch (NumberFormatException e) {
            toast("Số tiền quá lớn hoặc không hợp lệ");
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("amount", parsedAmount);
        body.put("due_date", dueDate);

        Call<ApiResponse<TuitionFee>> call;
        if (feeId > 0) {
            call = ApiClient.getAdminFinanceApi().updateTuitionFee(feeId, body);
        } else {
            body.put("student_code", code);
            call = ApiClient.getAdminFinanceApi().createTuitionFee(body);
        }

        binding.btnSave.setEnabled(false);
        call.enqueue(new Callback<ApiResponse<TuitionFee>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<TuitionFee>> c,
                                   @NonNull Response<ApiResponse<TuitionFee>> response) {
                if (response.isSuccessful()) {
                    toast("Đã lưu");
                    finish();
                    return;
                }
                binding.btnSave.setEnabled(true);
                toast(errorMessage(response));
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<TuitionFee>> c, @NonNull Throwable t) {
                binding.btnSave.setEnabled(true);
                toast("Không kết nối được máy chủ");
            }
        });
    }

    // Lấy message mà backend trả về khi lỗi
    private String errorMessage(Response<?> response) {
        try {
            ApiResponse<?> error = new Gson().fromJson(response.errorBody().string(), ApiResponse.class);
            return error.getMessage();
        } catch (Exception e) {
            return "Lỗi máy chủ: " + response.code();
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}