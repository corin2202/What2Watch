package yorin.celland.what2watch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.sharp.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.network.MovieAPI
import yorin.celland.what2watch.network.urls
import yorin.celland.what2watch.network.urls.movie
import yorin.celland.what2watch.ui.screens.ChooseMovieScreen
import yorin.celland.what2watch.ui.screens.HomeScreen
import yorin.celland.what2watch.ui.screens.MoviesByGenre
import yorin.celland.what2watch.ui.screens.MoviesByTitle
import yorin.celland.what2watch.ui.screens.ReviewMovieScreen
import yorin.celland.what2watch.ui.screens.SelectGenreScreen
import yorin.celland.what2watch.ui.screens.SingleMovieScreen
import yorin.celland.what2watch.ui.screens.WatchListScreen
import java.util.concurrent.TimeUnit


// The screens that can be navigated to that don't need info passed to them
@Serializable
object HomeScreen

@Serializable
object ChooseMovies

@Serializable
object WatchList

@Serializable
object SelectGenres



val json = Json {
    ignoreUnknownKeys = true
}

// provides timeouts shorter than 10 seconds for home screen when no server running
val shortTimeoutClient = OkHttpClient.Builder()
    .connectTimeout(2, TimeUnit.SECONDS)
    .readTimeout(2, TimeUnit.SECONDS)
    .writeTimeout(2, TimeUnit.SECONDS)
    .build()

// retrofit object which makes the http request
val retrofit = Retrofit.Builder()
    .baseUrl(urls.base)
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .client(shortTimeoutClient)
    .build()

// api object that holds the functions to make api requests
val movieAPI = retrofit.create(MovieAPI::class.java)


// top bar of app
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatToWatchApp(modifier: Modifier = Modifier){

    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // button that goes to the movie swiper screen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        TextButton(
                            onClick = {navController.navigate(ChooseMovies)},
                            modifier = Modifier.weight(0.2f)
                        ){
                            Icon(
                                Icons.Filled.Shuffle,
                                contentDescription = null
                            )
                        }

                        // button that goes to home screen
                        TextButton(
                            onClick = {navController.navigate(HomeScreen)},
                            modifier = Modifier.weight(0.6f)
                        ){
                            Text("What2Watch", style = MaterialTheme.typography.headlineSmall )
                        }

                        // button that goes to watch list screen
                        TextButton(
                            onClick = { navController.navigate(WatchList)},
                            modifier = Modifier.weight(0.2f)
                        ){
                            Icon(
                                Icons.Sharp.Star,
                                contentDescription = null
                            )
                        }

                    }
                }
            )
        }

    ) { innerPadding ->
        // navigation map

        NavHost(navController = navController, startDestination = HomeScreen){
            composable<HomeScreen> {
                HomeScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            composable<ChooseMovies> {


                ChooseMovieScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding))
            }

            composable<WatchList> {
                WatchListScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding)
                )
            }


            // single movie screen has the id in the path name
            // id extracted and requested from api when loading screen
            // saves having to copy a whole movie object as a json in the route name
            composable(
                route = "single_movie/{movie_id}",
                arguments = listOf(navArgument("movie_id"){type = NavType.IntType})
            ){
                SingleMovieScreen(
                    navController = navController,
                    Modifier.padding(innerPadding),
                    movieID = it.arguments?.getInt("movie_id") ?: return@composable
                )
            }

            // reviewing screen
            composable(
                route = "review_movie/{movie_id}",
                arguments = listOf(navArgument("movie_id"){type = NavType.IntType})
            ){
                ReviewMovieScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding),
                    movieID = it.arguments?.getInt("movie_id") ?: return@composable
                )

            }

            composable<SelectGenres>{
                SelectGenreScreen(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            // screen where you select from list of genres
            composable(
                route = "movies_by_genre/{genres}",
                arguments = listOf(navArgument("genres"){type = NavType.StringType})
            ){
                MoviesByGenre(
                    genres = it.arguments?.getString("genres") ?: return@composable,
                    navController = navController,
                    modifier =  Modifier.padding(innerPadding),

                )
            }

            // searched movies by title
            composable(
                route = "movies_by_title/{title}",
                arguments = listOf(navArgument("title"){type = NavType.StringType})
            ){
                MoviesByTitle(
                    titleQuery = it.arguments?.getString("title") ?: return@composable,
                    navController = navController,
                    modifier = Modifier.padding(innerPadding)
                )
            }

        }

    }

}