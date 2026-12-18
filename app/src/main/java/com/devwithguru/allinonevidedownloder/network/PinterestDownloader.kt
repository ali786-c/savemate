package com.devwithguru.allinonevidedownloder.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

object PinterestDownloader : PlatformDownloader {
    // Keep redirects enabled for short URLs (e.g., pin.it)
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    override fun canHandleUrl(url: String): Boolean {
        return url.contains("pinterest", ignoreCase = true) || 
               url.contains("pin.it", ignoreCase = true)
    }

    override suspend fun fetchVideoData(url: String): SocialVideoModel {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Resolve redirect to get the final redirected URL
                val request = Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .build()

                val response = client.newCall(request).execute()
                val finalUrl = response.request.url.toString()
                response.close()

                // 2. Extract Pin ID using regex
                val pinIdPattern = Pattern.compile("pin/(\\d+)")
                val matcher = pinIdPattern.matcher(finalUrl)
                if (!matcher.find()) {
                    throw Exception("Could not extract Pinterest Pin ID from resolved URL: $finalUrl")
                }
                val pinId = matcher.group(1) ?: throw Exception("Pinterest Pin ID is null")

                // 3. Construct clean canonical URL (to bypass invite/sent redirects)
                val cleanUrl = "https://www.pinterest.com/pin/$pinId/"

                // 4. Fetch clean canonical page HTML using standard browser headers
                val cleanRequest = Request.Builder()
                    .url(cleanUrl)
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .addHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                    .addHeader("Accept-Language", "en-US,en;q=0.9")
                    .build()

                val cleanResponse = client.newCall(cleanRequest).execute()
                val html = cleanResponse.body?.string() ?: throw Exception("Empty response from Pinterest canonical page")
                cleanResponse.close()

                // 5. Parse JSON-LD blocks in page HTML
                val jsonLdPattern = Pattern.compile("<script[^>]+type=\"application/ld\\+json\"[^>]*>([\\s\\S]+?)</script>", Pattern.CASE_INSENSITIVE)
                val jsonLdMatcher = jsonLdPattern.matcher(html)

                var videoUrl = ""
                var imageUrl = ""
                var title = "Pinterest Media"
                var coverUrl = ""
                var durationS = 0

                while (jsonLdMatcher.find()) {
                    val jsonStr = jsonLdMatcher.group(1)?.trim() ?: continue
                    try {
                        val json = JSONObject(jsonStr)
                        val type = json.optString("@type", "")
                        if (type == "VideoObject") {
                            videoUrl = json.optString("contentUrl", "")
                            coverUrl = json.optString("thumbnailUrl", "")
                            title = json.optString("name", title)
                            val durationStr = json.optString("duration", "")
                            durationS = parseIsoDuration(durationStr)
                        } else if (type == "SocialMediaPosting") {
                            imageUrl = json.optString("image", "")
                            if (title == "Pinterest Media") {
                                title = json.optString("headline", title)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Determine play details
                var finalPlayUrl = ""
                var finalHdPlayUrl = ""
                var finalCoverUrl = ""

                if (videoUrl.isNotEmpty()) {
                    finalPlayUrl = videoUrl
                    finalHdPlayUrl = videoUrl
                    finalCoverUrl = coverUrl.ifEmpty { imageUrl }
                } else if (imageUrl.isNotEmpty()) {
                    finalPlayUrl = imageUrl
                    finalHdPlayUrl = imageUrl
                    finalCoverUrl = imageUrl
                }

                if (finalPlayUrl.isEmpty()) {
                    throw Exception("No downloadable media (video or image) found in Pinterest structured data.")
                }

                // Fetch sizes using standard browser User-Agent
                var fileSize = 0L
                var hdFileSize = 0L
                if (finalPlayUrl.isNotEmpty()) {
                    try {
                        fileSize = getFileSize(finalPlayUrl)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                if (finalHdPlayUrl.isNotEmpty()) {
                    if (finalHdPlayUrl == finalPlayUrl) {
                        hdFileSize = fileSize
                    } else {
                        try {
                            hdFileSize = getFileSize(finalHdPlayUrl)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                SocialVideoModel(
                    title = title,
                    coverUrl = finalCoverUrl,
                    playUrl = finalPlayUrl,
                    hdPlayUrl = finalHdPlayUrl,
                    wmPlayUrl = "",
                    musicUrl = "",
                    size = fileSize,
                    hdSize = hdFileSize,
                    wmSize = 0L,
                    duration = durationS
                )
            } catch (e: Exception) {
                e.printStackTrace()
                throw Exception("Failed to fetch Pinterest video data: ${e.message}")
            }
        }
    }

    private fun parseIsoDuration(durationStr: String): Int {
        if (durationStr.isEmpty()) return 0
        try {
            val pattern = Pattern.compile("PT(?:(\\d+)M)?(?:(\\d+)S)?")
            val matcher = pattern.matcher(durationStr)
            if (matcher.find()) {
                val minutes = matcher.group(1)?.toIntOrNull() ?: 0
                val seconds = matcher.group(2)?.toIntOrNull() ?: 0
                return (minutes * 60) + seconds
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0
    }

    private fun getFileSize(url: String): Long {
        return try {
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .head()
                .build()
            val response = client.newCall(request).execute()
            var length = response.header("Content-Length")?.toLongOrNull() ?: 0L
            
            if (length <= 0L) {
                val rangeRequest = Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .header("Range", "bytes=0-0")
                    .build()
                val rangeResponse = client.newCall(rangeRequest).execute()
                val contentRange = rangeResponse.header("Content-Range")
                if (contentRange != null) {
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
