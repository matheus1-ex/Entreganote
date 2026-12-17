package com.delivery.entreganote.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.delivery.entreganote.data.local.dao.EntregaDao
import com.delivery.entreganote.data.EntregaEntity
import com.delivery.entreganote.data.local.dao.EntregadorDao
import com.delivery.entreganote.data.EntregadorEntity

@Database(
    entities = [
        EntregadorEntity::class,
        EntregaEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun entregadorDao(): EntregadorDao
    abstract fun entregaDao(): EntregaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun obterInstancia(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "entreganote.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
