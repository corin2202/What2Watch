package yorin.celland.what2watch.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

import yorin.celland.what2watch.model.Movie
import yorin.celland.what2watch.model.Results
import yorin.celland.what2watch.model.SearchedMovie
import yorin.celland.what2watch.model.VideoResults


const val API_KEY = "##########" // HIDDEN


// all the urls needed
object urls {
    const val base = "https://api.themoviedb.org/3/"
    const val searchMovie = "search/movie"
    const val image = "https://image.tmdb.org/t/p/w500"
    const val latest = "movie/latest"
    const val movie = "movie"
    const val discover = "discover/movie"
    const val baseServer = "http://192.168.1.214:5000/" // backend (local host) 10.0.2.2:5000 for emulator
    const val serverSendList = "sendlist"
    const val trending = "movie/popular"
    const val videos = "videos"
    const val serverSendReviewed = "sendreviewed"

}

// general map used for genre ID to text
val GENRE_MAP = mapOf(
    28 to "Action",
    12 to "Adventure",
    16 to "Animation",
    35 to "Comedy",
    80 to "Crime",
    99 to "Documentary",
    18 to "Drama",
    10751 to "Family",
    14 to "Fantasy",
    36 to "History",
    27 to "Horror",
    10402 to "Music",
    9648 to "Mystery",
    10749 to "Romance",
    878 to "Science Fiction",
    10770 to "TV Movie",
    53 to "Thriller",
    10752 to "War",
    37 to "Western"
)

// movie api interface with all the http requests
interface MovieAPI {


    @GET(urls.latest)
    suspend fun getLatest(
        @Query("api_key") apiKey: String = API_KEY
    ): Movie

    @GET(urls.movie + "/{movie_id}")
    suspend fun getById(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = API_KEY,
    ): SearchedMovie

    @GET(urls.movie + "/{movie_id}/" + urls.videos)
    suspend fun getVideos(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US",
        @Query("api_key") apiKey: String = API_KEY,
    ): VideoResults


    @GET(urls.discover)
    suspend fun getPopular(
        @Query("api_key") apiKey: String = API_KEY,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") pageNum: Int,
        @Query("vote_average.gte") voteAvg: Double = 7.0,
        @Query("vote_count.gte") voteCount: Int = 500
    ): Results


    @GET(urls.trending)
    suspend fun getTrending(
        @Query("api_key") apiKey: String = API_KEY
    ): Results

    @GET(urls.searchMovie)
    suspend fun getByTitle(
        @Query("api_key") apiKey: String = API_KEY,
        @Query("query") title: String,
        @Query("page") page: Int
    ): Results

    @GET(urls.discover)
    suspend fun getByGenres(
        @Query("api_key") apiKey: String = API_KEY,
        @Query("with_genres") genres: String,
        @Query("page") page: Int,
        @Query("vote_count.gte") minVoteCount: Int = 100
    ): Results


    @POST(urls.baseServer + urls.serverSendList)
    suspend fun postList(
        @Body movie: Movie
    ): Response<Int>

    @POST(urls.baseServer + urls.serverSendReviewed)
    suspend fun postReviewed(
        @Body movies: List<Movie>
    ): Response<List<Int>>


}
