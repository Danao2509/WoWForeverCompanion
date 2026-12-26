package com.wowforever.companion.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object CharacterApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(100, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .build()

    suspend fun load(baseUrl: String, first: String, surname: String, region: String = "eu"): JSONObject =
        withContext(Dispatchers.IO) {
            require(baseUrl.startsWith("https://")) { "Configure l’URL HTTPS du serveur WoW Companion." }
            val url = baseUrl.trimEnd('/') + "/api/character?first=" +
                URLEncoder.encode(first, "UTF-8") + "&surname=" +
                URLEncoder.encode(surname, "UTF-8") + "&region=" + region
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val message = runCatching { JSONObject(body).optString("error") }.getOrNull()
                    throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "Erreur API HTTP ${response.code}")
                }
                JSONObject(body)
            }
        }
}
