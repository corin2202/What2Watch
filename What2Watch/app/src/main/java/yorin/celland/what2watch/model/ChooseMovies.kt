package yorin.celland.what2watch.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.Serial



@Entity(tableName = "mymovies")
@Serializable
data class Movie(
    @SerialName("id")
    @PrimaryKey
    val id: Int,

    @SerialName("title")
    val title: String,

    @SerialName("vote_average")
    val score: Double = 0.0,  // <-- default value

    @SerialName("vote_count")
    val votes: Int = 0,   // <-- default value

    @SerialName("adult")
    val adult: Boolean = false,

    @SerialName("original_language")
    val language: String = "unknown",

    @SerialName("overview")
    val desc: String = "",

    @SerialName("release_date")
    val date: String = "",   // <-- default if missing

    @SerialName("poster_path")
    val imgSrc: String? = null,

    @SerialName("genre_ids")
    val genres: List<Int> = emptyList(), // <-- default empty list

    @SerialName("backdrop_path")
    val bannerImg: String? = null,



    var watched: Boolean = false,
    var reviewRating: Int? = null,
    var reviewDescription: String? = null,
)

// searched movie object
@Serializable
data class SearchedMovie(
    @SerialName("id")
    @PrimaryKey
    val id: Int,
    @SerialName("title")
    val title: String,
    @SerialName("vote_average")
    val score: Double,
    @SerialName("adult")
    val adult: Boolean,
    @SerialName("original_language")
    val language: String,
    @SerialName("overview")
    val desc: String,
    @SerialName("release_date")
    val date: String,
    @SerialName("poster_path")
    val imgSrc: String?,
    @SerialName("genres")
    val genres: List<Genre>,
    @SerialName("vote_count")
    val votes: Int,
    @SerialName("backdrop_path")
    val bannerImg: String?,
    var watched: Boolean = false,
    var reviewRating: Int? = null,
    var reviewDescription: String? = null,
)

@Serializable
data class Genre(
    val id: Int,
    val name: String
)


@Serializable
data class Results(
    @SerialName("page")
    val page: Int,
    @SerialName("results")
    val results: List<Movie>,
    @SerialName("total_pages")
    val pageTotal: Int
)

@Serializable
data class VideoResults(
    val results: List<Video>
)

@Serializable
data class Video(
    val type: String,
    val key: String
)








