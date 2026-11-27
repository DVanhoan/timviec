package vku.recruitment.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableSharedFlow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vku.recruitment.BuildConfig
import vku.recruitment.data.source.remote.ApiService
import vku.recruitment.data.source.remote.AuthInterceptor
import vku.recruitment.utils.Constants.Koin
import vku.recruitment.utils.Constants.Network

/** HTTP stack: one OkHttp client and one Retrofit instance for the whole app. */
val networkModule = module {
    single(named(Koin.TOKEN_EXPIRED_EVENT)) { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }

    single<Gson> { GsonBuilder().create() }

    single {
        val expired = get<MutableSharedFlow<Unit>>(named(Koin.TOKEN_EXPIRED_EVENT))
        AuthInterceptor(session = get()) { expired.tryEmit(Unit) }
    }

    single {
        OkHttpClient.Builder()
            .connectTimeout(Network.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Network.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(Network.CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(get<AuthInterceptor>())
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                }
            }
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .build()
    }

    single<ApiService> { get<Retrofit>().create(ApiService::class.java) }
}
