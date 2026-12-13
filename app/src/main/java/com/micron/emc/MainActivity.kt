package com.micron.emc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.micron.emc.ui.dashboard.DashboardViewModel
import com.micron.emc.ui.theme.BgDarkBlue
import com.micron.emc.ui.theme.BorderBlue
import com.micron.emc.ui.theme.CardBg
import com.micron.emc.ui.theme.CyanNeon
import com.micron.emc.ui.theme.EMCControlTheme
import com.micron.emc.ui.theme.GreenSafe
import com.micron.emc.ui.theme.OrangeWarning
import com.micron.emc.ui.theme.PurpleRam
import com.micron.emc.ui.theme.RedDanger
import com.micron.emc.ui.theme.TextGray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            EMCControlTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val dashboardViewModel: DashboardViewModel = viewModel()
                    DashboardScreen(viewModel = dashboardViewModel)
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(BgDarkBlue, Color.Black)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Security,
                    contentDescription = null,
                    tint = CyanNeon,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        "EMC Control",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Smart Monitor • ตัวอย่าง", color = CyanNeon, fontSize = 12.sp)
                }
            }
            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextGray)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderBlue, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Shield,
                    contentDescription = null,
                    tint = if (uiState.isMonitoring) CyanNeon else TextGray,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (uiState.isMonitoring) GreenSafe else RedDanger)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isMonitoring) "กำลังเฝ้าดู (ตัวอย่าง)" else "หยุดการเฝ้าดูแล้ว",
                            color = if (uiState.isMonitoring) GreenSafe else RedDanger,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text("ข้อมูลจำลอง • ตรวจล่าสุด: ${uiState.lastChecked}", color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = viewModel::toggleMonitoring,
                        border = BorderStroke(1.dp, if (uiState.isMonitoring) RedDanger else GreenSafe),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            if (uiState.isMonitoring) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = if (uiState.isMonitoring) RedDanger else GreenSafe,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (uiState.isMonitoring) "หยุดเฝ้าดู" else "เริ่มเฝ้าดู",
                            color = if (uiState.isMonitoring) RedDanger else GreenSafe,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                modifier = Modifier.weight(1f),
                title = "RAM ว่าง",
                value = "${(uiState.ramUsage * 100).toInt()}%",
                icon = Icons.Default.Memory,
                color = PurpleRam,
                progress = uiState.ramUsage
            )
            InfoCard(
                modifier = Modifier.weight(1f),
                title = "พื้นที่จัดเก็บ",
                value = "${(uiState.storageUsage * 100).toInt()}%",
                icon = Icons.Default.Storage,
                color = OrangeWarning,
                progress = uiState.storageUsage,
                isWarning = true
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                modifier = Modifier.weight(1f),
                title = "แบตเตอรี่",
                value = "${uiState.batteryLevel}%",
                icon = Icons.Default.BatteryFull,
                color = GreenSafe,
                progress = uiState.batteryLevel / 100f
            )
            InfoCard(
                modifier = Modifier.weight(1f),
                title = "เครือข่าย",
                value = uiState.networkStatus,
                icon = Icons.Default.Wifi,
                color = CyanNeon,
                progress = 1f
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("เมนูควบคุมด่วน", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ActionButton(Icons.Default.Search, "ตรวจสอบ", Color.Blue)
            ActionButton(Icons.Default.Notifications, "ทดสอบแจ้งเตือน", GreenSafe)
            ActionButton(Icons.Default.Security, "ความปลอดภัย", PurpleRam)
            ActionButton(Icons.Default.Settings, "ตั้งค่า", OrangeWarning)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    progress: Float,
    isWarning: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, BorderBlue, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, color = TextGray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                color = if (isWarning) OrangeWarning else color,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = color,
                trackColor = Color.DarkGray
            )
        }
    }
}

@Composable
fun ActionButton(icon: ImageVector, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.2f))
                .border(1.dp, color, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = TextGray, fontSize = 10.sp)
    }
}
