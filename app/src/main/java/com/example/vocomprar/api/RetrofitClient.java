package com.example.vocomprar.api;

import com.example.vocomprar.BuildConfig;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // A URL vem do local.properties (linha API_BASE_URL=http://SEU_IP:8080/), assim cada
    // pessoa do grupo usa o seu IP sem mexer no código nem brigar no Git.
    private static ApiService api;

    public static ApiService getApi() {
        if (api == null) {
            api = new Retrofit.Builder()
                    .baseUrl(BuildConfig.API_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }
}