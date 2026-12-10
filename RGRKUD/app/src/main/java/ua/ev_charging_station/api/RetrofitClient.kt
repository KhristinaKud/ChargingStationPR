package ua.ev_charging_station.api

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ua.ev_charging_station.dataSources.AuthDataStore

//Retrofit для всього застосунку.
object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:5156/"
    @Volatile
    private var retrofit: Retrofit? = null

    fun getRetrofit(context: Context, authDataStore: AuthDataStore): Retrofit =
        retrofit ?: synchronized(this) {
            retrofit ?: Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(
                    OkHttpClient.Builder()
                        .addInterceptor(AuthInterceptor(authDataStore))
                        .addInterceptor(MockServerInterceptor(context))
                        .build()
                )
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .also { retrofit = it }
        }
}
