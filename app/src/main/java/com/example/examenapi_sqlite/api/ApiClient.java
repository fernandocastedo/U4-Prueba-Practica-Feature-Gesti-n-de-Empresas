package com.example.examenapi_sqlite.api;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://apijobs.somee.com/api/Empresas";
    private static Retrofit retrofit = null;
    private static OkHttpClient okHttpClient = null;

    // CookieJar para manejar las cookies de sesión
    private static final SimpleCookieJar cookieJar = new SimpleCookieJar();

    private static OkHttpClient getOkHttpClient() {
        if (okHttpClient == null) {
            // Interceptor para logging (útil para debug)
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS) // Timeout para conectar
                    .readTimeout(30, TimeUnit.SECONDS) // Timeout para leer respuesta
                    .writeTimeout(30, TimeUnit.SECONDS) // Timeout para escribir
                    .cookieJar(cookieJar) // Manejar cookies de sesión
                    .addInterceptor(loggingInterceptor) // Logging para debug
                    .retryOnConnectionFailure(true) // Reintentar en caso de fallo de conexión
                    .build();
        }
        return okHttpClient;
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    
    public static void setBaseUrl(String baseUrl) {
        retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(getOkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
    
    // Limpiar cookies (útil para logout)
    public static void clearCookies() {
        cookieJar.clear();
    }
    
    // Clase interna para manejar cookies
    private static class SimpleCookieJar implements CookieJar {
        private final List<Cookie> cookies = new ArrayList<>();

        @Override
        public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
            this.cookies.clear();
            this.cookies.addAll(cookies);
        }

        @Override
        public List<Cookie> loadForRequest(HttpUrl url) {
            return cookies;
        }
        
        public void clear() {
            this.cookies.clear();
        }
    }
}

