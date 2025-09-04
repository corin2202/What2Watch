package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.ui.AppViewModelProvider
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.MutableState
import androidx.compose.ui.text.input.TextFieldValue
import yorin.celland.what2watch.ui.viewmodels.ReviewMovieUiState
import yorin.celland.what2watch.ui.viewmodels.ReviewMovieViewModel


@Composable
fun ReviewMovieScreen(
    navController: NavController,
    modifier: Modifier,
    movieID: Int,
    viewModel: ReviewMovieViewModel = viewModel(factory = AppViewModelProvider.Factory)
){

    LaunchedEffect(movieID) {
         viewModel.getMovie(movieID)
    }

    when(val state = viewModel.uiState){
        is ReviewMovieUiState.Loading -> Text("Loading")
        is ReviewMovieUiState.Success -> ReviewCard(movie = state.movie, modifier = modifier, viewModel = viewModel)
        else -> Text("Error loading movie")
    }

}

@Composable
fun ReviewCard(
    movie: Movie,
    modifier: Modifier,
    viewModel: ReviewMovieViewModel
){
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

        var reviewText by remember{ mutableStateOf(TextFieldValue(""))}
        val rating = remember {mutableStateOf(0)}
        var submitted by remember { mutableStateOf(false)}

        Card(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .padding(20.dp),
            elevation = CardDefaults.cardElevation(12.dp)

        ){


            // Content for showing the review card
            Column(modifier = Modifier.padding(20.dp)){
                Row(
                    modifier = Modifier.height(200.dp)
                ) {
                    MovieImage(movie = movie)
                    Spacer(Modifier.width(20.dp))
                    ReviewTitleAndStars(movie = movie, rating = rating, submitted = submitted)
                }

                // area where review text input
                if (!submitted){
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it},
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        label = { Text("Write a review...") }
                    )

                } else {
                    Text(text = reviewText.text)
                }


            }

        }

        if (!submitted){
            Button(
                onClick = {
                    viewModel.saveReview(movie, reviewText.text, rating.value)
                    submitted = !submitted
                }
            ){
                Text("Submit")
            }
        } else {
            Text("Review Submitted!", style = MaterialTheme.typography.titleLarge)

        }
    }
}


@Composable
fun ReviewTitleAndStars(movie: Movie, rating: MutableState<Int>, submitted: Boolean){
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxHeight()
    ){
        Text(movie.title, style = MaterialTheme.typography.titleLarge)


        RatingBar(
            rating = rating.value,
            onRatingChanged = { rating.value = it},
            modifier = Modifier.size(28.dp),
            submitted = submitted

        )
    }
}



@Composable
fun RatingBar(
    modifier: Modifier = Modifier,
    rating: Int = 0,
    stars: Int = 5,
    onRatingChanged: (Int) -> Unit,
    starsColor: Color = Color.Yellow,
    submitted: Boolean

){
    // Shows a full star or an empty one depending on which ones clicked
    Row(){
        for( index in 1..stars) {
            Icon(
                imageVector =
                if (index <= rating) {
                    Icons.Rounded.Star
                } else {
                    Icons.Rounded.StarOutline
                },
                contentDescription = null,
                tint = starsColor,
                modifier = if (!submitted){
                    modifier.clickable { onRatingChanged(index) }
                } else {
                    modifier
                }

            )
        }
    }

}
