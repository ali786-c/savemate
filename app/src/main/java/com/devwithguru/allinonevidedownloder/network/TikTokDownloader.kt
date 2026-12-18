package com.devwithguru.allinonevidedownloder.network

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object TikTokDownloader : PlatformDownloader {
    private const val TIKWM_API_URL = "https://www.tikwm.com/api/"
    
    // Lazy initialized OkHttpClient to reuse connection pool
    private val client by lazy { OkHttpClient() }

    override fun canHandleUrl(url: String): Boolean {
        return url.contains("tiktok.com") || url.contains("vm.tiktok.com")
    }

    override suspend fun fetchVideoData(url: String): SocialVideoModel = suspendCancellableCoroutine { continuation ->
        val formBody = FormBody.Builder()
            .add("url", url)
            .add("hd", "1")
            .build()

        val request = Request.Builder()
            .url(TIKWM_API_URL)
            .post(formBody)
            .addHeader("Content-Type", "application/x-www-form-urlencoded")
            .build()

        val call = client.newCall(request)

        continuation.invokeOnCancellation {
            call.cancel()
        }

        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) {
                    continuation.resumeWithException(Exception(e.message ?: "Network Request Failed"))
                }
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val responseBody = response.body?.string() ?: ""
                    val jsonResponse = JSONObject(responseBody)
                    val msg = jsonResponse.optString("msg", "fail")
                    
                    if (msg == "success") {
                        val data = jsonResponse.getJSONObject("data")
                        val playUrl = data.optString("play", "")
                        val hdPlayUrl = data.optString("hdplay", "")
                        val wmPlayUrl = data.optString("wmplay", "")
                        val musicUrl = data.optString("music", "")
                        val title = data.optString("title", "tiktok_video")
                        val cover = data.optString("cover", "")
                        val size = data.optLong("size", 0L)
                        val hdSize = data.optLong("hd_size", 0L)
                        val wmSize = data.optLong("wm_size", 0L)
                        val duration = data.optInt("duration", 0)
                        
                        if (continuation.isActive) {
                            continuation.resume(
                                SocialVideoModel(
                                    title = title,
                                    coverUrl = cover,
                                    playUrl = playUrl,
                                    hdPlayUrl = hdPlayUrl,
                                    wmPlayUrl = wmPlayUrl,
                                    musicUrl = musicUrl,
                                    size = size,
                                    hdSize = hdSize,
                                    wmSize = wmSize,
                                    duration = duration
                                )
                            )
                        }
                    } else {
                        if (continuation.isActive) {
                            continuation.resumeWithException(Exception(msg))
                        }
                    }
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(Exception(e.message ?: "Failed to parse API response"))
                    }
                }
            }
        })
    }
}
