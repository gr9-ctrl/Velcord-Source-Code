
package com.velcord.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.openid.appauth.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

private const val CLIENT_ID = "1584552486910566593"
private const val REDIRECT_URI = "com.velcord.app://oauth/callback"

private val Purple = Color(0xFF8755FF)
private val Background = Color(0xFF090713)
private val Panel = Color(0xFF171127)

class MainActivity : ComponentActivity() {

    private lateinit var authService: AuthorizationService

    private val authConfig = AuthorizationServiceConfiguration(
        Uri.parse("https://discord.com/oauth2/authorize"),
        Uri.parse("https://discord.com/api/oauth2/token")
    )

    private val executor = Executors.newSingleThreadExecutor()

    private var username by mutableStateOf<String?>(null)
    private var userId by mutableStateOf<String?>(null)
    private var avatarUrl by mutableStateOf<String?>(null)
    private var status by mutableStateOf("سجّل الدخول للبدء")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        authService = AuthorizationService(this)

        setContent {
            MaterialTheme {
                VelcordApp(
                    username = username,
                    userId = userId,
                    avatarUrl = avatarUrl,
                    status = status,
                    onLogin = { login() }
                )
            }
        }
    }

    private fun login() {
        status = "جاري فتح Discord..."

        val request = AuthorizationRequest.Builder(
            authConfig,
            CLIENT_ID,
            ResponseTypeValues.CODE,
            Uri.parse(REDIRECT_URI)
        )
            .setScope("identify")
            .build()

        val intent = authService.getAuthorizationRequestIntent(request)

        @Suppress("DEPRECATION")
        startActivityForResult(intent, 1001)
    }

    @Deprecated("Handled for AppAuth authorization result")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode != 1001) return

        val response = AuthorizationResponse.fromIntent(data)
        val error = AuthorizationException.fromIntent(data)

        if (error != null) {
            status = "فشل تسجيل الدخول: ${error.errorDescription ?: error.error}"
            return
        }

        if (response == null) {
            status = "لم تصل نتيجة تسجيل الدخول"
            return
        }

        status = "جاري التحقق من الحساب..."

        authService.performTokenRequest(
            response.createTokenExchangeRequest()
        ) { tokenResponse, tokenError ->

            if (tokenError != null || tokenResponse?.accessToken == null) {
                runOnUiThread {
                    status = "تعذر الحصول على رمز الدخول"
                }
                return@performTokenRequest
            }

            val accessToken = tokenResponse.accessToken!!

            executor.execute {
                loadDiscordProfile(accessToken)
            }
        }
    }

    private fun loadDiscordProfile(accessToken: String) {
        try {
            val connection = URL(
                "https://discord.com/api/v10/users/@me"
            ).openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )
            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val responseCode = connection.responseCode

            if (responseCode != 200) {
                connection.disconnect()
                runOnUiThread {
                    status = "تعذر جلب الحساب: HTTP $responseCode"
                }
                return
            }

            val json = JSONObject(
                connection.inputStream.bufferedReader().use {
                    it.readText()
                }
            )

            val name = json.optString(
                "global_name",
                json.optString("username", "Discord User")
            )

            val id = json.getString("id")
            val avatar = json.optString("avatar", "")

            val avatarLink = if (avatar.isNotEmpty()) {
                "https://cdn.discordapp.com/avatars/$id/$avatar.png"
            } else {
                null
            }

            connection.disconnect()

            runOnUiThread {
                username = name
                userId = id
                avatarUrl = avatarLink
                status = "تم تسجيل الدخول بنجاح"
            }

        } catch (e: Exception) {
            runOnUiThread {
                status = "حدث خطأ أثناء جلب الحساب"
            }
        }
    }

    override fun onDestroy() {
        authService.dispose()
        executor.shutdown()
        super.onDestroy()
    }
}

@Composable
fun VelcordApp(
    username: String?,
    userId: String?,
    avatarUrl: String?,
    status: String,
    onLogin: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "V",
                color = Purple,
                fontSize = 76.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Velcord",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Fast. Light. Yours.",
                color = Purple,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(42.dp))

            if (username == null) {

                Text(
                    text = "مرحباً بك في Velcord",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "سجّل الدخول بحساب Discord للمتابعة",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(26.dp))

                Button(
                    onClick = onLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple
                    )
                ) {
                    Text(
                        "تسجيل الدخول عبر Discord",
                        fontWeight = FontWeight.Bold
                    )
                }

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Panel,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "تم تسجيل الدخول",
                        color = Color(0xFF72E6A1),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        username,
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "ID: $userId",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )

                    if (avatarUrl != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "تم العثور على صورة الحساب",
                            color = Purple,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                status,
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(32.dp))

            Text(
                "Velcord 0.2.0",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}
