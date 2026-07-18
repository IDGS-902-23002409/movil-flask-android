package com.example.biblioteca.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton que configura Retrofit con Gson y timeouts cortos
 * para poder detectar cuando el servidor Flask no responde.
 *
 * 10.0.2.2 es la IP con la que el emulador de Android accede al
 * localhost de la máquina de desarrollo. Si se prueba en un
 * dispositivo físico, cambiarla por la IP local de la PC
 * (ej. http://192.168.1.100:5000/).
 */
object RetrofitClient {

    // Emulador Android:      "http://10.0.2.2:5000/"
    //    private const val BASE_URL = "http://10.128.235.229:5000/"
    // Teléfono físico (misma red Wi-Fi que la PC): IP local de la PC
    private const val BASE_URL = "http://10.128.235.229:5000/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val api: LibroApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LibroApiService::class.java)
    }
}
