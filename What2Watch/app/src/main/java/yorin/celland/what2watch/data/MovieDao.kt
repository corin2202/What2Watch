package yorin.celland.what2watch.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import yorin.celland.what2watch.model.Movie


@Dao
interface MovieDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: Movie)

    @Update
    suspend fun update(movie: Movie)

    @Delete
    suspend fun delete(movie: Movie)

    @Query("SELECT * from mymovies WHERE id = :id")
    fun getMovie(id: Int): Flow<Movie>

    @Query("SELECT * from mymovies ORDER BY title ASC")
    fun getAllMovies(): Flow<List<Movie>>


    @Query("SELECT * from mymovies WHERE watched = 1")
    fun getReviewedMovies(): Flow<List<Movie>>

}