package com.example.myapplication.ui.admin_academic;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myapplication.model.ApiResponse;
import com.google.gson.Gson;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Package-private helpers for Retrofit error parsing and score formatting.
 */
final class ApiErrorUtils {

    private static final Gson GSON = new Gson();

    private ApiErrorUtils() {
    }

    @NonNull
    static String parseErrorMessage(@NonNull Response<?> response) {
        String fallback = "Lỗi kết nối máy chủ (HTTP " + response.code() + ")";
        try (ResponseBody errorBody = response.errorBody()) {
            if (errorBody == null) {
                return fallback;
            }
            String raw = errorBody.string();
            if (raw == null || raw.trim().isEmpty()) {
                return fallback;
            }
            ApiResponse<?> parsed = GSON.fromJson(raw, ApiResponse.class);
            if (parsed != null && parsed.getMessage() != null && !parsed.getMessage().trim().isEmpty()) {
                return parsed.getMessage().trim();
            }
        } catch (Exception ignored) {
            // Fall back to HTTP code message if error body is non-JSON or unreadable
        }
        return fallback;
    }

    @NonNull
    static String extractUnsuccessfulBodyMessage(@Nullable ApiResponse<?> body) {
        if (body != null && body.getMessage() != null && !body.getMessage().trim().isEmpty()) {
            return body.getMessage().trim();
        }
        return "Dữ liệu phản hồi không hợp lệ";
    }

    @NonNull
    static String formatFailureMessage(@NonNull Throwable t) {
        String detail = t.getLocalizedMessage();
        if (detail == null || detail.trim().isEmpty()) {
            return "Không thể kết nối máy chủ";
        }
        return "Không thể kết nối máy chủ: " + detail;
    }

    @NonNull
    static String formatScore(double score) {
        DecimalFormat formatter = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return formatter.format(score);
    }
}
