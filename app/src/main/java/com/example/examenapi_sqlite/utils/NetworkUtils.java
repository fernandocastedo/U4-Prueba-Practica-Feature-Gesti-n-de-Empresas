package com.example.examenapi_sqlite.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.example.examenapi_sqlite.api.ApiClient;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Call;

public class NetworkUtils {
    
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = 
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }
        
        NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }
    
    public static boolean isApiAvailable() {
        try {
            // Intentar hacer un ping simple a la API con timeout más corto
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(3, TimeUnit.SECONDS)
                    .readTimeout(3, TimeUnit.SECONDS)
                    .build();
            
            String baseUrl = "http://apijobs.somee.com/api/";
            Request request = new Request.Builder()
                    .url(baseUrl + "auth/current-user")
                    .head() // HEAD request es más rápido que GET
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                // Si obtenemos cualquier respuesta (incluso 401), significa que la API está disponible
                return response.code() >= 200 && response.code() < 500;
            }
        } catch (Exception e) {
            // Si hay excepción (timeout, conexión, etc.), asumimos que la API no está disponible
            android.util.Log.d("NetworkUtils", "API no disponible: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean checkApiAvailability() {
        // Método más simple: intentar crear un servicio y verificar
        try {
            AuthService authService = ApiClient.getClient().create(AuthService.class);
            Call<?> call = authService.getCurrentUser();
            // No ejecutamos la llamada, solo verificamos que se puede crear
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public static boolean isOnline(Context context) {
        // Verificar primero si hay conexión de red
        if (!isNetworkAvailable(context)) {
            return false;
        }
        
        // Si hay red, asumimos que la API está disponible
        // La verificación real se hará cuando se intente usar la API
        // Esto evita timeouts innecesarios que bloqueen el login
        return true;
    }
}

