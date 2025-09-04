package yorin.celland.what2watch.data

import kotlinx.coroutines.flow.Flow
import yorin.celland.what2watch.model.Movie

interface MoviesRepository {

    /**
     * Retrieve all the movies from the the given data source.
     */
    fun getAllMoviesStream(): Flow<List<Movie>>

    /**
     * Retrieve an movie from the given data source that matches with the [id].
     */
    fun getMovieStream(id: Int): Flow<Movie?>


    fun getReviewedMovies(): Flow<List<Movie>>

    /**
     * Insert movie in the data source
     */
    suspend fun insertMovie(movie: Movie)

    /**
     * Delete movie from the data source
     */
    suspend fun deleteMovie(movie: Movie)

    /**
     * Update movie in the data source
     */
    suspend fun updateMovie(movie: Movie)



}