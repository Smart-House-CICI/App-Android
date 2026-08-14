package com.vald3nir.cici.repository.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vald3nir.cici.BuildConfig
import com.vald3nir.cici.repository.database.dao.ClimateDao
import com.vald3nir.cici.repository.database.dao.ClimateEntity
import com.vald3nir.cici.repository.database.dao.EnergyDao
import com.vald3nir.cici.repository.database.dao.EnergyEntity
import com.vald3nir.cici.repository.database.dao.RealtimeDao
import com.vald3nir.cici.repository.database.dao.RealtimeEntity
import com.vald3nir.cici.repository.database.dao.SensorDao
import com.vald3nir.cici.repository.database.dao.SensorEntity
import com.vald3nir.cici.repository.database.dao.SolarDao
import com.vald3nir.cici.repository.database.dao.SolarEntity
import com.vald3nir.cici.repository.database.dao.WaterDao
import com.vald3nir.cici.repository.database.dao.WaterEntity

@Database(
    version = BuildConfig.DB_VERSION,
    exportSchema = false,
    entities = [
        RealtimeEntity::class,
        WaterEntity::class,
        ClimateEntity::class,
        SolarEntity::class,
        EnergyEntity::class,
        SensorEntity::class],
)
@TypeConverters(DatabaseConverters::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun getRealtimeDao(): RealtimeDao
    abstract fun getWaterDao(): WaterDao
    abstract fun getClimateDao(): ClimateDao
    abstract fun getSolarDao(): SolarDao
    abstract fun getEnergyDao(): EnergyDao
    abstract fun getSensorDao(): SensorDao
}
