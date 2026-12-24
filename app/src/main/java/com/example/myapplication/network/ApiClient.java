package com.example.myapplication.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    public static final String BASE_URL = "http://127.0.0.1:3000/api/";

    private static Retrofit retrofit;
    private static ClientApi clientApi;
    private static AdminAcademicApi adminAcademicApi;
    private static AdminFinanceApi adminFinanceApi;

    private ApiClient() {
    }

    public static synchronized Retrofit getRetrofit() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ClientApi getClientApi() {
        if (clientApi == null) {
            clientApi = getRetrofit().create(ClientApi.class);
        }
        return clientApi;
    }

    public static AdminAcademicApi getAdminAcademicApi() {
        if (adminAcademicApi == null) {
            adminAcademicApi = getRetrofit().create(AdminAcademicApi.class);
        }
        return adminAcademicApi;
    }

    public static AdminFinanceApi getAdminFinanceApi() {
        if (adminFinanceApi == null) {
            adminFinanceApi = getRetrofit().create(AdminFinanceApi.class);
        }
        return adminFinanceApi;
    }
}
