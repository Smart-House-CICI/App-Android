package com.vald3nir.cici.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "climate", primaryKeys = ["sensor_id", "date"])
internal data class ClimateEntity(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "humidity") val humidity: Double,
    @ColumnInfo(name = "temperature") val temperature: Double,
)

internal data class ClimateHourly(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "humidity") val humidity: Double,
    @ColumnInfo(name = "temperature") val temperature: Double,
)

@Dao
internal interface ClimateDao {

    @Query("SELECT NOT EXISTS(SELECT 1 FROM climate)")
    suspend fun isEmpty(): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ClimateEntity>)

    @Query("DELETE FROM climate")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearAndInsertAll(entities: List<ClimateEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query(
        """
        SELECT 
            sensor_id,
            SUBSTR(date, 12, 5) AS date,
            humidity,
            temperature
        FROM climate
        WHERE date LIKE :date || '%'
        ORDER BY date ASC
        """
    )
    fun loadClimateLast24Hours(date: String): Flow<List<ClimateHourly>>
}