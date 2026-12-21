package com.example.myapplication.network;

import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.ExamSchedule;
import com.example.myapplication.model.FeedbackRequest;
import com.example.myapplication.model.Grade;
import com.example.myapplication.model.Student;
import com.example.myapplication.model.TuitionFee;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Member 1 (feat/client): All Student lookup & feedback submission endpoints.
 */
public interface ClientApi {

    @GET("client/students")
    Call<ApiResponse<List<Student>>> getStudents(@Query("q") String keyword);

    @GET("client/students/{studentCode}")
    Call<ApiResponse<Student>> getStudentDetail(@Path("studentCode") String studentCode);

    @GET("client/grades")
    Call<ApiResponse<List<Grade>>> getGrades(@Query("student_code") String studentCode);

    @GET("client/tuition")
    Call<ApiResponse<List<TuitionFee>>> getTuitionFees(
            @Query("student_code") String studentCode,
            @Query("status") String status
    );

    @GET("client/exams")
    Call<ApiResponse<List<ExamSchedule>>> getExamSchedules(@Query("class_code") String classCode);

    @GET("client/feedback")
    Call<ApiResponse<List<FeedbackRequest>>> getFeedbackRequests(@Query("student_code") String studentCode);

    @POST("client/feedback")
    Call<ApiResponse<FeedbackRequest>> submitFeedback(@Body Map<String, Object> body);
}
