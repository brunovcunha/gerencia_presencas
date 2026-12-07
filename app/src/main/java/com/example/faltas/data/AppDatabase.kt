package com.example.faltas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Participante::class, Reuniao::class, Falta::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun participanteDao(): ParticipanteDao
    abstract fun reuniaoDao(): ReuniaoDao
    abstract fun faltaDao(): FaltaDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun obter(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "faltas.db"
                ).build().also { instancia = it }
            }
    }
}
