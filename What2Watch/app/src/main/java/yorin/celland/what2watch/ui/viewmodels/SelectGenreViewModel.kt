package yorin.celland.what2watch.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.reflect.KProperty





class SelectGenreViewModel: ViewModel(){
    var uiState: List<Int> by mutableStateOf(emptyList())
        private set



    fun addGenre(genre: Int){
        if (genre !in uiState){
            uiState = uiState + genre
        }

    }

    fun removeGenre(genre: Int){
        uiState = uiState - genre

    }
}