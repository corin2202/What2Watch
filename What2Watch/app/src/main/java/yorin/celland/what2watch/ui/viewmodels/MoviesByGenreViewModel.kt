package yorin.celland.what2watch.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.Results
import yorin.celland.what2watch.movieAPI

sealed interface MoviesByGenreUiState{
    data object Loading: MoviesByGenreUiState
    data class Success(val movies: List<Movie>, val maxPages: Int): MoviesByGenreUiState
    data object Error: MoviesByGenreUiState
}




class MoviesByGenreViewModel: ViewModel(){
    var uiState: MoviesByGenreUiState by mutableStateOf(MoviesByGenreUiState.Loading)
        private set

    // fetches movies based on a specific genre
    fun getMoviesByGenres(genres: String, page: Int = 1){
        viewModelScope.launch{

                val results: Results = movieAPI.getByGenres(genres = genres, page = page)
                uiState = MoviesByGenreUiState.Success(movies = results.results, maxPages = results.pageTotal)


        }



    }
}