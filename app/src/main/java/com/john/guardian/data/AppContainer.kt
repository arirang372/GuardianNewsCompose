package com.john.guardian.data

import android.util.Log
import com.john.guardian.BuildConfig
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File


interface AppContainer {
    val repository: GuardianNewsRepository
}

class AppDataContainer(private val cacheDir: File) : AppContainer {
    override val repository: GuardianNewsRepository by lazy {
        GuardianNewsRepository(retrofitService)
    }

    private val logger = HttpLoggingInterceptor { Log.d("API", it) }.apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // The API answers with max-age=0, which would disable caching.
    private val cacheResponses = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        if (response.isSuccessful) {
            response.newBuilder()
                .header("Cache-Control", "private, max-age=$CACHE_SECONDS")
                .build()
        } else {
            response
        }
    }

    private val retrofitService: GuardianNewsService by lazy {
        Retrofit.Builder().baseUrl(BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .cache(Cache(File(cacheDir, "http"), CACHE_SIZE_BYTES))
                    .addInterceptor(logger)
                    .addNetworkInterceptor(cacheResponses)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GuardianNewsService::class.java)
    }

    companion object {
        private const val BASE_URL = "https://content.guardianapis.com"
        private const val CACHE_SIZE_BYTES = 10L * 1024 * 1024
        private const val CACHE_SECONDS = 5 * 60
    }
}
