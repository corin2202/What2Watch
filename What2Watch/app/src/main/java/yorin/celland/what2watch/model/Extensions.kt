package yorin.celland.what2watch.model

// needed to convert a searched movie to a normal movie object
// searched movies have different genre field
fun SearchedMovie.toMovie(): Movie {
    return Movie(
        id = this.id,
        title = this.title,
        score = this.score,
        adult = this.adult,
        language = this.language,
        desc = this.desc,
        date = this.date,
        imgSrc = this.imgSrc,
        genres = this.genres.map{ it.id },
        bannerImg = this.bannerImg,
        watched = this.watched,
        reviewRating = this.reviewRating,
        reviewDescription = this.reviewDescription,
        votes = this.votes
    )
}

// returns the trailer IDs of the video results object
fun VideoResults.returnTrailerId(): String? {
    this.results.forEach{video ->
        if (video.type == "Trailer"){
            return video.key
        }
    }

    return null
}

fun String.createTitleQueryString(): String {
    return this.trim().replace(" ", "+").lowercase()
}

fun String.queryToTitle(): String {
    val noPlus = this.replace("+", " ")
    val firstCharUpper = noPlus.first().uppercaseChar()
    return firstCharUpper + noPlus.drop(1)
}