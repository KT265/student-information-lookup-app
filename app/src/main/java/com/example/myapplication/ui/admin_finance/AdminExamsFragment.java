package com.example.myapplication.ui.admin_finance;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.DialogAdminExamBinding;
import com.example.myapplication.databinding.FragmentAdminExamsBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.ExamSchedule;
import com.example.myapplication.network.ApiClient;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminExamsFragment extends Fragment {

    private FragmentAdminExamsBinding binding;
    private AdminExamAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminExamsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new AdminExamAdapter(this::showForm);
        binding.rvExams.setAdapter(adapter);
        binding.btnAdd.setOnClickListener(v -> showForm(null));
        binding.swipe.setOnRefreshListener(this::load);
        binding.edtFilter.setOnEditorActionListener((v, actionId, event) -> {
            load();
            return false;
        });
        load();
    }

    private void load() {
        binding.swipe.setRefreshing(true);
        String classCode = binding.edtFilter.getText().toString().trim();
        ApiClient.getAdminFinanceApi()
                .getExamSchedules(classCode.isEmpty() ? null : classCode)
                .enqueue(new Callback<ApiResponse<List<ExamSchedule>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<ExamSchedule>>> call,
                                           @NonNull Response<ApiResponse<List<ExamSchedule>>> response) {
                        if (binding == null) return;
                        binding.swipe.setRefreshing(false);
                        ApiResponse<List<ExamSchedule>> body = response.body();
                        if (response.isSuccessful() && body != null && body.getData() != null) {
                            adapter.submit(body.getData());
                            showMessage(body.getData().isEmpty() ? "Không có lịch thi" : null);
                        } else {
                            showMessage("Lỗi máy chủ: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<ExamSchedule>>> call,
                                          @NonNull Throwable t) {
                        if (binding == null) return;
                        binding.swipe.setRefreshing(false);
                        showMessage("Không kết nối được máy chủ");
                    }
                });
    }

    private void showMessage(String message) {
        binding.tvMessage.setText(message);
        binding.tvMessage.setVisibility(message == null ? View.GONE : View.VISIBLE);
    }

    // exam == null là thêm mới, ngược lại là sửa
    private void showForm(@Nullable ExamSchedule exam) {
        DialogAdminExamBinding form = DialogAdminExamBinding.inflate(getLayoutInflater());
        if (exam != null) {
            form.edtSubject.setText(String.valueOf(exam.getSubjectId()));
            form.edtClass.setText(exam.getClassCode());
            form.edtDate.setText(exam.getExamDate());
            form.edtTime.setText(exam.getExamTime());
            form.edtRoom.setText(exam.getRoom());
        }
        Calendar now = Calendar.getInstance();
        form.edtDate.setOnClickListener(v -> new DatePickerDialog(requireContext(),
                (p, y, m, d) -> form.edtDate.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                now.get(Calendar.YEAR), now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)).show());
        form.edtTime.setOnClickListener(v -> new TimePickerDialog(requireContext(),
                (p, h, m) -> form.edtTime.setText(String.format(Locale.US, "%02d:%02d", h, m)),
                7, 30, true).show());

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(exam == null ? "Thêm lịch thi" : "Sửa lịch thi")
                .setView(form.getRoot())
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", null);
        if (exam != null) {
            builder.setNeutralButton("Xóa", (d, w) -> confirmDelete(exam));
        }
        AlertDialog dialog = builder.show();

        // Gán lại nút Lưu để hộp thoại không tự đóng khi nhập thiếu hoặc lỗi
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String subject = form.edtSubject.getText().toString().trim();
            String classCode = form.edtClass.getText().toString().trim();
            String date = form.edtDate.getText().toString();
            String time = form.edtTime.getText().toString();
            String room = form.edtRoom.getText().toString().trim();
            if (subject.isEmpty() || classCode.isEmpty() || date.isEmpty()
                    || time.isEmpty() || room.isEmpty()) {
                toast("Vui lòng nhập đủ thông tin");
                return;
            }
            Map<String, Object> body = new HashMap<>();
            body.put("subject_id", Integer.parseInt(subject));
            body.put("class_code", classCode);
            body.put("exam_date", date);
            body.put("exam_time", time);
            body.put("room", room);
            send(exam == null
                    ? ApiClient.getAdminFinanceApi().createExamSchedule(body)
                    : ApiClient.getAdminFinanceApi().updateExamSchedule(exam.getExamId(), body), dialog);
        });
    }

    private void confirmDelete(ExamSchedule exam) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa lịch thi?")
                .setMessage(exam.getSubjectName() + " - " + exam.getClassCode())
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) ->
                        send(ApiClient.getAdminFinanceApi().deleteExamSchedule(exam.getExamId()), null))
                .show();
    }

    private <T> void send(Call<ApiResponse<T>> request, @Nullable AlertDialog dialog) {
        request.enqueue(new Callback<ApiResponse<T>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<T>> call,
                                   @NonNull Response<ApiResponse<T>> response) {
                if (binding == null) return;
                if (!response.isSuccessful()) {
                    toast("Thất bại, kiểm tra lại mã môn và mã lớp (" + response.code() + ")");
                    return;
                }
                if (dialog != null) dialog.dismiss();
                toast("Thành công");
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
        binding = null;
    }
}