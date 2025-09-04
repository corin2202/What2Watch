package yorin.celland.what2watch.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import yorin.celland.what2watch.data.MoviesRepository
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.toMovie
import yorin.celland.what2watch.movieAPI

sealed interface ReviewMovieUiState {

    data object Loading: ReviewMovieUiState
    data class Success(val movie: Movie) : ReviewMovieUiState
    data object Error: ReviewMovieUiState
}



class ReviewMovieViewModel(val moviesRepository: MoviesRepository): ViewModel() {

    var uiState: ReviewMovieUiState by mutableStateOf(ReviewMovieUiState.Loading)
        private set




    fun getMovie(movieID: Int){
        viewModelScope.launch{
            uiState = ReviewMovieUiState.Loading
            try{
                val movie = movieAPI.getById(movieID)
                uiState = ReviewMovieUiState.Success(movie = movie.toMovie())

            } catch(e: Exception){
                uiState = ReviewMovieUiState.Error
            }
        }
    }


    fun saveReview(movie: Movie, reviewText: String, rating: Int){
        movie.reviewRating = rating
        movie.reviewDescription = reviewText
        movie.watched = true

        viewModelScope.launch{
            moviesRepository.updateMovie(movie = movie)
        }
    }
}