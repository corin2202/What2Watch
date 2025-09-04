package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.launch
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.network.GENRE_MAP
import yorin.celland.what2watch.network.urls
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.SingleMovieUiState
import yorin.celland.what2watch.ui.viewmodels.SingleMovieViewModel
import kotlin.math.round



// Screen which shows relevant detail about a single movie
// Has a banner image, poster image, title, date and plot
@Composable
fun SingleMovieScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SingleMovieViewModel = viewModel(factory = AppViewModelProvider.Factory),
    movieID: Int
) {
    LaunchedEffect(movieID) {
        viewModel.getMovie(movieID)
    }

    when (val state = viewModel.uiState) {
        is SingleMovieUiState.Loading -> Text("Loading...")
        is SingleMovieUiState.Success -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(10.dp)
            ) {
                item {
                    DisplaySingleMovie(movie = state.movie, trailerID = state.trailerID, viewModel)
                }
            }
        }
        else -> Text("Error loading")
    }
}


@Composable
fun DisplaySingleMovie(movie: Movie, trailerID: String?, viewModel: SingleMovieViewModel) {

    Column(modifier = Modifier.padding(10.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(30.dp))
    {

        Text(text = round(movie.score * 10).toInt().toString() + "%",
            style = MaterialTheme.typography.titleLarge,
            color = Color.Yellow
        )

        Box(
            modifier = Modifier.fillMaxWidth().height(380.dp)
        ) {
            FadingBannerImg(movie = movie)

            MovieImage(
                movie = movie,
                modifier = Modifier.align(Alignment.TopStart)
                    .offset(y = 150.dp, x = 20.dp),
                width = 140.dp
            )
            ImageText(
                movie = movie,
                modifier = Modifier.align(Alignment.TopStart)
                    .offset(y = 160.dp, x = 170.dp),
                viewModel = viewModel
            )
        }

        ExtraInfo(
            movie = movie,
            modifier = Modifier
        )

        if (trailerID != null){
            TrailerPlayer(
                youtubeVideoId = trailerID,
                lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            )

        } else {
            Text(
                "Trailer unavailable",
                style = MaterialTheme.typography.titleLarge
            )
        }

    }
}

@Composable
fun ExtraInfo(movie: Movie, modifier: Modifier){
    Column(modifier = modifier.width(360.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ){
        Text(movie.desc, style = MaterialTheme.typography.bodyMedium)

        val genres = movie.genres.mapNotNull{ GENRE_MAP[it]}
        Text(genres.joinToString(),style = MaterialTheme.typography.bodyLarge )

    }
}


@Composable
fun ImageText(movie: Movie, modifier: Modifier, viewModel: SingleMovieViewModel){

    val coroutineScope = rememberCoroutineScope()
    var added by remember{ mutableStateOf(false)}

    Column(
        modifier = modifier.width(210.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ){
        Text(movie.title,  style = MaterialTheme.typography.titleLarge)


        Text(movie.date.take(4), style = MaterialTheme.typography.titleMedium)


        TextButton(onClick = {
            coroutineScope.launch{
                viewModel.saveMovie(movie)
            }

            if (!added){
                added = true
            }

        },
            modifier = Modifier.offset(x = (-12).dp)){
            if (!added){
                Text("Add to watch list", style = MaterialTheme.typography.titleMedium, color = Color(0xFF98FB98))
            } else {
                Text("Added!", style = MaterialTheme.typography.titleMedium, color = Color(0xFF98FB98))
            }

        }



    }
}

@Composable
fun MovieImage(movie: Movie, width: Dp = 120.dp, modifier: Modifier = Modifier){
    AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(urls.image + movie.imgSrc)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = modifier.width(width)
                .clip(RoundedCornerShape(8.dp)),

            contentScale = ContentScale.Fit,
        )
}

@Composable
fun FadingBannerImg(movie: Movie){
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(urls.image + movie.bannerImg)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .graphicsLayer { alpha = 0.99f }
            .drawWithContent{
                val colors = listOf(
                    Color.Black,
                    Color.Transparent
                )
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(colors),
                    blendMode = BlendMode.DstIn
                )
            },
        contentScale = ContentScale.Fit
    )
}


// Shows a youtube trailer at the bottom
@Composable
fun TrailerPlayer(
    youtubeVideoId: String,
    lifecycleOwner: LifecycleOwner
){

    AndroidView(
        modifier = Modifier.fillMaxWidth().padding(8.dp).clip(RoundedCornerShape(10.dp)),

        factory = {
            YouTubePlayerView(context = it).apply{
                lifecycleOwner.lifecycle.addObserver(this)
                addYouTubePlayerListener(object : AbstractYouTubePlayerListener(){
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        youTubePlayer.cueVideo( youtubeVideoId, 0f)
                    }
                })
            }

        }
    )

}

