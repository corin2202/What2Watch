package yorin.celland.what2watch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.wear.compose.material.MaterialTheme.colors
import yorin.celland.what2watch.network.GENRE_MAP
import yorin.celland.what2watch.ui.AppViewModelProvider
import yorin.celland.what2watch.ui.viewmodels.SelectGenreViewModel
import androidx.compose.foundation.layout.size



// Screen with a grid of all selectable genres
// Can select multiple for a combined genre search
// note some genre combinations result in no movies found if too specific
@Composable
fun SelectGenreScreen(
    navController: NavController,
    viewModel: SelectGenreViewModel = viewModel(factory = AppViewModelProvider.Factory),
    modifier: Modifier
){

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier.padding(10.dp)
        ){
            items(GENRE_MAP.keys.toList()){ id ->
                GenreButton(genreID = id, viewModel = viewModel)
            }
        }

        Spacer(modifier = Modifier.height(60.dp))

        Icon(
            imageVector = Icons.Filled.ArrowForward,
            contentDescription = "Arrow",
            tint = Color(0xFF7CE07C),          // makes it green
            modifier = Modifier.size(48.dp)
                .clickable{
                    val genres = viewModel.uiState.joinToString(",")
                    navController.navigate(route= "movies_by_genre/$genres")
                }, // makes it big (default is 24.dp)

        )



    }




}


// Genre button changes appearance when clicked
@Composable
fun GenreButton(
    genreID: Int,
    viewModel: SelectGenreViewModel
){

    var selected by rememberSaveable { mutableStateOf(false)}

    Button(
        onClick = {selected = !selected},
        colors = if (selected){
            ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color(0xFFF4AAEF) // or any color you want for text/icons
            )
        } else {
            ButtonDefaults.buttonColors()
        },

        border = if (selected){
            BorderStroke(1.dp, Color(0xFFF4AAEF))
        } else { BorderStroke(0.dp, Color.Transparent) }

    ){
        GENRE_MAP[genreID]?.let { Text(text = it) }

    }

    LaunchedEffect(selected){
        if (selected){
            viewModel.addGenre(genreID)
        } else {
            viewModel.removeGenre(genreID)
        }


    }

}