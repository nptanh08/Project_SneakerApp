package com.devpro.sneakerapp.feature.admin.utils

import android.content.Context
import android.util.Log
import com.google.auth.oauth2.GoogleCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object FcmSender {
    private const val TAG = "FcmSender"
    private const val PROJECT_ID = "sneakerapp-971a5" // Project ID của bạn

    suspend fun sendNotification(context: Context, topic: String, title: String, body: String) {
        withContext(Dispatchers.IO) {
            try {
                // 1. Đọc file service-account.json từ thư mục assets
                val inputStream = context.assets.open("service-account.json")
                
                // 2. Khởi tạo GoogleCredentials
                val credentials = GoogleCredentials.fromStream(inputStream)
                    .createScoped(listOf("https://www.googleapis.com/auth/firebase.messaging"))
                
                // 3. Lấy Access Token
                credentials.refreshIfExpired()
                val accessToken = credentials.accessToken.tokenValue

                // 4. Tạo JSON payload
                val payload = JSONObject().apply {
                    put("message", JSONObject().apply {
                        put("topic", topic)
                        put("notification", JSONObject().apply {
                            put("title", title)
                            put("body", body)
                        })
                    })
                }

                // 5. Gửi HTTP POST request
                val url = URL("https://fcm.googleapis.com/v1/projects/$PROJECT_ID/messages:send")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Authorization", "Bearer $accessToken")
                connection.setRequestProperty("Content-Type", "application/json; UTF-8")
                connection.doOutput = true

                val writer = OutputStreamWriter(connection.outputStream, "UTF-8")
                writer.write(payload.toString())
                writer.flush()
                writer.close()

                val responseCode = connection.responseCode
                if (responseCode == 200) {
                    Log.d(TAG, "Gửi thông báo thành công tới $topic")
                } else {
                    val errorStream = connection.errorStream.bufferedReader().use { it.readText() }
                    Log.e(TAG, "Lỗi gửi thông báo: $responseCode - $errorStream")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception khi gửi thông báo. Vui lòng kiểm tra file service-account.json trong thư mục assets", e)
            }
        }
    }
}
