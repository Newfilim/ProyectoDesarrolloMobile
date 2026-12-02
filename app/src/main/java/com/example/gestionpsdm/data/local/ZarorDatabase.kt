package com.example.gestionpsdm.data.local

import android.content.Context
import androidx.room.*

@Entity(tableName = "instantaneas", primaryKeys = ["cuenta", "rol", "recurso"])
data class Instantanea(val cuenta: String, val rol: String, val recurso: String, val actualizado: Long, val contenido: String)

@Dao
interface CacheDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun reemplazar(datos: Instantanea)

    @Query("SELECT * FROM instantaneas WHERE cuenta = :cuenta AND rol = :rol AND recurso = :recurso")
    suspend fun leer(cuenta: String, rol: String, recurso: String): Instantanea?

    @Query("DELETE FROM instantaneas WHERE cuenta = :cuenta AND rol = :rol AND recurso = :recurso")
    suspend fun retirar(cuenta: String, rol: String, recurso: String)
}

@Database(entities = [Instantanea::class], version = 1, exportSchema = false)
abstract class ZarorDatabase : RoomDatabase() {
    abstract fun cache(): CacheDao
    companion object {
        @Volatile private var instancia: ZarorDatabase? = null
        fun obtenerDatabase(context: Context): ZarorDatabase = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(context.applicationContext, ZarorDatabase::class.java, "zaror_cache_ea3.db")
                .build().also { instancia = it }
        }
    }
}
