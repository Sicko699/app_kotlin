package com.francesco.trackthat.caratteristiche.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.francesco.trackthat.caratteristiche.data.local.converter.SottocategoriaListConverter
import com.francesco.trackthat.caratteristiche.data.local.dao.*
import com.francesco.trackthat.caratteristiche.data.local.entity.*

/**
 * Database Room principale dell'applicazione TrackThat
 * Gestisce tutte le entità e le operazioni di persistenza locale
 */
@Database(
    entities = [
        TransazioneEntity::class,
        CategoriaEntity::class,
        ContoEntity::class,
        ProfiloUtenteEntity::class,
        ObiettivoRisparmioEntity::class,
        InvestimentoEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(SottocategoriaListConverter::class)
abstract class TrackThatDatabase : RoomDatabase() {
    
    abstract fun transazioneDao(): TransazioneDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun contoDao(): ContoDao
    abstract fun profiloUtenteDao(): ProfiloUtenteDao
    abstract fun obiettivoRisparmioDao(): ObiettivoRisparmioDao
    abstract fun investimentoDao(): InvestimentoDao
    
    companion object {
        @Volatile
        private var INSTANCE: TrackThatDatabase? = null
        
        /**
         * Ottiene l'istanza singleton del database
         * @param context Contesto dell'applicazione
         * @return Istanza del database TrackThat
         */
        fun getDatabase(context: Context): TrackThatDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TrackThatDatabase::class.java,
                    "track_that_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}