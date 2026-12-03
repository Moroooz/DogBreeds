package com.example.dogbreeds.di

import android.content.Context
import androidx.room.Room
import com.example.dogbreeds.data.BreedRepository
import com.example.dogbreeds.data.local.AppDatabase
import com.example.dogbreeds.data.local.LocalDataSource
import com.example.dogbreeds.data.remote.DogApiService
import com.example.dogbreeds.data.remote.RemoteDataSource
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AppDependencies {
    lateinit var repository: BreedRepository
        private set
    private const val API_KEY = "DEMO-API-KEY"

    fun init(context: Context) {
        val db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "dog_breeds.db"
        ).build()

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("x-api-key", API_KEY)
                    .build()
                chain.proceed(request)
            }
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.thedogapi.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val apiService = retrofit.create(DogApiService::class.java)
        repository = BreedRepository(
            remote = RemoteDataSource(apiService),
            local = LocalDataSource(db.breedDao())
        )
    }
}
