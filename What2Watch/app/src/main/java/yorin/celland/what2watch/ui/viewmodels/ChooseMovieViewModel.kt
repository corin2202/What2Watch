package yorin.celland.what2watch.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import yorin.celland.what2watch.data.MoviesRepository
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.Results
import yorin.celland.what2watch.model.toMovie
import yorin.celland.what2watch.movieAPI
import java.net.SocketTimeoutException
import java.util.concurrent.TimeoutException


sealed interface UiState {

    data object Loading: UiState
    data class Success(val movies: MutableList<Movie>) : UiState
    data object Error: UiState
}

class ChooseMovieViewModel(private val moviesRepository: MoviesRepository): ViewModel() {

    var uiState: UiState by mutableStateOf(UiState.Loading)
        private set

    init{
        getMovies()
    }


    // sends movie to the backend to receive a recommendation
    fun sendMovie(movie: Movie){
        viewModelScope.launch{
            try{
                val response = movieAPI.postList(movie)
                addMovieToBuffer(response.body())

            } catch (e: SocketTimeoutException){
                println("Error: No server response")
            } catch (e: Exception){
                println("Error: Unexpected error occurred")
                println(e)
            }

        }
    }


    // adds a specified movie to the buffer (used when getting recommendations from backend)
    private fun addMovieToBuffer(movieId: Int?){
        viewModelScope.launch{
            val state = uiState
            if (state is UiState.Success) {
                val movieBuffer = state.movies

                if (movieId != null){
                    // toMovie converts searchedMovie to Movie object
                    // searchedMovies have a different genre field returned
                    val searchedMovie = movieAPI.getById(movieId).toMovie()

                    movieBuffer.add(searchedMovie)
                    uiState = UiState.Success(movies = movieBuffer)
                } else {
                    println("NO, error occured")
                }
            }
        }
    }


    // adds x popular movie to the buffer, from a random page
    fun getPopular(amount: Int){
        viewModelScope.launch{
            val state = uiState
            if (state is UiState.Success){
                val movieBuffer = state.movies
                var i = 0
                while (i < amount){
                    try {
                        val firstPageResults: Results = movieAPI.getPopular(pageNum = 1)

                        // tmdb limits page request to 500 maximum
                        // if more than 500 pages exist, limit random page num to 500
                        val randomPageNum: Int = if (firstPageResults.pageTotal < 500){
                            (1..firstPageResults.pageTotal).random()
                        } else {
                            (1..500).random()
                        }

                        val randPageResults: Results = movieAPI.getPopular(pageNum = randomPageNum)

                        // add a random movie from the list of 20 movies
                        val randResultsIndex = (0..19).random()

                        val randMovie = randPageResults.results[randResultsIndex]
                        movieBuffer.add(randMovie)

                    } catch (e: Exception){
                        uiState = UiState.Error
                    }

                    uiState = UiState.Success(movies = movieBuffer)
                    i++

                }


            }
        }
    }


    // used on initialization
    // creates the movie buffer and adds 5 movies to it at the start
    private fun getMovies() {
        viewModelScope.launch{
            uiState = UiState.Loading
            val movieBuffer = mutableListOf<Movie>()
            while (movieBuffer.size < 5){
                try {
                    val firstPageResults: Results = movieAPI.getPopular(pageNum = 1)

                    // tmdb limits page request to 500 maximum
                    // if more than 500 pages exist, limit random page num to 500
                    val randomPageNum: Int = if (firstPageResults.pageTotal < 500){
                        (1..firstPageResults.pageTotal).random()
                    } else {
                        (1..500).random()
                    }

                    val randPageResults: Results = movieAPI.getPopular(pageNum = randomPageNum)

                    // add a random movie from the list of 20 movies
                    val randResultsIndex = (0..19).random()

                    val randMovie = randPageResults.results[randResultsIndex]
                    movieBuffer.add(randMovie)

                } catch (e: Exception){
                    uiState = UiState.Error
                    break
                }




            }
            println(movieBuffer.size)
            uiState = UiState.Success(movieBuffer)
        }
    }

    suspend fun saveMovie(movie: Movie){
        moviesRepository.insertMovie(movie)
    }
}