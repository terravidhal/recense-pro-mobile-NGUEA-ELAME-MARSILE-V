package com.recensepro.mobile.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton : une seule instance de Retrofit (et du client HTTP sous-jacent) pour toute
 * l'application, construite une fois au premier appel. Comparable a un module qui exporte
 * une instance axios deja configuree (baseURL, interceptors...) qu'on importe partout
 * plutot que d'en recreer une a chaque appel.
 *
 * 10.0.2.2 est une adresse speciale fournie par l'emulateur Android : elle redirige vers
 * "localhost" de la machine qui HEBERGE l'emulateur (ton PC Windows). Depuis l'emulateur,
 * "localhost" designerait l'emulateur lui-meme, pas ton PC — d'ou ce detour obligatoire.
 * Sur un telephone physique, il faudrait remplacer par l'adresse IP locale du PC (ex.
 * 192.168.1.x), les deux appareils devant etre sur le meme reseau Wi-Fi.
 */
public final class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2:8009/";

    private static ApiService apiService;

    private RetrofitClient() {
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }
}
