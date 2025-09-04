package yorin.celland.what2watch.ui.viewmodels

import android.provider.MediaStore.Audio.Genres
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key.Companion.G
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import yorin.celland.what2watch.data.MoviesRepository
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.Results
import yorin.celland.what2watch.model.toMovie
import yorin.celland.what2watch.movieAPI
import yorin.celland.what2watch.network.GENRE_MAP
import java.net.SocketTimeoutException


sealed interface HomeUiState {

    data object Loading: UiState

    data class Success(
        val topPick: Movie,
        val trending: List<Movie>,
        val genresMap: Map<Int, List<Movie>>,
        val forYou: List<Movie>?
    ) : UiState

    data object Error: UiState
}

class HomeScreenViewModel(private val moviesRepository: MoviesRepository): ViewModel() {

    var uiState: UiState by mutableStateOf(UiState.Loading)
        private set


    init {
        loadMovies()
    }

    private fun loadMovies(){


        viewModelScope.launch{
            uiState = try {
                val results: Results = movieAPI.getPopular(pageNum = (1..30).random(), voteAvg = 7.5)
                val topPick = results.results[(0..19).random()]

                val trendingResults: Results = movieAPI.getTrending()

                // Reverse the genre map and create list of desired genres for home page
                // Change this list if more genres desired
                val reversedGenreMap = GENRE_MAP.entries.associate{ (k,v) -> v to k}
                val genresList = listOf(
                    reversedGenreMap["Drama"],
                    reversedGenreMap["Science Fiction"],
                    reversedGenreMap["Horror"],
                    reversedGenreMap["Comedy"],
                    reversedGenreMap["Animation"]
                )

                val genresMap = mutableMapOf<Int, List<Movie>>()


                // loop through the genres to display and add the fetched movies to a map
                genresList.forEach{genreId ->
                    val genreResult: Results = movieAPI.getByGenres(genres = genreId.toString(), page = 1)
                    if (genreId != null) {
                        genresMap[genreId] = genreResult.results
                    }

                }

                // get list of reviewed movies
                // send them to server
                // receive list of recommended movie ids
                // fetch those movie ids

                val reviewedMovies = moviesRepository.getReviewedMovies().first()

                if (reviewedMovies.isNotEmpty()){

                    try{
                        val forYouIds = movieAPI.postReviewed(reviewedMovies)
                        val forYouMovies = forYouIds.body()?.map{
                            movieAPI.getById(it).toMovie()
                        }

                        HomeUiState.Success(
                            topPick = topPick,
                            trending = trendingResults.results,
                            forYou = forYouMovies,
                            genresMap = genresMap
                        )

                    } catch (e: SocketTimeoutException) {
                        println("Server unreachable, request timed out")

                        HomeUiState.Success(
                            topPick = topPick,
                            trending = trendingResults.results,
                            forYou = null,
                            genresMap = genresMap
                        )
                    }

                } else {

                    HomeUiState.Success(
                        topPick = topPick,
                        trending = trendingResults.results,
                        forYou = null,
                        genresMap = genresMap
                    )
                }
            } catch (e: Exception){
                HomeUiState.Error

            }


        }
    }




}