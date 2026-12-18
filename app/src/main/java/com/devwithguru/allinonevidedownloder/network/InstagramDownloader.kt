package com.devwithguru.allinonevidedownloder.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern
import java.util.Base64

object InstagramDownloader : PlatformDownloader {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override fun canHandleUrl(url: String): Boolean {
        return url.contains("instagram.com", ignoreCase = true) || 
               url.contains("instagr.am", ignoreCase = true)
    }

    override suspend fun fetchVideoData(url: String): SocialVideoModel {
        return withContext(Dispatchers.IO) {
            try {
                // We use x2download's ajaxSearch endpoint for Instagram too.
                val formBody = FormBody.Builder()
                    .add("q", url)
                    .add("vt", "facebook") // x2download API expects this param
                    .build()
                
                val request = Request.Builder()
                    .url("https://x2download.app/api/ajaxSearch")
                    .post(formBody)
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build()

                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: throw Exception("Empty response")
                if (!response.isSuccessful) throw Exception("Request failed: ${response.code}")

                val jsonResponse = JSONObject(responseString)
                if (!jsonResponse.has("data") || jsonResponse.optString("status") != "ok") {
                    throw Exception("Invalid response from API")
                }
                
                val html = jsonResponse.getString("data")

                // Extract Thumbnail
                var thumb = ""
                val imgPattern = Pattern.compile("<img[^>]+src=\"([^\"]+)\"")
                val imgMatcher = imgPattern.matcher(html)
                if (imgMatcher.find()) {
                    thumb = imgMatcher.group(1)?.replace("&amp;", "&") ?: ""
                }

                // Extract Video Links
                val vidLinks = mutableListOf<String>()
                val vidPattern = Pattern.compile("<a[^>]+href=\"([^\"]+)\"[^>]*title=\"Download Video\"")
                val vidMatcher = vidPattern.matcher(html)
                while (vidMatcher.find()) {
                    vidMatcher.group(1)?.replace("&amp;", "&")?.let { vidLinks.add(it) }
                }

                if (vidLinks.isEmpty()) {
                    // Fallback to Download Photo if it's an image post
                    val photoPattern = Pattern.compile("<a[^>]+href=\"([^\"]+)\"[^>]*title=\"Download Photo\"")
                    val photoMatcher = photoPattern.matcher(html)
                    while (photoMatcher.find()) {
                        photoMatcher.group(1)?.replace("&amp;", "&")?.let { vidLinks.add(it) }
                    }
                    if (vidLinks.isEmpty()) {
                        throw Exception("No downloadable content found")
                    }
                }

                // Using the first matched video/photo link
                val mainVideoUrl = vidLinks[0]
                
                var videoSize = 0L
                try {
                    videoSize = getFileSize(mainVideoUrl)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                var durationS = 0
                try {
                    val tokenMatcher = Pattern.compile("token=([^&]+)").matcher(mainVideoUrl)
                    if (tokenMatcher.find()) {
                        val token = tokenMatcher.group(1)
                        if (token != null && token.contains(".")) {
                            val payload = token.split(".")[1]
                            val decodedPayload = String(Base64.getUrlDecoder().decode(payload))
                            val payloadJson = JSONObject(decodedPayload)
                            val innerUrl = payloadJson.optString("url", "")
                            
                            val efgMatcher = Pattern.compile("[?&]efg=([^&]+)").matcher(innerUrl)
                            if (efgMatcher.find()) {
                                val efgStr = efgMatcher.group(1)
                                if (efgStr != null) {
                                    val decodedEfg = String(Base64.getUrlDecoder().decode(java.net.URLDecoder.decode(efgStr, "UTF-8")))
                                    val efgJson = JSONObject(decodedEfg)
                                    durationS = efgJson.optInt("duration_s", 0)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                SocialVideoModel(
                    title = "Instagram Media",
                    coverUrl = thumb,
                    playUrl = mainVideoUrl,
                    hdPlayUrl = mainVideoUrl, // Same if only one quality is offered
                    wmPlayUrl = "",
                    musicUrl = "",
                    size = videoSize,
                    hdSize = videoSize,
                    wmSize = 0L,
                    duration = durationS
                )
            } catch (e: Exception) {
                e.printStackTrace()
                throw Exception("Failed to fetch Instagram video: ${e.message}")
            }
        }
    }

    private fun getFileSize(url: String): Long {
        return try {
            // First try a HEAD request
            val request = Request.Builder().url(url).head().build()
            val response = client.newCall(request).execute()
            var length = response.header("Content-Length")?.toLongOrNull() ?: 0L
            
            // If length is 0, the server might not support HEAD properly for Content-Length.
            // Try a GET request with Range 0-0
            if (length <= 0L) {
                val rangeRequest = Request.Builder()
                    .url(url)
                    .header("Range", "bytes=0-0")
                    .build()
                val rangeResponse = client.newCall(rangeRequest).execute()
                val contentRange = rangeResponse.header("Content-Range")
                if (contentRange != null) {
                    // e.g. "bytes 0-0/1605195"
                    val parts = contentRange.split("/")
                    if (parts.size == 2) {
                        length = parts[1].toLongOrNull() ?: 0L
                    }
                }
            }
            length
        } catch (e: Exception) {
            0L
        }
    }
}
