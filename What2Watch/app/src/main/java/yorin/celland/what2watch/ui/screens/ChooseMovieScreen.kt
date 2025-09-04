package yorin.celland.what2watch.ui.screens


import android.annotation.SuppressLint
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.wear.compose.material.ExperimentalWearMaterialApi
import androidx.wear.compose.material.FractionalThreshold
import androidx.wear.compose.material.rememberSwipeableState
import androidx.wear.compose.material.swipeable
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.network.GENRE_MAP
import yorin.celland.what2watch.network.urls
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.ChooseMovieViewModel
import yorin.celland.what2watch.ui.viewmodels.UiState
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt







@Composable
fun ChooseMovieScreen(navController: NavController, modifier: Modifier, viewModel: ChooseMovieViewModel = viewModel(factory = AppViewModelProvider.Factory)) {


    Column(
        modifier = modifier.fillMaxSize().background(color = MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ){

        when(val state = viewModel.uiState){
            is UiState.Loading -> Text("Loading")
            is UiState.Success -> displayImages(movies = state.movies, viewModel = viewModel)
            else -> Text("Cannot load, error")
        }
    }
}



// image that sits along a row
@Composable
fun MovieListImage(
    movie: Movie,
    canClick: Boolean = false,
    sendToSingle: () -> Unit = {}
){

    Box(
        modifier = Modifier
            .height(170.dp)
            .width(110.dp)
    ){
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(urls.image + movie.imgSrc)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .padding(8.dp)
                .clip(RoundedCornerShape(10.dp))
                .shadow(elevation = 10.dp, shape = RoundedCornerShape(8.dp))
                .clickable(
                    enabled = canClick,
                    onClick = sendToSingle
                ),

            contentScale = ContentScale.FillBounds,

            )
    }
}

// main function that handles displaying the top image
// and the one underneath
// and the swiping mechanic from one side to the other
@OptIn(ExperimentalWearMaterialApi::class)
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun displayImages(movies: List<Movie>, viewModel: ChooseMovieViewModel) {

    var currentMovieIndex by remember { mutableStateOf(0) }
    var showAddedToList by remember { mutableStateOf(false)}
    val configuration = LocalConfiguration.current


    val screenWidthPx = with(LocalDensity.current) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }
    val imgSize = 256.dp

    // Alignments assigned a position 0 1 or 2
    val swipeableState = rememberSwipeableState(1)
    val sizePx = with(LocalDensity.current) { imgSize.toPx() }
    val anchors = mapOf(
        -1.8f * (screenWidthPx - sizePx) to 0,           // Left-aligned
        (screenWidthPx - sizePx) / 2  to 1,              // Center-aligned
        2.8f * (screenWidthPx - sizePx)  to 2            // Right-aligned
    )

    // Alpha of the image on top changes when swiping towards one of the anchors
    val maxAlpha = 1f
    val minAlpha = 0f
    val centerOffset = (screenWidthPx - sizePx) / 2

    val distanceFromCenter = abs(swipeableState.offset.value - centerOffset)

    // further it is from center, alpha decreases
    val alpha = (1f * 0.25f*(distanceFromCenter/ centerOffset)).coerceIn(minAlpha,maxAlpha)

    // glow increases depending on the offset of the image
    var glowColor = if (swipeableState.offset.value > (screenWidthPx - sizePx) / 2) {
        Color.Green.copy(alpha = alpha).toArgb()
    } else {
        Color.Red.copy(alpha = alpha).toArgb()
    }

    val coroutineScope = rememberCoroutineScope()


    // main content
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        if (showAddedToList){
            // small text popup showing when match made
            Row( modifier = Modifier.padding(10.dp)
            ){
                addedToListPopup(onDismiss = { showAddedToList = false})
            }

        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .swipeable(
                        state = swipeableState,
                        anchors = anchors,
                        thresholds = { _, _ -> FractionalThreshold(0.2f) },
                        orientation = Orientation.Horizontal,

                    )

            ) {
                // Movie behind the current one
                Box(
                    Modifier
                        .width(imgSize)
                        .align(Alignment.Center)
                        .alpha(alpha)

                ) {
                    MovieItem(movie = movies[currentMovieIndex+1])
                }

                // current movie
                Box(
                    Modifier
                        .offset { IntOffset(swipeableState.offset.value.roundToInt(), 0) }
                        .width(imgSize)
                        .drawBehind{
                            val size = this.size
                            drawContext.canvas.nativeCanvas.apply{
                                drawRoundRect(
                                    0f,
                                    0f,
                                    size.width,
                                    size.height,
                                    0.dp.toPx(),
                                    20.dp.toPx(),

                                    Paint().apply{
                                        color = Color.Transparent.toArgb()
                                        setShadowLayer(
                                            100.dp.toPx(),
                                            0.dp.toPx(),
                                            0.dp.toPx(),
                                            glowColor
                                        )

                                    }
                                )
                            }
                        }


                ) {
                    MovieItem(movie = movies[currentMovieIndex])
                }
            }
        }

        scoreAndRating(currentMovie = movies[currentMovieIndex])
        MovieInformation(currentMovie = movies[currentMovieIndex])



    }

    // if anchor changes from center, reset new image, and buffer one more
    LaunchedEffect(swipeableState.currentValue){
        if ( swipeableState.currentValue == 2 || swipeableState.currentValue == 0){

            // if for some reason, buffer shrinks, add more to the buffer to maintain 4
            val currentBufferSize = movies.size - currentMovieIndex

            if (currentBufferSize < 4){
                viewModel.getPopular(amount = 4-currentBufferSize)
            } else {
                viewModel.getPopular(amount = 1)
            }

            // if anchor 2 (swipe right) add movie to database and show notification
            if (swipeableState.currentValue == 2){
                showAddedToList = true
                val state = viewModel.uiState
                if (state is UiState.Success){
                    viewModel.saveMovie(state.movies[currentMovieIndex])
                    viewModel.sendMovie(state.movies[currentMovieIndex])
                }
            }
            // move back to middle, then change movie
            swipeableState.snapTo(1)
            currentMovieIndex++
        }
    }
}

@Composable
fun addedToListPopup(onDismiss: () -> Unit){

    LaunchedEffect(key1 = Unit){
        delay(2500)
        onDismiss()
    }
    Column(){
        Text("Added to watch list")
    }
}

@Composable
fun scoreAndRating(currentMovie: Movie){
    Row(
        modifier = Modifier
            .padding(10.dp)
    ){
        Text( text = currentMovie.date.take(4),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.width(80.dp))

        Text(text = round(currentMovie.score * 10).toInt().toString() + "%",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Yellow
        )
    }
}

@Composable
fun MovieInformation(currentMovie: Movie){
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp)

    ) {

        TextButton(
            onClick = { isExpanded = !isExpanded }
        ){
            Icon(
                if (isExpanded){
                    Icons.Rounded.KeyboardArrowUp
                } else {
                    Icons.Rounded.KeyboardArrowDown
                },
                contentDescription = null
            )
        }

        if (isExpanded){
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(6.dp),

            ){
                Column(
                    modifier = Modifier.padding(16.dp)
                ){

                    Text(
                        text = currentMovie.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold

                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = currentMovie.desc,
                        style = MaterialTheme.typography.bodyMedium,


                    )

                    Spacer(Modifier.height(10.dp))

                    val genres = currentMovie.genres.mapNotNull{ GENRE_MAP[it]}.joinToString(", ")
                    Text(text = genres)
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie) {


    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(urls.image + movie.imgSrc)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = Modifier.height(386.dp)
            .width(256.dp)
            .padding(8.dp)
            .clip(RoundedCornerShape(10.dp))
            .shadow(elevation = 10.dp, shape = RoundedCornerShape(8.dp)),
        contentScale = ContentScale.FillBounds,

    )
}