package com.vald3nir.cici.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "water", primaryKeys = ["sensor_id", "date"])
internal data class WaterEntity(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "consumption") val consumption: Double,
)

internal data class WaterTotalResult(
    @ColumnInfo(name = "year") val year: String,
    @ColumnInfo(name = "consumption") val consumption: Double,
)

internal data class WaterYearlyResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val month: String, // Mês extraído (ex: "01", "12")
    @ColumnInfo(name = "consumption") val consumption: Double,
)

@Dao
internal interface WaterDao {

    @Query("SELECT NOT EXISTS(SELECT 1 FROM water)")
    suspend fun isEmpty(): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<WaterEntity>): List<Long>

    @Query("DELETE FROM water")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearAndInsertAll(entities: List<WaterEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query(
        """
        SELECT sensor_id, substr(date, 1, 4) AS year, SUM(consumption) AS consumption
        FROM water
        WHERE sensor_id = :sensorId
        GROUP BY year 
        ORDER BY year ASC
        """
    )
    fun loadWaterTotal(sensorId: String): Flow<List<WaterTotalResult>>

    @Query(
        """
        SELECT sensor_id, substr(date, 6, 2) AS month, SUM(consumption) AS consumption
        FROM water
        WHERE date LIKE :year || '%' AND sensor_id = :sensorId
        GROUP BY month 
        ORDER BY month ASC
    """
    )
    fun loadWaterYearly(sensorId: String, year: String): Flow<List<WaterYearlyResult>>

    @Query(
        """
        SELECT *
        FROM (
            SELECT *
            FROM water
            WHERE sensor_id = :sensorId
            ORDER BY date DESC
            LIMIT 7
        )
        ORDER BY date ASC
        """
    )
    fun loadWaterLast7Days(sensorId: String): Flow<List<WaterEntity>>
}