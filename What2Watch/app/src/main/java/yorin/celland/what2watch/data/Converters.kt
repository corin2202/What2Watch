package yorin.celland.what2watch.data

import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.json.Json

// needed to convert the list of genres to and from json string when sending/receiving genre info

class Converters {
    @TypeConverter
    fun fromGenresToJson(genres: List<Int>): String {
        return Json.encodeToString(genres)
    }

    @TypeConverter
    fun fromJsonToGenres(jsonString: String): List<Int> {
        return Json.decodeFromString(jsonString)
    }
}