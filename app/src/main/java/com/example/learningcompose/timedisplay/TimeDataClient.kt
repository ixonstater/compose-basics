package com.example.learningcompose.timedisplay

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

class TimeDataClient {
    suspend fun getTimeDataJson(timeZone: TimeZones): TimeDataDTO {
        val jsonResponse: String? = withContext(Dispatchers.IO) {
            val client = OkHttpClient()
            val url = "https://worldtimeapi.org/api/timezone/${timeZone.zoneName}"
            val request = Request.Builder()
                .url(url)
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        response.body?.string()
                    } else {
                        null
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        if (jsonResponse == null) {
            return TimeDataDTO()
        }

        return Json.decodeFromString<TimeDataDTO>(jsonResponse)
    }
}