package com.vald3nir.cici.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "realtime")
internal data class RealtimeEntity(
    @PrimaryKey @ColumnInfo(name = "sensor_id") val sensorId: String,
    @ColumnInfo(name = "alias") var alias: String? = null,
    @ColumnInfo(name = "is_online") var isOnline: Boolean = false,
    @ColumnInfo(name = "humidity") val humidity: Double?,
    @ColumnInfo(name = "temperature") val temperature: Double?,
    @ColumnInfo(name = "power") val power: Double? = null,
    @ColumnInfo(name = "distance") val distance: Double? = null,
    @ColumnInfo(name = "level") val level: Double? = null,
)

@Dao
internal interface RealtimeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<RealtimeEntity>)

    @Query("DELETE FROM realtime")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearAndInsertAll(entities: List<RealtimeEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query("SELECT * FROM realtime ORDER BY alias ASC")
    fun getObserver(): Flow<List<RealtimeEntity>>

    @Query("SELECT * FROM realtime WHERE is_online = 0 ORDER BY alias ASC")
    fun getObserverSensorsOffline(): Flow<List<RealtimeEntity>>
}