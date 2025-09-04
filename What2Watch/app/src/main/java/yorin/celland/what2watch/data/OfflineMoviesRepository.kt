package yorin.celland.what2watch.data

import kotlinx.coroutines.flow.Flow
import yorin.celland.what2watch.model.Movie

class OfflineMoviesRepository(private val movieDao: MovieDao) : MoviesRepository{

    override fun getAllMoviesStream(): Flow<List<Movie>> = movieDao.getAllMovies()

    override fun getMovieStream(id: Int): Flow<Movie?> = movieDao.getMovie(id)

    override fun getReviewedMovies(): Flow<List<Movie>> = movieDao.getReviewedMovies()

    override suspend fun insertMovie(movie: Movie) = movieDao.insert(movie)

    override suspend fun deleteMovie(movie: Movie) = movieDao.delete(movie)

    override suspend fun updateMovie(movie: Movie) = movieDao.update(movie)
}