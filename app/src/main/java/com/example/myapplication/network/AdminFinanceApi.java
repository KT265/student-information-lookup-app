package com.example.myapplication.network;

import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.ExamSchedule;
import com.example.myapplication.model.FeedbackRequest;
import com.example.myapplication.model.TuitionFee;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Member 3 (feat/admin-finance): Tuition CRUD & reconciliation, Feedback management, Exam Schedule CRUD.
 */
public interface AdminFinanceApi {

    @GET("admin/tuition")
    Call<ApiResponse<List<TuitionFee>>> getTuitionFees(
            @Query("student_code") String studentCode,
            @Query("status") String status
    );

    @POST("admin/tuition")
    Call<ApiResponse<TuitionFee>> createTuitionFee(@Body Map<String, Object> body);

    @PUT("admin/tuition/{feeId}")
    Call<ApiResponse<TuitionFee>> updateTuitionFee(
            @Path("feeId") int feeId,
            @Body Map<String, Object> body
    );

    @DELETE("admin/tuition/{feeId}")
    Call<ApiResponse<Object>> deleteTuitionFee(@Path("feeId") int feeId);

    @PATCH("admin/tuition/{feeId}/reconcile")
    Call<ApiResponse<TuitionFee>> reconcileTuitionFee(
            @Path("feeId") int feeId,
            @Body Map<String, Object> body
    );

    @GET("admin/feedback")
    Call<ApiResponse<List<FeedbackRequest>>> getFeedbackRequests(@Query("status") String status);

    @PATCH("admin/feedback/{requestId}")
    Call<ApiResponse<FeedbackRequest>> replyFeedback(
            @Path("requestId") int requestId,
            @Body Map<String, Object> body
    );

    @GET("admin/exams")
    Call<ApiResponse<List<ExamSchedule>>> getExamSchedules(@Query("class_code") String classCode);

    @POST("admin/exams")
    Call<ApiResponse<ExamSchedule>> createExamSchedule(@Body Map<String, Object> body);

    @PUT("admin/exams/{examId}")
    Call<ApiResponse<ExamSchedule>> updateExamSchedule(
            @Path("examId") int examId,
            @Body Map<String, Object> body
    );

    @DELETE("admin/exams/{examId}")
    Call<ApiResponse<Object>> deleteExamSchedule(@Path("examId") int examId);
}
