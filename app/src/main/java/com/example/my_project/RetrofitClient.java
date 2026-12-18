package com.example.my_project;

import android.content.Context;
import android.content.SharedPreferences;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2/myapi/";

    private static ApiService api;
    private static SharedPreferences prefs;

    public static void init(Context context) {
        if (prefs == null) {
            prefs = context.getApplicationContext()
                    .getSharedPreferences("user", Context.MODE_PRIVATE);
        }
    }

    public static ApiService getApi() {
        if (api == null) {
            api = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(new OkHttpClient.Builder()
                            .addInterceptor(chain -> {
                                String token = prefs != null
                                        ? prefs.getString("token", "") : "";
                                return chain.proceed(chain.request().newBuilder()
                                        .header("X-Auth-Token", token)
                                        .build());
                            })
                            .build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }
}