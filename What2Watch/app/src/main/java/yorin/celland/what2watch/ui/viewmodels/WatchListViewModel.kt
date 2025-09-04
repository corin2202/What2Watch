package yorin.celland.what2watch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import yorin.celland.what2watch.data.MoviesRepository
import yorin.celland.what2watch.model.Movie

data class WatchListUiState(val movieList: List<Movie> = listOf())

class WatchListViewModel(val moviesRepository: MoviesRepository): ViewModel() {
    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
    // holds the movies that are in the watch list
    val watchListUiState: StateFlow<WatchListUiState> =
        moviesRepository.getAllMoviesStream().map { WatchListUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = WatchListUiState()
            )

    suspend fun deleteMovie(movie: Movie){
        moviesRepository.deleteMovie(movie)
    }


}

