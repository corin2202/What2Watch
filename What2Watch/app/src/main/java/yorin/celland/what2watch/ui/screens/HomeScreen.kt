package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import yorin.celland.what2watch.ChooseMovies
import yorin.celland.what2watch.SelectGenres
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.createTitleQueryString
import yorin.celland.what2watch.network.GENRE_MAP
import yorin.celland.what2watch.network.urls
import yorin.celland.what2watch.network.urls.movie
import yorin.celland.what2watch.network.urls.trending
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.HomeScreenViewModel
import yorin.celland.what2watch.ui.viewmodels.HomeUiState

@Composable
fun HomeScreen(
    navController: NavController,
    modifier: Modifier,
    viewModel: HomeScreenViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    val state = viewModel.uiState

    when(state) {
        is HomeUiState.Loading -> Text("Loading")
        is HomeUiState.Success -> HomeScreenLayout(modifier = modifier, state = state, navController = navController)
        else -> Text("Oops something went wrong")
    }


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenLayout(modifier: Modifier, state: HomeUiState.Success, navController: NavController){

    var searchText by rememberSaveable { mutableStateOf("") }


    LazyColumn(){
        item{
            Column(modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(32.dp)) {

                // elements of the home screen

                MovieSearchBar(
                    searchText = searchText,
                    onTextChange = { searchText = it },
                    modifier = Modifier.align(Alignment.CenterHorizontally).fillMaxWidth(0.9f),
                    navController = navController
                )

                TopPick(topPick = state.topPick, navController = navController)

                Trending(trending = state.trending, navController = navController)



                FindAMovie(navController = navController)

                // only displays this if a connection to the backend is present
                if(state.forYou != null){

                    ForYou(forYou = state.forYou, navController = navController)
                }

                GenreScrollables(
                    genreMap = state.genresMap,
                    navController = navController
                )




            }
        }
    }

}


// allows for basic searching of movies
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieSearchBar(searchText: String, onTextChange: (String) -> Unit, modifier: Modifier, navController: NavController){
    SearchBar(
        query = searchText,
        onQueryChange = onTextChange,
        onSearch = {
            val titleText = searchText.createTitleQueryString()
            navController.navigate("movies_by_title/${titleText}")
        } ,
        active = false,
        onActiveChange = {},

        placeholder = {
            Text(text = "Search for a movie")
        },
        leadingIcon = {
            Icon(imageVector =  Icons.Default.Search, contentDescription = null)
        },
        modifier = modifier,
        trailingIcon = {
            if(searchText.isNotEmpty()){
                Icon(
                    modifier = Modifier.clickable{
                        onTextChange("")
                    },
                    imageVector = Icons.Default.Close,
                    contentDescription = null
                )
            }
        }
    ){}
}

// chooses a singular high rated movie for banner at top
@Composable
fun TopPick(topPick: Movie, navController: NavController){

    Column(modifier = Modifier.padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)){
        Text("Top pick", style = MaterialTheme.typography.headlineMedium)

        Text(topPick.title, style = MaterialTheme.typography.titleMedium)

        if (topPick.bannerImg != null){
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(220.dp)
            ){
                BannerImage(movie = topPick, navController = navController)

            }
        }



    }

}

@Composable
fun BannerImage(movie: Movie, navController: NavController){
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(urls.image + movie.bannerImg)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFFDFD96), shape = RoundedCornerShape(16.dp))
            .clickable { navController.navigate("single_movie/${movie.id}")},
        contentScale = ContentScale.Fit,

    )

}

// shows movies that align with your positively reviewed ones
@Composable
fun ForYou(forYou: List<Movie>, navController: NavController){
    Column(modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)){
        Text("For You", style = MaterialTheme.typography.headlineMedium)



        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ){
            items(forYou){ movie ->
                TrendingMovie(movie, navController)

            }
        }
    }
}

// shows the trending movies
@Composable
fun Trending(trending: List<Movie>, navController: NavController){

    Column(modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)){
        Text("Trending", style = MaterialTheme.typography.headlineMedium)



        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ){
            items(trending){ movie ->
                TrendingMovie(movie, navController)

            }
        }
    }
}

@Composable
fun TrendingMovie(movie: Movie, navController: NavController){
    Box(
        modifier = Modifier.width(120.dp)
    ){
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(urls.image + movie.imgSrc)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { navController.navigate("single_movie/${movie.id}")  },

            contentScale = ContentScale.Fit,

            )

    }


}

// buttons that navigate to the genre selection or movie tinder screen
@Composable
fun FindAMovie(
    navController: NavController
){

    Column(modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)){

        Text("Discover", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically){

            Button(
                onClick = {navController.navigate(SelectGenres)},
                modifier = Modifier.wrapContentSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                shape = RoundedCornerShape(14.dp)
            ){
                Text("By Genre", style = MaterialTheme.typography.bodyLarge)
            }


            Button(
                onClick = {navController.navigate(ChooseMovies)},
                modifier = Modifier.wrapContentSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                shape = RoundedCornerShape(14.dp)
            ){
                Text("Random", style = MaterialTheme.typography.bodyLarge)

            }


        }

    }


}

@Composable
fun GenreScrollables(genreMap: Map<Int, List<Movie>>, navController: NavController){

    genreMap.forEach{entry->
        Column(modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GENRE_MAP[entry.key]?.let {
                Text(it, style = MaterialTheme.typography.headlineMedium)
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ){
                items(entry.value){ movie ->
                    TrendingMovie(movie, navController)

                }
            }
        }
    }

}