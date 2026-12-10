package com.vald3nir.cici.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "energy", primaryKeys = ["sensor_id", "date"])
internal data class EnergyEntity(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "power") val power: Double?,
)

data class EnergyTotalResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val year: String, // Ano extraído (ex: "2026")
    val power: Double
)

data class EnergyYearlyResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val month: String, // Mês extraído (ex: "01", "12")
    val power: Double
)

data class EnergyHourlyResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val hour: String, // Ex: "14:00"
    val power: Double
)

data class EnergyDailyResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val day: String, // Ex: "2026-11-27"
    val power: Double
)


@Dao
internal interface EnergyDao {

    @Query("SELECT NOT EXISTS(SELECT 1 FROM energy)")
    suspend fun isEmpty(): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<EnergyEntity>)

    @Query("DELETE FROM energy")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearAndInsertAll(entities: List<EnergyEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query(
        """
        SELECT sensor_id, substr(date, 1, 4) AS year, SUM(power) AS power
        FROM energy 
        WHERE sensor_id = :sensorId
        GROUP BY year 
        ORDER BY year ASC
    """
    )
    fun loadEnergyTotal(sensorId: String): Flow<List<EnergyTotalResult>>

    @Query(
        """
        SELECT sensor_id, substr(date, 6, 2) AS month, SUM(power) AS power
        FROM energy 
        WHERE date LIKE :year || '%' AND sensor_id = :sensorId
        GROUP BY month 
        ORDER BY month ASC
    """
    )
    fun loadEnergyYearly(sensorId: String, year: String): Flow<List<EnergyYearlyResult>>

    @Query(
        """
        SELECT sensor_id, strftime('%H:00', substr(date, 1, 19)) AS hour, COALESCE(SUM(power), 0.0) AS power
        FROM energy
        WHERE sensor_id = :sensorId AND datetime(substr(date, 1, 19)) >= datetime('now', '-24 hours')
        GROUP BY strftime('%Y-%m-%d %H:00', substr(date, 1, 19))
        ORDER BY strftime('%Y-%m-%d %H:00', substr(date, 1, 19)) ASC
    """
    )
    fun loadEnergyLast24Hours(sensorId: String): Flow<List<EnergyHourlyResult>>

    @Query(
        """
        SELECT sensor_id, strftime('%Y-%m-%d', substr(date, 1, 19)) AS day, COALESCE(SUM(power), 0.0) AS power
        FROM energy
        WHERE sensor_id = :sensorId AND datetime(substr(date, 1, 19)) >= datetime('now', '-6 days')
        GROUP BY day
        ORDER BY day ASC
    """
    )
    fun loadEnergyLast7Days(sensorId: String): Flow<List<EnergyDailyResult>>
}