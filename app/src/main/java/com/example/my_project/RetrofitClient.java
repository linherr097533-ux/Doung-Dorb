package com.example.my_project;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static volatile ApiService api;
    private static volatile SharedPreferences prefs;

    public static void init(Context context) {
        if (prefs == null) {
            synchronized (RetrofitClient.class) {
                if (prefs == null) {
                    prefs = context.getApplicationContext()
                            .getSharedPreferences("user", Context.MODE_PRIVATE);
                }
            }
        }
    }

    public static void clearSession(Context context) {
        context.getApplicationContext()
                .getSharedPreferences("user", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }

    public static String extractErrorMessage(Response<?> response, String fallback) {
        if (response == null) {
            return fallback;
        }
        try (ResponseBody errorBody = response.errorBody()) {
            if (errorBody != null) {
                String body = errorBody.string().trim();
                if (!body.isEmpty()) {
                    JSONObject obj = new JSONObject(body);
                    String msg = obj.optString("message", "");
                    if (!msg.isEmpty()) {
                        return msg;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    public static ApiService getApi() {
        ApiService local = api;
        if (local == null) {
            synchronized (RetrofitClient.class) {
                local = api;
                if (local == null) {
                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(20, TimeUnit.SECONDS)
                            .writeTimeout(20, TimeUnit.SECONDS)
                            .addInterceptor(chain -> {
                                SharedPreferences currentPrefs = prefs;
                                String token = currentPrefs != null
                                        ? currentPrefs.getString("token", "")
                                        : "";
                                Request original = chain.request();
                                Request.Builder req = original.newBuilder();
                                String path = original.url().encodedPath();
                                boolean isAuthEndpoint = path.endsWith("/teacher_login.php")
                                        || path.endsWith("/student_login.php")
                                        || path.endsWith("/login.php");
                                String trimmed = token.trim();
                                if (!isAuthEndpoint && !trimmed.isEmpty()) {
                                    if (original.header("Authorization") == null) {
                                        req.header("Authorization", "Bearer " + trimmed);
                                    }
                                    if (original.header("X-Auth-Token") == null) {
                                        req.header("X-Auth-Token", trimmed);
                                    }
                                }
                                return chain.proceed(req.build());
                            })
                            .build();

                    local = new Retrofit.Builder()
                            .baseUrl(BuildConfig.API_BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(ApiService.class);
                    api = local;
                }
            }
        }
        return local;
    }
}
