package com.example.myapplication.ui.admin_academic;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myapplication.model.Admin;

/**
 * Member 2 (feat/admin-academic): SharedPreferences session helper for Admin login state.
 */
public final class AdminSession {

    public static final String PREF_NAME = "admin_session";
    public static final String KEY_ADMIN_ID = "admin_id";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_FULL_NAME = "full_name";

    private AdminSession() {
    }

    private static SharedPreferences getPrefs(@NonNull Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveSession(@NonNull Context context, @Nullable Admin admin) {
        if (admin == null) {
            return;
        }
        getPrefs(context).edit()
                .putInt(KEY_ADMIN_ID, admin.getAdminId())
                .putString(KEY_USERNAME, admin.getUsername() != null ? admin.getUsername() : "")
                .putString(KEY_FULL_NAME, admin.getFullName() != null ? admin.getFullName() : "")
                .apply();
    }

    public static int getAdminId(@NonNull Context context) {
        return getPrefs(context).getInt(KEY_ADMIN_ID, -1);
    }

    @NonNull
    public static String getUsername(@NonNull Context context) {
        String value = getPrefs(context).getString(KEY_USERNAME, "");
        return value != null ? value : "";
    }

    @NonNull
    public static String getFullName(@NonNull Context context) {
        String value = getPrefs(context).getString(KEY_FULL_NAME, "");
        return value != null ? value : "";
    }

    public static boolean isLoggedIn(@NonNull Context context) {
        return getAdminId(context) > 0;
    }

    public static void clearSession(@NonNull Context context) {
        getPrefs(context).edit().clear().apply();
    }
}
