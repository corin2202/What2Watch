package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.WatchListViewModel
import kotlin.math.round


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchListScreen(navController: NavController,
                    modifier: Modifier,
                    viewModel: WatchListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val moviesState by viewModel.watchListUiState.collectAsState()



    var showReviews by remember { mutableStateOf(false)}


    Column(modifier = modifier.fillMaxSize()){
        Row(
            modifier = Modifier.padding(start = 10.dp)
        ){
            TextButton(onClick = {showReviews = false }){
                Text("Watch List")
            }

            TextButton(onClick = {showReviews = true}){
                Text("My Reviews")
            }
        }




        var searchText by remember {mutableStateOf("")}
        var searchApplied by remember {mutableStateOf(false)}

        // Can search for movies in watch or review list
        SearchBar(
            query = searchText,
            onQueryChange = {
                searchText = it
                searchApplied = false
            },
            onSearch = {
                searchApplied = true
                       } ,
            active = false,
            onActiveChange = {},
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(0.9f) // or .width(300.dp) for fixed width,
                .padding(bottom = 12.dp),
            placeholder = {
                Text(text = "Search your movies")
            },
            leadingIcon = {
                Icon(imageVector =  Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchText.isNotEmpty()) {
                    Icon(
                        modifier = Modifier.clickable{ searchText = "" },
                        imageVector = Icons.Default.Close,
                        contentDescription = null
                    )
                }
            }
        ){}


        // first create a baseList, filtering for watch list movies or reviewed movies
        val baseList = if (showReviews){
            moviesState.movieList.filter{it.reviewRating != null}
        } else {
            moviesState.movieList.filter{it.reviewRating == null}
        }

        // filter again if movies are being searched for, if not return unsearched movies

        val displayList = if (searchApplied && searchText.isNotEmpty()){
            baseList.filter {
                it.title.contains(searchText, ignoreCase = true)
            }
        } else {
            baseList

        }

        LazyColumn{
            items(displayList) { movie ->
                if (showReviews) {
                    ReviewListItem(movie, viewModel, navController)
                } else {
                    WatchListItem(movie, viewModel, navController)
                }
            }
        }

    }
}

@Composable
fun ReviewListItem(movie: Movie, viewModel: WatchListViewModel, navController: NavController){
    val coroutineScope = rememberCoroutineScope()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ){
        Row(){

            MovieListImage(
                movie,
                canClick = true,
                sendToSingle = {navController.navigate(route = "single_movie/${movie.id}")})

            Spacer(modifier = Modifier.width(16.dp))

            // shows the title, review rating given and the review text
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            ) {


                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                movie.reviewRating?.let {
                    RatingBar(
                        modifier = Modifier.size(30.dp),
                        rating = it,
                        onRatingChanged = {},
                        submitted = false
                    )
                }

                movie.reviewDescription?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
                    )
                }


                // Review and remove button row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Button(
                        onClick = {
                            navController.navigate("review_movie/${movie.id}")

                        },
                        modifier = Modifier
                            .wrapContentSize(), // small as possible
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text("Update")
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch{
                                viewModel.deleteMovie(movie)
                            }

                        },
                        modifier = Modifier
                            .wrapContentSize(), // small as possible
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text("Remove")
                    }
                }


            }

        }
    }


}



@Composable
fun WatchListItem(movie: Movie, viewModel: WatchListViewModel, navController: NavController) {
    val coroutineScope = rememberCoroutineScope()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
        ) {
            MovieListImage(
                movie,
                canClick = true,
                sendToSingle = {navController.navigate(route = "single_movie/${movie.id}")})

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // Date and rating row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(movie.date.take(4), style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "${round(movie.score * 10).toInt()}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Yellow
                    )
                }

                // Review and remove button row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                navController.navigate("review_movie/${movie.id}")
                            }
                        },
                        modifier = Modifier
                            .wrapContentSize(), // small as possible
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text("Review")
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                viewModel.deleteMovie(movie)
                            }
                        },

                        modifier = Modifier
                            .wrapContentSize(), // small as possible
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(9.dp)

                    ) {
                        Text("Remove")
                    }
                }

            }
        }

    }
}