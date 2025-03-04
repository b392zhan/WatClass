package team05.watclass.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray

object CourseApiClient {

    private val client = OkHttpClient()
    private const val API_KEY = "F166AEB5B2004160B54AC8BF5B9844D7"

    fun fetchCourseSchedule(termCode: String, subject: String, catalogNumber: String): JSONArray? {
        val url = "https://openapi.data.uwaterloo.ca/v3/ClassSchedules/$termCode/$subject/$catalogNumber"
        val request = Request.Builder()
            .url(url)
            .addHeader("X-API-KEY", API_KEY)
            .get()
            .build()

        client.newCall(request).execute().use { response: Response ->
            return if (response.isSuccessful) {
                val responseBody = response.body?.string()
                responseBody?.let { JSONArray(it) }
            } else {
                null
            }
        }
    }
}