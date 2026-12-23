package com.example.myapplication.ui.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentClientExamsBinding;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.ExamSchedule;
import com.example.myapplication.model.Student;
import com.example.myapplication.network.ApiClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Member 1 (feat/client): Placeholder screen for exam schedule lookup.
 */
public class ClientExamsFragment extends Fragment {

    private FragmentClientExamsBinding binding;
    private ArrayList<ExamSchedule> examList = new ArrayList<>();
    private ClientExamAdapter adapter;
    private Call<ApiResponse<Student>> studentCall;
    private Call<ApiResponse<List<ExamSchedule>>> examCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClientExamsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ClientExamAdapter(requireContext(), examList);
        binding.lvExams.setAdapter(adapter);

        binding.btnSearch.setOnClickListener(v -> searchExams());
        binding.etStudentCode.setOnEditorActionListener((v, actionId, event) -> {
            if(actionId == EditorInfo.IME_ACTION_SEARCH){
                searchExams();
                return true;
            }
            return false;
        });
    }

    // Hàm tìm sinh viên để lấy mã lớp
    private void searchExams(){
        String studentCode = binding.etStudentCode.getText().toString().trim();

        if (studentCall != null) {
            studentCall.cancel();
        }

        if (examCall != null) {
            examCall.cancel();
        }

        examList.clear();
        adapter.notifyDataSetChanged();

        binding.tvStudentInfo.setVisibility(View.GONE);

        if (studentCode.isEmpty()) {
            showStatus("Vui lòng nhập mã sinh viên.");
            return;
        }
        showStatus("Đang tải lịch thi...");

        studentCall = ApiClient.getClientApi().getStudentDetail(studentCode);
        studentCall.enqueue(new Callback<ApiResponse<Student>>() {
            @Override
            public void onResponse(Call<ApiResponse<Student>> call, Response<ApiResponse<Student>> response) {
                if (binding == null || call.isCanceled() || call != studentCall) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null){
                    Student student = response.body().getData();
                    binding.tvStudentInfo.setText(student.getFullName() + " - " + student.getStudentCode() + " - " + student.getClassCode());
                    binding.tvStudentInfo.setVisibility(View.VISIBLE);
                    if (student.getClassCode() == null || student.getClassCode().isEmpty()) {
                        showStatus("Sinh viên chưa có thông tin lớp.");
                        return;
                    }

                    loadExams(student.getClassCode());
                }else {
                    showStatus("Không tìm thấy thông tin sinh viên.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Student>> call, Throwable throwable) {
                if (binding == null || call.isCanceled() || call != studentCall) {
                    return;
                }
                showStatus("Không thể kết nối đến máy chủ.");
            }
        });
    }

    // Hàm lấy lịch thi theo mã lớp
    private void loadExams(String classCode){
        examCall = ApiClient.getClientApi().getExamSchedules(classCode);
        examCall.enqueue(new Callback<ApiResponse<List<ExamSchedule>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ExamSchedule>>> call, Response<ApiResponse<List<ExamSchedule>>> response) {
                if (binding == null || call.isCanceled() || call != examCall) {
                    return;
                }
                examList.clear();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<ExamSchedule> exams = response.body().getData();

                    if (exams != null) {
                        examList.addAll(exams);
                    }

                    if (examList.isEmpty()) {
                        showStatus("Chưa có lịch thi.");

                    } else {
                        showStatus("");
                    }
                } else {
                    showStatus("Không thể tải lịch thi.");
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ExamSchedule>>> call, Throwable throwable) {
                if (binding == null || call.isCanceled() || call != examCall) {
                    return;
                }
                showStatus("Không thể kết nối đến máy chủ.");
            }
        });
    }
    private void showStatus(String message) {
        binding.tvStatus.setText(message);
        binding.tvStatus.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        if (studentCall != null) {
            studentCall.cancel();
        }

        if (examCall != null) {
            examCall.cancel();
        }

        super.onDestroyView();
        binding = null;
    }
}
