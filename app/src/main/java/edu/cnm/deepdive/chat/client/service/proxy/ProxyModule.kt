package edu.cnm.deepdive.chat.client.service.proxy

import android.content.Context
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import edu.cnm.deepdive.chat.client.R
import edu.cnm.deepdive.chat.client.service.conversion.InstantStringConverter
import edu.cnm.deepdive.chat.client.service.conversion.UuidStringConverter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

@Module
@InstallIn(SingletonComponent::class)
class ProxyModule {
    @Provides
    fun provideMoshi(
        instantAdapter: InstantStringConverter,
        uuidAdapter: UuidStringConverter
    ): Moshi =
        Moshi.Builder()
            .add(instantAdapter)
            .add(uuidAdapter)
            .build()

    @Provides
    fun provideInterceptor(@ApplicationContext context: Context): HttpLoggingInterceptor{
        val loglevel= HttpLoggingInterceptor.Level.valueOf (context.getString(R.string.log_level).uppercase())
        return HttpLoggingInterceptor().setLevel(loglevel)
    }
    @Provides
    fun provideClient(interceptor: HttpLoggingInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .build()
}
