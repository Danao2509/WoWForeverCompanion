package com.wowforever.companion.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.concurrent.ConcurrentHashMap

object CharacterApi {
    private data class Cached(val savedAt: Long, val value: JSONObject)
    private val cache = ConcurrentHashMap<String, Cached>()
    private const val CACHE_TTL_MS = 5 * 60 * 1000L
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun load(baseUrl: String, first: String, surname: String, region: String = "eu", forceRefresh: Boolean = false): JSONObject =
        withContext(Dispatchers.IO) {
            require(baseUrl.startsWith("https://")) { "Configure l’URL HTTPS du serveur WoW Companion." }
            val url = baseUrl.trimEnd('/') + "/api/character?first=" +
                URLEncoder.encode(first, "UTF-8") + "&surname=" +
                URLEncoder.encode(surname, "UTF-8") + "&region=" + region
            val cacheKey = url.lowercase()
            if (!forceRefresh) cache[cacheKey]?.takeIf { System.currentTimeMillis() - it.savedAt < CACHE_TTL_MS }?.let { return@withContext JSONObject(it.value.toString()) }
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val message = runCatching { JSONObject(body).optString("error") }.getOrNull()
                    throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "Erreur API HTTP ${response.code}")
                }
                JSONObject(body).also { cache[cacheKey] = Cached(System.currentTimeMillis(), JSONObject(it.toString())) }
            }
        }
}
