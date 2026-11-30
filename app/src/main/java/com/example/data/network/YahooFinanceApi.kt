package com.example.data.network

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class YahooChartResponse(
    val chart: YahooChartPayload? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartPayload(
    val result: List<YahooChartResult>? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartResult(
    val meta: YahooChartMeta? = null,
    val indicators: YahooIndicators? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartMeta(
    val symbol: String? = null,
    val currency: String? = null,
    val regularMarketPrice: Double? = null,
    val chartPreviousClose: Double? = null
)

@JsonClass(generateAdapter = true)
data class YahooIndicators(
    val quote: List<YahooQuoteSeries>? = null
)

@JsonClass(generateAdapter = true)
data class YahooQuoteSeries(
    val close: List<Double?>? = null
)

interface YahooFinanceApi {
    @GET("v8/finance/chart/{symbol}")
    suspend fun getChart(
        @Path("symbol") symbol: String,
        @Query("range") range: String = "1mo",
        @Query("interval") interval: String = "1d"
    ): YahooChartResponse

    companion object {
        private const val BASE_URL = "https://query1.finance.yahoo.com/"

        fun create(): YahooFinanceApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Pecunia/1.0")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(YahooFinanceApi::class.java)
        }
    }
}
