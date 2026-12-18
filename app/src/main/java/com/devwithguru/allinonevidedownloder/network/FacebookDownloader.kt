package com.devwithguru.allinonevidedownloder.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.regex.Pattern
import java.util.Base64

object FacebookDownloader : PlatformDownloader {

    private val client by lazy { OkHttpClient() }

    override fun canHandleUrl(url: String): Boolean {
        return url.contains("facebook.com", ignoreCase = true) || 
               url.contains("fb.watch", ignoreCase = true) ||
               url.contains("fb.com", ignoreCase = true) ||
               url.contains("fb.video", ignoreCase = true)
    }

    override suspend fun fetchVideoData(url: String): SocialVideoModel {
        return withContext(Dispatchers.IO) {
            try {
                val formBody = FormBody.Builder()
                    .add("q", url)
                    .add("p", "home")
                    .add("lang", "en")
                    .add("w", "")
                    .build()

                val request = Request.Builder()
                    .url("https://x2download.com/api/ajaxSearch")
                    .post(formBody)
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build()

                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: throw Exception("Empty response from x2download")
                if (!response.isSuccessful) throw Exception("x2download request failed: ${response.code}")

                val jsonResponse = org.json.JSONObject(responseString)
                if (!jsonResponse.has("data")) {
                    throw Exception("Invalid response from x2download")
                }
                
                val html = jsonResponse.getString("data")

                val sdLink = extractX2Link(html, "sd")
                val hdLink = extractX2Link(html, "hd") ?: extractX2Link(html, "1080p") ?: extractX2Link(html, "720p")

                // Fallback if neither found, try to find any raw mp4 link in the HTML
                var finalSd = sdLink
                var finalHd = hdLink
                if (finalSd == null && finalHd == null) {
                    val rawMp4Pattern = Pattern.compile("href=\"([^\"]+\\.mp4[^\"]*)\"")
                    val rawMatcher = rawMp4Pattern.matcher(html)
                    if (rawMatcher.find()) {
                        finalSd = rawMatcher.group(1)?.replace("&amp;", "&")
                    } else {
                        // Sometimes the video src is inside the video tag
                        val vidSrcPattern = Pattern.compile("id=\"vid\" src=\"([^\"]+)\"")
                        val vidSrcMatcher = vidSrcPattern.matcher(html)
                        if (vidSrcMatcher.find()) {
                            finalSd = vidSrcMatcher.group(1)?.replace("&amp;", "&")
                        } else {
                            throw Exception("No video streams found on Facebook link")
                        }
                    }
                }

                var title = "Facebook Video"
                
                var thumb = "https://www.facebook.com/images/fb_icon_325x325.png"
                val thumbPattern = Pattern.compile("<video[^>]+poster=\"([^\"]+)\"")
                val thumbMatcher = thumbPattern.matcher(html)
                if (thumbMatcher.find()) {
                    thumb = thumbMatcher.group(1)?.replace("&amp;", "&") ?: thumb
                }

                var finalSdSize = 0L
                if (finalSd != null) {
                    finalSdSize = getFileSize(finalSd)
                }

                var finalHdSize = 0L
                if (finalHd != null) {
                    finalHdSize = getFileSize(finalHd)
                }

                var durationS = 0
                val sampleUrl = finalSd ?: finalHd
                if (sampleUrl != null) {
                    val efgParam = extractQueryParam(sampleUrl, "efg")
                    if (efgParam != null) {
                        try {
                            val decoded = String(Base64.getUrlDecoder().decode(efgParam))
                            val json = JSONObject(decoded)
                            if (json.has("duration_s")) {
                                durationS = json.getInt("duration_s")
                            }
                        } catch (e: Exception) {
                            // ignore decoding errors
                        }
                    }
                }

                SocialVideoModel(
                    title = title,
                    coverUrl = thumb,
                    playUrl = finalSd ?: finalHd ?: "",
                    hdPlayUrl = finalHd ?: "",
                    wmPlayUrl = "",
                    musicUrl = "",
                    size = finalSdSize,
                    hdSize = finalHdSize,
                    wmSize = 0L,
                    duration = durationS
                )
            } catch (e: Exception) {
                e.printStackTrace()
                throw Exception("Failed to fetch FB video: ${e.message}")
            }
        }
    }

    private fun extractX2Link(html: String, quality: String): String? {
        // match href="..." followed by data-fquality="..." OR data-fquality="..." followed by href="..."
        val p1 = Pattern.compile("href=\"([^\"]+)\"[^>]*data-fquality=\"$quality\"")
        val p2 = Pattern.compile("data-fquality=\"$quality\"[^>]*href=\"([^\"]+)\"")
        
        var m = p1.matcher(html)
        if (m.find()) return m.group(1)?.replace("&amp;", "&")
        
        m = p2.matcher(html)
        if (m.find()) return m.group(1)?.replace("&amp;", "&")
        
        return null
    }

    private fun getFileSize(url: String): Long {
        return try {
            val request = Request.Builder().url(url).head().build()
            val response = client.newCall(request).execute()
            var length = response.header("Content-Length")?.toLongOrNull() ?: 0L
            
            if (length <= 0L) {
                val rangeRequest = Request.Builder()
                    .url(url)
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

    private fun extractQueryParam(url: String, param: String): String? {
        val pattern = Pattern.compile("[?&]$param=([^&]+)")
        val matcher = pattern.matcher(url)
        if (matcher.find()) {
            return java.net.URLDecoder.decode(matcher.group(1), "UTF-8")
        }
        return null
    }
}
