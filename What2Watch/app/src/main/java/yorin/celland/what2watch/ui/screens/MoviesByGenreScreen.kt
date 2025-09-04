package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.navOptions
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.MoviesByGenreUiState
import yorin.celland.what2watch.ui.viewmodels.MoviesByGenreViewModel

@Composable
fun MoviesByGenre(
    genres: String,
    navController: NavController,
    modifier: Modifier,
    viewModel: MoviesByGenreViewModel = viewModel(factory = AppViewModelProvider.Factory)

){



    LaunchedEffect(genres){
        viewModel.getMoviesByGenres(genres)
    }


    val state = viewModel.uiState
    Column(modifier = modifier){
        when (state){
            is MoviesByGenreUiState.Loading -> Text("Loading...")
            is MoviesByGenreUiState.Success -> MovieGrid(movies = state.movies, navController, viewModel, genres, maxPages = state.maxPages)
            else -> Text("Error loading movies")
        }

    }


}

// Shows a grid of movie images that belong to the specified genre
// Scrollable
@Composable
fun MovieGrid(
    movies: List<Movie>,
    navController: NavController,
    viewModel: MoviesByGenreViewModel,
    genres: String,
    maxPages: Int
){

    var pageNum by rememberSaveable{ mutableStateOf(1)}


    // has arrow buttons to go through the pages of movies
    Row(
        horizontalArrangement = Arrangement.Start,
        modifier = Modifier.padding(10.dp)
    ){
        if (pageNum > 1 ){
            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = null,
                modifier = Modifier.clickable{pageNum--}.weight(0.2f)
            )

            Spacer(Modifier.weight(0.6f))
        } else {
            Spacer(Modifier.weight(0.8f))
        }




        if (pageNum <= maxPages){
            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.clickable{pageNum ++}.weight(0.2f)
            )
        }


    }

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


    LaunchedEffect(pageNum){
        viewModel.getMoviesByGenres(genres, pageNum)
    }

}