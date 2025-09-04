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

sealed interface MoviesByTitleUiState{
    data object Loading: MoviesByTitleUiState
    data class Success(val movies: List<Movie>): MoviesByTitleUiState
    data object Error: MoviesByTitleUiState
}




class MoviesByTitleViewModel: ViewModel(){
    var uiState: MoviesByTitleUiState by mutableStateOf(MoviesByTitleUiState.Loading)
        private set


    fun getMoviesByTitle(title: String, page: Int = 1){

        val allMovies: MutableList<Movie> = mutableListOf<Movie>()
        viewModelScope.launch{

            var results: Results = movieAPI.getByTitle(title = title, page = page)

            allMovies.addAll(results.results.filter{ it.votes >= 150})


            // if more than 1 page results, add all movies >= 150 votes to a large list of movies
            if (results.pageTotal > 1){
                val maxPages =  if (results.pageTotal > 10) {10} else {results.pageTotal}
                for (i in 2..maxPages){
                    results = movieAPI.getByTitle(title = title, page = i)
                    allMovies.addAll(results.results.filter{it.votes >= 150})
                }
            }


            uiState = MoviesByTitleUiState.Success(movies = allMovies)


        }



    }
}