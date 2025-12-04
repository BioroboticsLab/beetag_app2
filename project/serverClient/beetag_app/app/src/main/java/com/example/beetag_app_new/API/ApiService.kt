package com.example.beetag_app_new.API

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part


const val BASE_URL = "http://10.0.2.2:8000"


private val client: OkHttpClient =
    OkHttpClient.Builder().addInterceptor { chain ->
        val newRequest: Request = chain.request().newBuilder()
            .build()
        chain.proceed(newRequest)
    }.build()


private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

fun retrofitBuilder(url : String) : Retrofit{
    return Retrofit.Builder()
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .baseUrl(url)
        .build()
}


interface ApiService {
    @Multipart
    @POST("decode/save")
    suspend fun uploadAndGetTags(
        @Part fileBodyPart : MultipartBody.Part
    ) : ApiResponse

    @Multipart
    @POST("decode/nosave")
    suspend fun uploadAndGetTagsNoSave(
        @Part fileBodyPart : MultipartBody.Part
    ) : ApiResponse
}

class BeeApi {
    companion object {
        var url: String = BASE_URL
        private set

        private var _retrofitService: ApiService? = null
        val retrofitService: ApiService
            get() {
                if (_retrofitService == null) {
                    _retrofitService = createService()
                }
                return _retrofitService!!
            }

        fun setUrl(newUrl: String) {
            url = newUrl
            _retrofitService = createService() // Reinitialisiere Retrofit
        }

        private fun createService(): ApiService {
            return retrofitBuilder(url).create(ApiService::class.java)
        }
    }
}