package id.my.andrianation.movie.data.retrofit

import com.pierfrancescosoffritti.androidyoutubeplayer.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.jvm.java

class NoConnectionException : Exception("No network connection")
class InternetUnreachableException(cause: Throwable? = null) : Exception("Internet unreachable", cause)
class ApiConfig {
    companion object {
        private const val BASE_URL = "https://api.themoviedb.org/3/"

        // TODO(user): isi token. Kosong = header Authorization tidak dikirim.
        private const val AUTH_TOKEN = "******"

        private const val TIMEOUT_SECONDS = 30L

        fun getApiService(): ApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
//                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
//                else HttpLoggingInterceptor.Level.NONE
                redactHeader("Authorization")
            }
            val authInterceptor = Interceptor { chain ->
                val request = chain.request().newBuilder().apply {
                    if (AUTH_TOKEN.isNotBlank()) addHeader("Authorization", "Bearer $AUTH_TOKEN")
                }.build()
                chain.proceed(request)
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
                .create(ApiService::class.java)
        }
    }
}