package id.my.andrianation.movie.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(movies: List<MovieEntity>)

    @Query("DELETE FROM movies")
    abstract suspend fun clearMovies()

    @Query("SELECT * FROM movies ORDER BY page ASC, position ASC")
    abstract suspend fun getMovies(): List<MovieEntity>

    @Query("SELECT MAX(page) FROM movies")
    abstract suspend fun getMaxPage(): Int?

    @Query("SELECT * FROM movies WHERE title LIKE :pattern ESCAPE '\\' ORDER BY page ASC, position ASC")
    abstract suspend fun search(pattern: String): List<MovieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertDetail(detail: MovieDetailEntity)

    @Query("SELECT * FROM movie_details WHERE id = :id")
    abstract suspend fun getDetail(id: Int): MovieDetailEntity?

    /** Page 1 must clear + insert atomically so the cache mirrors the last online session. */
    @Transaction
    open suspend fun replaceAll(movies: List<MovieEntity>) {
        clearMovies()
        insertAll(movies)
    }
}