package com.example.doggallery


import android.content.Context
import androidx.room.Room
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
object AppDependencies {
    private lateinit var repo: BreedRepository

    @Synchronized
    fun repository(context: Context): BreedRepository {
        if (::repo.isInitialized) return repo
        val db = Room.databaseBuilder(
            context.applicationContext, BreedsDb::class.java, "dogs.db"
        ).build()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                val key = BuildConfig.DOG_API_KEY.trim()
                if (key.isNotEmpty()) request.header("x-api-key", key)
                chain.proceed(request.build())
            }.build()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory()).build()
        val api = Retrofit.Builder()
            .baseUrl("https://api.thedogapi.com/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build().create(DogApi::class.java)
        repo = BreedRepository(
            LocalDataSource(db.breeds()), RemoteDataSource(api)
        )
        return repo
    }
}
