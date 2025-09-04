package yorin.celland.what2watch.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import yorin.celland.what2watch.data.MoviesRepository
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.returnTrailerId
import yorin.celland.what2watch.model.toMovie
import yorin.celland.what2watch.movieAPI

sealed interface SingleMovieUiState {

    data object Loading: SingleMovieUiState
    data class Success(val movie: Movie, val trailerID: String?) : SingleMovieUiState
    data object Error: SingleMovieUiState
}



class SingleMovieViewModel(val moviesRepository: MoviesRepository): ViewModel() {

    var uiState: SingleMovieUiState by mutableStateOf(SingleMovieUiState.Loading)
        private set




    fun getMovie(movieID: Int){
        viewModelScope.launch{
            uiState = SingleMovieUiState.Loading
            try{
                val movie = movieAPI.getById(movieID)
                val trailerID: String? = movieAPI.getVideos(movieID).returnTrailerId()
                uiState = SingleMovieUiState.Success(movie = movie.toMovie(), trailerID = trailerID)

            } catch(e: Exception){
                uiState = SingleMovieUiState.Error
            }
        }
    }

    suspend fun saveMovie(movie: Movie){
        moviesRepository.insertMovie(movie)
    }
}