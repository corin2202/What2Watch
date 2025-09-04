package yorin.celland.what2watch.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import yorin.celland.what2watch.ui.viewmodels.ChooseMovieViewModel

import yorin.celland.what2watch.What2WatchApplication
import yorin.celland.what2watch.ui.screens.SelectGenreScreen
import yorin.celland.what2watch.ui.viewmodels.HomeScreenViewModel
import yorin.celland.what2watch.ui.viewmodels.MoviesByGenreViewModel
import yorin.celland.what2watch.ui.viewmodels.MoviesByTitleViewModel
import yorin.celland.what2watch.ui.viewmodels.ReviewMovieViewModel
import yorin.celland.what2watch.ui.viewmodels.SelectGenreViewModel
import yorin.celland.what2watch.ui.viewmodels.SingleMovieViewModel
import yorin.celland.what2watch.ui.viewmodels.WatchListViewModel



object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            ChooseMovieViewModel(
                moviesRepository = What2WatchApplication().container.moviesRepository
            )

        }

        initializer {
            WatchListViewModel(
                moviesRepository = What2WatchApplication().container.moviesRepository
            )

        }

        initializer {
            HomeScreenViewModel(moviesRepository = What2WatchApplication().container.moviesRepository)
        }

        initializer {
            SingleMovieViewModel(moviesRepository = What2WatchApplication().container.moviesRepository)
        }

        initializer{
            ReviewMovieViewModel(moviesRepository = What2WatchApplication().container.moviesRepository)
        }


        initializer{
            SelectGenreViewModel()
        }

        initializer{
            MoviesByGenreViewModel()
        }

        initializer {
            MoviesByTitleViewModel()
        }


    }


    fun CreationExtras.What2WatchApplication(): What2WatchApplication =
        (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as What2WatchApplication)
}