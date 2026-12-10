package com.vald3nir.cici.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sensors")
internal data class SensorEntity(
    @PrimaryKey
    @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "alias") val alias: String? = null,
    @ColumnInfo(name = "enabled") val enabled: Boolean? = null,
    @ColumnInfo(name = "type") val type: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String? = null,
    @ColumnInfo(name = "ip") val ip: String? = null,
    @ColumnInfo(name = "mac") val mac: String? = null,
    @ColumnInfo(name = "update_at") val updateAt: String? = null,
    @ColumnInfo(name = "wifi") val wifi: String? = null,
    @ColumnInfo(name = "wifi_quality") val wifiQuality: String? = null
)

@Dao
internal interface SensorDao {

    @Query("SELECT NOT EXISTS(SELECT 1 FROM sensors)")
    suspend fun isEmpty(): Boolean

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(entity: SensorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<SensorEntity>)

    @Query("DELETE FROM sensors")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearAndInsertAll(entities: List<SensorEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query("SELECT * FROM sensors WHERE enabled = 1 ORDER BY alias ASC")
    fun getSensors(): Flow<List<SensorEntity>>

    @Query("SELECT * FROM sensors WHERE sensor_id = :sensorId")
    fun getSensor(sensorId: String): Flow<SensorEntity>

    @Query("SELECT sensor_id FROM sensors WHERE type = 'solar' and enabled = 1")
    suspend fun getSolarSensorId(): String?

    @Query("SELECT * FROM sensors WHERE type = 'solar' and enabled = 1")
    fun getSolarSensorsFlow(): Flow<List<SensorEntity>>

    @Query("SELECT * FROM sensors WHERE type = 'water' and enabled = 1")
    fun getWaterSensorsFlow(): Flow<List<SensorEntity>>

    @Query("SELECT * FROM sensors WHERE type = 'energy' and enabled = 1")
    fun getEnergySensorsFlow(): Flow<List<SensorEntity>>
}