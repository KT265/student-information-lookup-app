package com.example.myapplication.ui.admin_academic;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityAdminLoginBinding;
import com.example.myapplication.model.Admin;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.network.ApiClient;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 2 (feat/admin-academic): Admin Login wired to POST /api/admin/login and AdminSession.
 */
public class AdminLoginActivity extends AppCompatActivity {

    private static final String PERMISSION_ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int REQ_LOCAL_NETWORK = 1001;

    private ActivityAdminLoginBinding binding;
    private boolean isPasswordVisible = false;
    private boolean pendingLoginAfterPermission = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityAdminLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.adminLoginRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnBackToClient.setOnClickListener(v -> finish());

        binding.btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        binding.edtPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        binding.btnLoginAdmin.setOnClickListener(v -> attemptLogin());

        if (!hasLocalNetworkPermission()) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{PERMISSION_ACCESS_LOCAL_NETWORK},
                    REQ_LOCAL_NETWORK);
        }
    }

    private boolean hasLocalNetworkPermission() {
        if (Build.VERSION.SDK_INT < 37) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this, PERMISSION_ACCESS_LOCAL_NETWORK)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCAL_NETWORK && pendingLoginAfterPermission) {
            pendingLoginAfterPermission = false;
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                attemptLogin();
            } else {
                Toast.makeText(
                        this,
                        "Cần cấp quyền Mạng cục bộ (Local Network) để kết nối máy chủ local",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void attemptLogin() {
        String username = binding.edtUsername.getText() != null
                ? binding.edtUsername.getText().toString().trim()
                : "";
        String password = binding.edtPassword.getText() != null
                ? binding.edtPassword.getText().toString()
                : "";

        binding.edtUsername.setError(null);
        binding.edtPassword.setError(null);

        if (username.isEmpty()) {
            binding.edtUsername.setError("Vui lòng nhập tên đăng nhập");
            binding.edtUsername.requestFocus();
            Toast.makeText(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.isEmpty()) {
            binding.edtPassword.setError("Vui lòng nhập mật khẩu");
            binding.edtPassword.requestFocus();
            Toast.makeText(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasLocalNetworkPermission()) {
            pendingLoginAfterPermission = true;
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{PERMISSION_ACCESS_LOCAL_NETWORK},
                    REQ_LOCAL_NETWORK);
            return;
        }

        binding.btnLoginAdmin.setEnabled(false);

        Map<String, String> credentials = new HashMap<>();
        credentials.put("username", username);
        credentials.put("password", password);

        ApiClient.getAdminAcademicApi().login(credentials).enqueue(new Callback<ApiResponse<Admin>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Admin>> call,
                                   @NonNull Response<ApiResponse<Admin>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.btnLoginAdmin.setEnabled(true);

                if (response.isSuccessful()) {
                    ApiResponse<Admin> body = response.body();
                    if (body != null && body.isSuccess() && body.getData() != null) {
                        AdminSession.saveSession(AdminLoginActivity.this, body.getData());
                        String msg = body.getMessage() != null && !body.getMessage().trim().isEmpty()
                                ? body.getMessage()
                                : "Đăng nhập thành công";
                        Toast.makeText(AdminLoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AdminLoginActivity.this, AdminMainActivity.class));
                        finish();
                    } else {
                        String msg = ApiErrorUtils.extractUnsuccessfulBodyMessage(body);
                        Toast.makeText(AdminLoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String msg = ApiErrorUtils.parseErrorMessage(response);
                    if (response.code() == 401) {
                        binding.edtPassword.setError(msg);
                    }
                    Toast.makeText(AdminLoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Admin>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.btnLoginAdmin.setEnabled(true);
                Toast.makeText(AdminLoginActivity.this,
                        ApiErrorUtils.formatFailureMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void togglePasswordVisibility() {
        int selectionStart = binding.edtPassword.getSelectionStart();
        int selectionEnd = binding.edtPassword.getSelectionEnd();

        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            binding.edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            binding.btnTogglePassword.setImageResource(R.drawable.ic_admin_visibility_off);
        } else {
            binding.edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            binding.btnTogglePassword.setImageResource(R.drawable.ic_admin_visibility);
        }

        Editable text = binding.edtPassword.getText();
        int length = text != null ? text.length() : 0;
        if (selectionStart >= 0 && selectionEnd >= 0) {
            binding.edtPassword.setSelection(
                    Math.min(selectionStart, length),
                    Math.min(selectionEnd, length));
        } else {
            binding.edtPassword.setSelection(length);
        }
    }
}
