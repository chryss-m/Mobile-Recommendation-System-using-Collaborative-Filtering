package com.chrysoula.front_thesis.net;

import android.os.Build;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class ApiClient {

    private static ApiService service;
    private static final String BASE_URL = "http://192.168.2.10:8080/";
    private ApiClient() {
    }

    public static ApiService get() {
        if (service == null) {

            HttpLoggingInterceptor log = new HttpLoggingInterceptor();   //logging interceptor for http requests/responses
            log.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient http = new OkHttpClient.Builder()
                    .addInterceptor(log)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .build();


            GsonBuilder gsonBuilder = new GsonBuilder();


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                gsonBuilder.registerTypeAdapter(OffsetDateTime.class, new OffsetDateTimeAdapter());
            }

            Gson gson = gsonBuilder.create();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("http://192.168.2.2:8080/")   //backend -->LAN
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();

            service = retrofit.create(ApiService.class);
        }
        return service;
    }
}
