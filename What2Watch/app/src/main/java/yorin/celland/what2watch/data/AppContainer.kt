package yorin.celland.what2watch.data

import android.content.Context
import yorin.celland.what2watch.model.Movie

/**
 * App container for Dependency injection.
 */
interface AppContainer {
    val moviesRepository: MoviesRepository
}


class AppDataContainer(private val context: Context) : AppContainer {
    /**
     * Implementation for [ItemsRepository]
     */
    override val moviesRepository: MoviesRepository by lazy {
        OfflineMoviesRepository(MovieDatabase.getDatabase(context).movieDao())
    }
}