package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.queryToTitle
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.MoviesByGenreUiState
import yorin.celland.what2watch.ui.viewmodels.MoviesByGenreViewModel
import yorin.celland.what2watch.ui.viewmodels.MoviesByTitleUiState
import yorin.celland.what2watch.ui.viewmodels.MoviesByTitleViewModel

@Composable
fun MoviesByTitle(
    titleQuery: String,
    navController: NavController,
    modifier: Modifier,
    viewModel: MoviesByTitleViewModel = viewModel(factory = AppViewModelProvider.Factory)

){



    LaunchedEffect(titleQuery){
        viewModel.getMoviesByTitle(titleQuery)
    }


    val state = viewModel.uiState
    Column(modifier = modifier){
        when (state){
            is MoviesByTitleUiState.Loading -> Text("Loading...")
            is MoviesByTitleUiState.Success -> SearchedMovieGrid(
                movies = state.movies,
                navController = navController,
                viewModel = viewModel,
                titleQuery = titleQuery,
                modifier = Modifier.padding(start = 10.dp)

            )
            else -> Text("Error loading movies")
        }

    }


}


// shows a grid of movies that have the title specified
@Composable
fun SearchedMovieGrid(
    movies: List<Movie>,
    navController: NavController,
    viewModel: MoviesByTitleViewModel,
    modifier: Modifier,
    titleQuery: String
){

    if (movies.isNotEmpty()){
        Text("Showing results for \"${titleQuery.queryToTitle()}\"", modifier = modifier)
        LazyVerticalGrid(
            modifier = Modifier.padding(10.dp),
            columns = GridCells.Adaptive(minSize = 128.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)

        ){
            items(movies){movie ->
                TrendingMovie(movie = movie, navController = navController )
            }

        }

    } else {
        Text("No movies found...")
    }




}