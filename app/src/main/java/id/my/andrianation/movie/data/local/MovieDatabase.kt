package id.my.andrianation.movie.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MovieEntity::class, MovieDetailEntity::class], version = 1, exportSchema = false)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    companion object {
        @Volatile private var instance: MovieDatabase? = null

        fun getInstance(context: Context): MovieDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MovieDatabase::class.java, "movie.db")
                .fallbackToDestructiveMigration(true) // cache is disposable
                .build()
                .also { instance = it }
        }
    }
}