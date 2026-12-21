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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velcord.app.core.VelcordCache
import com.velcord.app.core.VelcordClipboard
import com.velcord.app.core.VelcordPreferences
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
    private lateinit var preferences: VelcordPreferences
    private val executor = Executors.newSingleThreadExecutor()

    private val authConfig = AuthorizationServiceConfiguration(
        Uri.parse("https://discord.com/oauth2/authorize"),
        Uri.parse("https://discord.com/api/oauth2/token")
    )

    private var username by mutableStateOf<String?>(null)
    private var userId by mutableStateOf<String?>(null)
    private var status by mutableStateOf("")
    private var compactMode by mutableStateOf(true)
    private var cacheSize by mutableStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        preferences = VelcordPreferences(this)
        compactMode = preferences.compactMode
        cacheSize = VelcordCache.sizeBytes(this)
        authService = AuthorizationService(this)

        setContent {
            MaterialTheme {
                VelcordApp(
                    username = username,
                    userId = userId,
                    status = status,
                    compactMode = compactMode,
                    cacheSize = cacheSize,
                    onLogin = { login() },
                    onCompactModeChange = { enabled ->
                        compactMode = enabled
                        preferences.compactMode = enabled
                    },
                    onCopyId = {
                        val id = userId
                        if (id != null && VelcordClipboard.copy(this, id)) {
                            status = "تم نسخ Discord ID"
                        }
                    },
                    onClearCache = {
                        val cleared = VelcordCache.clear(this)
                        cacheSize = VelcordCache.sizeBytes(this)
                        status = "تم مسح ${formatBytes(cleared)} من الكاش"
                    }
                )
            }
        }
    }

    private fun login() {
        status = "جاري الاتصال بـ Discord..."

        val request = AuthorizationRequest.Builder(
            authConfig,
            CLIENT_ID,
            ResponseTypeValues.CODE,
            Uri.parse(REDIRECT_URI)
        )
            .setScope("identify")
            .build()

        startActivityForResult(
            authService.getAuthorizationRequestIntent(request),
            1001
        )
    }

    @Deprecated("AppAuth result handling")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 1001) return

        if (data == null) {
            status = "لم تصل نتيجة تسجيل الدخول"
            return
        }

        val response = AuthorizationResponse.fromIntent(data)
        val error = AuthorizationException.fromIntent(data)

        if (error != null || response == null) {
            status = "تعذر تسجيل الدخول"
            return
        }

        authService.performTokenRequest(response.createTokenExchangeRequest()) { tokenResponse, tokenError ->
            val accessToken = tokenResponse?.accessToken
            if (tokenError != null || accessToken == null) {
                runOnUiThread { status = "فشل الحصول على رمز الدخول" }
                return@performTokenRequest
            }
            executor.execute { loadProfile(accessToken) }
        }
    }

    private fun loadProfile(accessToken: String) {
        try {
            val connection = URL("https://discord.com/api/v10/users/@me")
                .openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Authorization", "Bearer $accessToken")
            connection.setRequestProperty("Accept", "application/json")

            val responseCode = connection.responseCode
            if (responseCode != 200) {
                connection.disconnect()
                runOnUiThread { status = "تعذر جلب الحساب: HTTP $responseCode" }
                return
            }

            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val name = json.optString("global_name", json.optString("username", "Discord User"))
            val id = json.getString("id")
            connection.disconnect()

            runOnUiThread {
                username = name
                userId = id
                status = "تم تسجيل الدخول بنجاح"
            }
        } catch (e: Exception) {
            runOnUiThread { status = "حدث خطأ أثناء الاتصال" }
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
    status: String,
    compactMode: Boolean,
    cacheSize: Long,
    onLogin: () -> Unit,
    onCompactModeChange: (Boolean) -> Unit,
    onCopyId: () -> Unit,
    onClearCache: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (compactMode) 16.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("V", color = Purple, fontSize = if (compactMode) 64.sp else 76.sp, fontWeight = FontWeight.Black)
                Text("Velcord", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.app_slogan), color = Purple, fontSize = 13.sp)

                Spacer(Modifier.height(if (compactMode) 24.dp else 34.dp))

                if (username == null) {
                    Text(stringResource(R.string.welcome), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.login_message), color = Color.LightGray, fontSize = 14.sp)
                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = onLogin,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)
                    ) {
                        Text(stringResource(R.string.login_with_discord), fontWeight = FontWeight.Bold)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.login_success), color = Color(0xFF72E6A1), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(username, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("ID: $userId", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = onCopyId) {
                            Text("نسخ Discord ID")
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Settings backed by VelcordPreferences
                Column(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp)
                ) {
                    Text("إعدادات Velcord", color = Color.White, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("واجهة مضغوطة", color = Color.LightGray, fontSize = 14.sp)
                        Switch(checked = compactMode, onCheckedChange = onCompactModeChange)
                    }
                    Divider(color = Color(0xFF393047))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("الكاش", color = Color.LightGray, fontSize = 14.sp)
                            Text(formatBytes(cacheSize), color = Color.Gray, fontSize = 12.sp)
                        }
                        TextButton(onClick = onClearCache) { Text("مسح الكاش") }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(status, color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Text("Velcord 0.2.0", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "${"%.1f".format(kb)} KB"
    return "${"%.1f".format(kb / 1024)} MB"
}