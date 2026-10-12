package ua.kpi.evcharge.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import ua.kpi.evcharge.domain.SessionState
import ua.kpi.evcharge.domain.StationStatus

class StationRepository(private val db: AppDatabase) {
    private val stations = db.stationDao()
    private val sessions = db.sessionDao()

    fun observeStations(): Flow<List<ChargingStation>> = stations.observeAll()
    fun observeStation(id: Long): Flow<ChargingStation?> = stations.observeById(id)
    fun observeSessions(): Flow<List<ChargingSession>> = sessions.observeAll()
    fun observeActive(): Flow<ChargingSession?> = sessions.observeActive()

    suspend fun getStation(id: Long): ChargingStation? = stations.getById(id)
    suspend fun getActive(): ChargingSession? = sessions.getActive()

    suspend fun seedIfEmpty() {
        if (stations.count() > 0) return
        val demo = listOf(
            ChargingStation(
                name = "КПІ, корпус 1",
                address = "Берестейський проспект, 37",
                connector = "Type 2",
                maxPowerKw = 22.0,
                pricePerKwh = 8.90,
                status = StationStatus.FREE,
                availablePorts = 2
            ),
            ChargingStation(
                name = "Ocean Plaza",
                address = "вул. Антоновича, 176",
                connector = "CCS",
                maxPowerKw = 150.0,
                pricePerKwh = 15.40,
                status = StationStatus.BUSY,
                availablePorts = 1
            ),
            ChargingStation(
                name = "Лівобережна",
                address = "вул. Микільсько-Слобідська, 2",
                connector = "CHAdeMO",
                maxPowerKw = 50.0,
                pricePerKwh = 12.20,
                status = StationStatus.FREE,
                availablePorts = 2
            ),
            ChargingStation(
                name = "Академмістечко",
                address = "просп. Академіка Палладіна, 16",
                connector = "Type 2",
                maxPowerKw = 11.0,
                pricePerKwh = 7.50,
                status = StationStatus.FAULT,
                availablePorts = 0
            )
        )
        demo.forEach { stations.insert(it) }
    }

    suspend fun saveStation(station: ChargingStation) {
        if (station.id == 0L) stations.insert(station) else stations.update(station)
    }

    suspend fun deleteStation(station: ChargingStation) {
        stations.delete(station)
    }

    suspend fun startSession(station: ChargingStation, startSoc: Int, targetSoc: Int, batteryKwh: Double): Long {
        return db.withTransaction {
            val id = sessions.insert(
                ChargingSession(
                    stationId = station.id,
                    startedAt = System.currentTimeMillis(),
                    startSoc = startSoc,
                    targetSoc = targetSoc,
                    batteryKwh = batteryKwh,
                    state = SessionState.ACTIVE
                )
            )
            stations.update(station.copy(status = StationStatus.CHARGING))
            id
        }
    }

    suspend fun updateSession(session: ChargingSession) {
        sessions.update(session)
    }

    suspend fun finishSession(session: ChargingSession, nextStatus: String) {
        db.withTransaction {
            sessions.update(session)
            val station = stations.getById(session.stationId) ?: return@withTransaction
            stations.update(station.copy(status = nextStatus))
        }
    }
}
