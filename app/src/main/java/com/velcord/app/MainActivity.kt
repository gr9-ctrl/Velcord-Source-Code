package com.velcord.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090713)
private val Panel = Color(0xFF171127)
private val Purple = Color(0xFF8755FF)
private val Lavender = Color(0xFFC7B5FF)
private val Muted = Color(0xFFAAA2BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                VelcordHome()
            }
        }
    }
}

@Composable
fun VelcordHome() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF17102C), Background, Background)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(34.dp))

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .background(
                        Brush.linearGradient(listOf(Purple, Color(0xFF5426C9))),
                        RoundedCornerShape(30.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "V",
                    color = Color.White,
                    fontSize = 66.sp,
                    fontWeight = FontWeight.Black
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(13.dp)
                        .size(13.dp)
                        .background(Lavender, CircleShape)
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                "Velcord",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Fast. Light. Yours.",
                color = Lavender,
                fontSize = 14.sp,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(48.dp))
            Text(
                "مرحباً بك في Velcord",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "تجربة أخف وأبسط للتواصل",
                color = Muted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(30.dp))
            FeatureRow("⚡", "أداء أسرع", "تنقل بسيط وسلس")
            Spacer(Modifier.height(12.dp))
            FeatureRow("◈", "واجهة أخف", "تصميم واضح بدون ازدحام")
            Spacer(Modifier.height(12.dp))
            FeatureRow("✦", "إضافات مرنة", "ميزات تختارها بنفسك")

            Spacer(Modifier.weight(1f))
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) {
                Text("قريباً", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("نسخة تجريبية 0.1.0", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FeatureRow(icon: String, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(0xFF2B1B4B), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, color = Lavender, fontSize = 21.sp)
        }
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}
