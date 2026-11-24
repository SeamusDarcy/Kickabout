package com.group24_msd_project.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

// Asks Open-Meteo for the hourly rain chance at a venue on one date. Open-Meteo needs no key (22 Nov plan).
// HttpURLConnection is the plain java class for an http call, same one as in java, so no new library.
// Gives back the raw numbers and RainCheck decides what they mean, so this file is the only one that touches the network.
class WeatherRepository {

    // 24 entries for the date, index 0 is 00:00, a gap in the forecast is a null entry.
    // The whole list is null if anything went wrong (no network, date past the forecast range, bad answer).
    // List<Int?>? has two question marks because the list can be null and each entry inside can be null too
    // the caller treats null as nothing to show, so a weather problem never blocks a booking
    suspend fun getHourlyRain(latitude: Double, longitude: Double, date: String): List<Int?>? {
        // withContext moves this block onto the IO thread pool, network is not allowed on the main thread in Android
        // it is a suspend fun so the caller waits without freezing the screen, similar to an async call in java
        return withContext(Dispatchers.IO) {
            try {
                // Locale.US so the decimal point is always a dot, a phone set to a comma language would break the url
                val address = String.format(
                    Locale.US,
                    "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f" +
                        "&hourly=precipitation_probability&start_date=%s&end_date=%s&timezone=auto",
                    latitude, longitude, date, date
                )
                // openConnection gives back a URLConnection, as HttpURLConnection is just kotlin syntax for cast
                val connection = URL(address).openConnection() as HttpURLConnection
                connection.connectTimeout = 5000 // 5 seconds, so a bad signal gives up quickly and shows nothing
                connection.readTimeout = 5000
                try {
                    // a date outside the forecast range comes back as 400, that is not an error to the user, just no rain line
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        return@withContext null // return@withContext leaves the withContext block, plain return would leave the whole function
                    }
                    val text = connection.inputStream.bufferedReader().readText()
                    // the answer looks like {"hourly":{"time":[...],"precipitation_probability":[10,10,...]}}
                    val numbers = JSONObject(text).getJSONObject("hourly").getJSONArray("precipitation_probability")
                    val hourly = mutableListOf<Int?>()
                    for (i in 0 until numbers.length()) {
                        // isNull checks for a json null, getInt on a null would give 0 which looks like a dry hour
                        if (numbers.isNull(i)) {
                            hourly.add(null)
                        } else {
                            hourly.add(numbers.getInt(i))
                        }
                    }
                    hourly // last line of the try block is what it gives back
                } finally {
                    connection.disconnect() // always closed, even when it threw
                }
            } catch (e: Exception) {
                // no network, timeout or a answer that is not what we expected, Log.w writes to Logcat
                Log.w("WeatherRepository", "Rain forecast failed", e)
                null
            }
        }
    }
}
