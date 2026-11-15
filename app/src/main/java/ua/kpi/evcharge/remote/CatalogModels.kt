package ua.kpi.evcharge.remote

import retrofit2.http.GET

data class RemotePort(
    val name: String,
    val connector: String,
    val maxPowerKw: Double,
    val status: String
)

data class RemoteStation(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerKwh: Double,
    val ports: List<RemotePort>
)

interface StationCatalogApi {
    @GET("stations")
    suspend fun stations(): List<RemoteStation>
}

object CatalogMerge {
    fun missing(localNames: Set<String>, remote: List<RemoteStation>): List<RemoteStation> {
        return remote.filter { it.name.isNotBlank() && it.name !in localNames }
    }
}
