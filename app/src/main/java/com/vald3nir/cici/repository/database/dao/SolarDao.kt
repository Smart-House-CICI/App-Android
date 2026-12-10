package com.vald3nir.cici.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "solar", primaryKeys = ["sensor_id", "date"])
internal data class SolarEntity(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "power") val power: Double,
)

data class SolarTotalResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val year: String, // Ano extraído (ex: "2026")
    val power: Double
)

data class SolarYearlyResult(
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    val month: String, // Mês extraído (ex: "01", "12")
    val power: Double
)

// --------------------------------------------------------

@Dao
internal interface SolarDao {

    @Query("SELECT NOT EXISTS(SELECT 1 FROM solar)")
    suspend fun isEmpty(): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<SolarEntity>)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAll(entities: List<SolarEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SolarEntity)

    @Query("DELETE FROM solar")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearAndInsertAll(entities: List<SolarEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query(
        """
        SELECT sensor_id, substr(date, 1, 4) AS year, SUM(power) AS power
        FROM solar 
        WHERE sensor_id = :sensorId
        GROUP BY year 
        ORDER BY year ASC
    """
    )
    fun loadSolarTotal(sensorId: String): Flow<List<SolarTotalResult>>

    @Query(
        """
        SELECT sensor_id, substr(date, 6, 2) AS month, SUM(power) AS power
        FROM solar 
        WHERE date LIKE :year || '%' AND sensor_id = :sensorId
        GROUP BY month 
        ORDER BY month ASC
    """
    )
    fun loadSolarYearly(sensorId: String, year: String): Flow<List<SolarYearlyResult>>

    @Query("SELECT * FROM solar WHERE sensor_id = :sensorId AND date LIKE :yearMonth || '%' ORDER BY date ASC")
    fun loadSolarMonthly(sensorId: String, yearMonth: String): Flow<List<SolarEntity>>
}