package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import com.example.data.model.ReciterInfo
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlQuranResponse<T>(
    val code: Int,
    val status: String,
    val data: T?
)

@JsonClass(generateAdapter = true)
data class RemoteSurahData(
    val number: Int,
    val name: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val revelationType: String?,
    val ayahs: List<RemoteAyah>
)

@JsonClass(generateAdapter = true)
data class RemoteAyah(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int = 1,
    val page: Int = 1
)

@JsonClass(generateAdapter = true)
data class RemoteSearchData(
    val count: Int = 0,
    val matches: List<RemoteSearchMatch> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RemoteSearchMatch(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: RemoteMatchSurah?
)

@JsonClass(generateAdapter = true)
data class RemoteMatchSurah(
    val number: Int,
    val name: String,
    val englishName: String
)

interface AlQuranApiService {
    @GET("surah/{surahNumber}/{edition}")
    suspend fun getSurah(
        @Path("surahNumber") surahNumber: Int,
        @Path("edition") edition: String
    ): AlQuranResponse<RemoteSurahData>

    @GET("search/{keyword}/all/quran-simple-clean")
    suspend fun searchQuran(
        @Path("keyword") keyword: String
    ): AlQuranResponse<RemoteSearchData>
}

object AlQuranNetwork {
    private const val BASE_URL = "https://api.alquran.cloud/v1/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    val api: AlQuranApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }

    fun surahAudioUrls(reciter: ReciterInfo, surahNumber: Int): List<String> {
        val s = surahNumber.toString().padStart(3, '0')
        return listOf(
            "https://download.quranicaudio.com/quran/${reciter.quranicAudioFolder}/$s.mp3",
            "https://cdn.mp3quran.net/audio/${reciter.mp3QuranFolder}/$s.mp3",
            surahAudioUrl(reciter.cdnFolder, surahNumber)
        ).distinct()
    }

    fun ayahAudioUrls(
        reciter: ReciterInfo,
        surahNumber: Int,
        ayahNumber: Int,
        globalAyahNumber: Int
    ): List<String> {
        return listOf(
            everyAyahUrl(reciter.everyAyahFolder, surahNumber, ayahNumber),
            ayahAudioUrl(reciter.cdnFolder, globalAyahNumber)
        ).distinct()
    }

    fun surahAudioUrl(reciterCdnFolder: String, surahNumber: Int): String {
        return "https://cdn.islamic.network/quran/audio-surah/128/$reciterCdnFolder/$surahNumber.mp3"
    }

    fun ayahAudioUrl(reciterCdnFolder: String, globalAyahNumber: Int): String {
        return "https://cdn.islamic.network/quran/audio/128/$reciterCdnFolder/$globalAyahNumber.mp3"
    }

    fun everyAyahUrl(everyAyahFolder: String, surahNumber: Int, ayahNumber: Int): String {
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$everyAyahFolder/$s$a.mp3"
    }
}
