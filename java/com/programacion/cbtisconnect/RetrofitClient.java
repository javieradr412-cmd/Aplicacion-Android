package com.programacion.cbtisconnect;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Tu IP local exacta de la terminal de Flask
    // Cambiamos temporalmente a 10.0.2.2 para que el emulador conecte directo con tu PC
    private static final String BASE_URL = "http://192.168.20.117s:5000/";
    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create()) // Mapea los JSON de MongoDB automáticamente
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}