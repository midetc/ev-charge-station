package ua.kpi.evcharge

import android.app.Application
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ua.kpi.evcharge.data.AppDatabase
import ua.kpi.evcharge.data.StationRepository
import ua.kpi.evcharge.remote.AssetCatalogInterceptor
import ua.kpi.evcharge.remote.StationCatalogApi

class EvApp : Application() {
    lateinit var repository: StationRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val json = assets.open("stations.json").bufferedReader().use { it.readText() }
        val client = OkHttpClient.Builder()
            .addInterceptor(AssetCatalogInterceptor(json))
            .build()
        val api = Retrofit.Builder()
            .baseUrl("https://catalog.local/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StationCatalogApi::class.java)
        repository = StationRepository(AppDatabase.build(this), api)
    }
}
