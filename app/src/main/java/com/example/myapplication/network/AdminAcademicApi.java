package com.example.myapplication.network;

import com.example.myapplication.model.Admin;
import com.example.myapplication.model.ApiResponse;
import com.example.myapplication.model.ClassInfo;
import com.example.myapplication.model.Grade;
import com.example.myapplication.model.Student;
import com.example.myapplication.model.Subject;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Member 2 (feat/admin-academic): Admin login, Student CRUD, Grade CRUD, Classes/Subjects dropdowns.
 */
public interface AdminAcademicApi {

    @POST("admin/login")
    Call<ApiResponse<Admin>> login(@Body Map<String, String> credentials);

    @GET("admin/students")
    Call<ApiResponse<List<Student>>> getStudents(@Query("q") String keyword);

    @POST("admin/students")
    Call<ApiResponse<Student>> createStudent(@Body Student student);

    @PUT("admin/students/{studentCode}")
    Call<ApiResponse<Student>> updateStudent(
            @Path("studentCode") String studentCode,
            @Body Student student
    );

    @DELETE("admin/students/{studentCode}")
    Call<ApiResponse<Object>> deleteStudent(@Path("studentCode") String studentCode);

    @GET("admin/grades")
    Call<ApiResponse<List<Grade>>> getGrades(@Query("student_code") String studentCode);

    @POST("admin/grades")
    Call<ApiResponse<Grade>> createGrade(@Body Map<String, Object> body);

    @PUT("admin/grades/{gradeId}")
    Call<ApiResponse<Grade>> updateGrade(
            @Path("gradeId") int gradeId,
            @Body Map<String, Object> body
    );

    @DELETE("admin/grades/{gradeId}")
    Call<ApiResponse<Object>> deleteGrade(@Path("gradeId") int gradeId);

    @GET("admin/classes")
    Call<ApiResponse<List<ClassInfo>>> getClasses();

    @GET("admin/subjects")
    Call<ApiResponse<List<Subject>>> getSubjects();
}
